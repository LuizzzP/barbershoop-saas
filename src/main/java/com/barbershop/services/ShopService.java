package com.barbershop.services;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.barbershop.dto.ServiceRequest;
import com.barbershop.dto.ShopRequest;
import com.barbershop.dto.WorkShiftDto;
import com.barbershop.enums.ClientType;
import com.barbershop.exceptions.BadRequestException;
import com.barbershop.exceptions.ConflictException;
import com.barbershop.exceptions.NotFoundException;
import com.barbershop.model.ServiceItem;
import com.barbershop.model.Shop;
import com.barbershop.model.User;
import com.barbershop.model.WorkShift;
import com.barbershop.repositories.ShopRepository;

@Service
public class ShopService {

	private static final DateTimeFormatter HOUR_MINUTE = DateTimeFormatter.ofPattern("H:mm");

	private final ShopRepository repository;
	private final UserService userService;

	public ShopService(ShopRepository repository, UserService userService) {
		this.repository = repository;
		this.userService = userService;
	}

	public List<Shop> list() {
		return repository.findAll();
	}

	public Shop get(long id) {
		return repository.findById(id).orElseThrow(() -> new NotFoundException("Barbearia não encontrada."));
	}

	public Shop create(ShopRequest request) {
		if (request.ownerId() == null) {
			throw new BadRequestException("Informe o ownerId (id do profissional dono da barbearia).");
		}
		User owner = userService.getById(request.ownerId());
		if (owner.type() != ClientType.PROFESSIONAL) {
			throw new BadRequestException("Só um usuário PROFESSIONAL pode cadastrar barbearias.");
		}
		String name = requireName(request.name());

		List<ServiceItem> services = new ArrayList<>();
		if (request.services() != null) {
			for (ServiceRequest s : request.services()) {
				validateService(s);
				services.add(new ServiceItem(0, 0, s.name().trim(), s.minutes(), s.price()));
			}
		}
		List<WorkShift> shifts = request.workShifts() == null ? List.of() : parseShifts(request.workShifts());
		List<DayOfWeek> closedDays = request.closedDays() == null ? List.of() : parseDays(request.closedDays());
		return repository.create(owner.id(), name, services, shifts, closedDays);
	}

	public Shop update(long id, ShopRequest request) {
		get(id);
		String name = request.name() == null ? null : requireName(request.name());
		List<WorkShift> shifts = request.workShifts() == null ? null : parseShifts(request.workShifts());
		List<DayOfWeek> closedDays = request.closedDays() == null ? null : parseDays(request.closedDays());
		return repository.update(id, name, shifts, closedDays)
				.orElseThrow(() -> new NotFoundException("Barbearia não encontrada."));
	}

	public void delete(long id) {
		if (!repository.delete(id)) {
			throw new NotFoundException("Barbearia não encontrada.");
		}
	}

	// ---------- servicos ----------

	public ServiceItem addService(long shopId, ServiceRequest request) {
		get(shopId);
		validateService(request);
		return repository.addService(shopId, request.name().trim(), request.minutes(), request.price());
	}

	public ServiceItem updateService(long shopId, long serviceId, ServiceRequest request) {
		ServiceItem current = findService(shopId, serviceId);
		validateService(request);
		repository.updateService(current.id(), request.name().trim(), request.minutes(), request.price());
		return findService(shopId, serviceId);
	}

	public void deleteService(long shopId, long serviceId) {
		ServiceItem current = findService(shopId, serviceId);
		if (repository.serviceHasAppointments(current.id())) {
			throw new ConflictException("Existem agendamentos para este serviço. Remova-os antes de excluí-lo.");
		}
		repository.deleteService(current.id());
	}

	private ServiceItem findService(long shopId, long serviceId) {
		get(shopId);
		return repository.findService(shopId, serviceId)
				.orElseThrow(() -> new NotFoundException("Serviço não encontrado nesta barbearia."));
	}

	// ---------- validacao ----------

	private String requireName(String name) {
		if (name == null || name.isBlank()) {
			throw new BadRequestException("Informe o nome da barbearia.");
		}
		return name.trim();
	}

	private void validateService(ServiceRequest s) {
		if (s == null || s.name() == null || s.name().isBlank()) {
			throw new BadRequestException("Todo serviço precisa de nome.");
		}
		if (s.minutes() == null || s.minutes() <= 0) {
			throw new BadRequestException("A duração do serviço deve ser maior que 0 minutos.");
		}
		if (s.price() == null || s.price() < 0) {
			throw new BadRequestException("O preço do serviço não pode ser negativo.");
		}
	}

	private List<WorkShift> parseShifts(List<WorkShiftDto> dtos) {
		List<WorkShift> shifts = new ArrayList<>();
		for (WorkShiftDto dto : dtos) {
			if (dto == null || dto.openingTime() == null || dto.closingTime() == null) {
				throw new BadRequestException("Todo turno precisa de openingTime e closingTime (HH:mm).");
			}
			try {
				LocalTime opening = LocalTime.parse(dto.openingTime().trim(), HOUR_MINUTE);
				LocalTime closing = LocalTime.parse(dto.closingTime().trim(), HOUR_MINUTE);
				if (!closing.isAfter(opening)) {
					throw new BadRequestException("O horário de fechamento deve ser posterior ao de abertura.");
				}
				shifts.add(new WorkShift(opening, closing));
			} catch (DateTimeParseException e) {
				throw new BadRequestException("Horário inválido. Use o formato HH:mm, por exemplo 08:30.");
			}
		}
		return shifts;
	}

	private List<DayOfWeek> parseDays(List<String> names) {
		List<DayOfWeek> days = new ArrayList<>();
		for (String name : names) {
			try {
				DayOfWeek day = DayOfWeek.valueOf(name.trim().toUpperCase());
				if (!days.contains(day)) {
					days.add(day);
				}
			} catch (IllegalArgumentException | NullPointerException e) {
				throw new BadRequestException("Dia inválido: use MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY ou SUNDAY.");
			}
		}
		return days;
	}
}
