package com.barbershop.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.barbershop.dto.AppointmentRequest;
import com.barbershop.enums.AppointmentStatus;
import com.barbershop.enums.ClientType;
import com.barbershop.exceptions.BadRequestException;
import com.barbershop.exceptions.ConflictException;
import com.barbershop.exceptions.NotFoundException;
import com.barbershop.model.Appointment;
import com.barbershop.model.ServiceItem;
import com.barbershop.model.Shop;
import com.barbershop.model.Slot;
import com.barbershop.model.User;
import com.barbershop.repositories.AppointmentRepository;

@Service
public class AppointmentService {

	private final AppointmentRepository repository;
	private final ShopService shopService;
	private final UserService userService;

	public AppointmentService(AppointmentRepository repository, ShopService shopService, UserService userService) {
		this.repository = repository;
		this.shopService = shopService;
		this.userService = userService;
	}

	/** Horarios livres de um dia para um servico (nao inclui horarios ja ocupados). */
	public List<Slot> availability(long shopId, String dateText, Long serviceId) {
		Shop shop = shopService.get(shopId);
		if (serviceId == null) {
			throw new BadRequestException("Informe o serviceId.");
		}
		ServiceItem service = findService(shop, serviceId);
		LocalDate date = parseDate(dateText);
		ensureOpen(shop, date);

		List<Appointment> busy = repository.findActiveByShopAndDay(shopId, date);
		List<Slot> free = new ArrayList<>();
		for (LocalDateTime start : SlotGenerator.startTimes(shop.workShifts(), date, service.minutes())) {
			LocalDateTime end = start.plusMinutes(service.minutes());
			boolean taken = busy.stream().anyMatch(a -> start.isBefore(a.end()) && a.start().isBefore(end));
			if (!taken) {
				free.add(new Slot(start, end));
			}
		}
		return free;
	}

	public Appointment create(long shopId, AppointmentRequest request) {
		Shop shop = shopService.get(shopId);
		if (request.clientId() == null || request.serviceId() == null || request.startTime() == null) {
			throw new BadRequestException("Informe clientId, serviceId e startTime.");
		}
		User client = userService.getById(request.clientId());
		if (client.type() != ClientType.CLIENT) {
			throw new BadRequestException("Só um usuário CLIENT pode agendar um horário.");
		}
		ServiceItem service = findService(shop, request.serviceId());
		LocalDateTime start = parseDateTime(request.startTime());
		ensureOpen(shop, start.toLocalDate());
		if (!SlotGenerator.startTimes(shop.workShifts(), start.toLocalDate(), service.minutes()).contains(start)) {
			throw new BadRequestException(
					"Horário fora do funcionamento da barbearia. Consulte os horários livres em /shops/" + shopId
							+ "/availability.");
		}
		LocalDateTime end = start.plusMinutes(service.minutes());
		return repository.insertIfFree(shopId, client.id(), service.id(), start, end)
				.orElseThrow(() -> new ConflictException("Já existe um agendamento nesse horário."));
	}

	public List<Appointment> listByShop(long shopId, String dateText, String statusText) {
		shopService.get(shopId);
		LocalDate date = dateText == null || dateText.isBlank() ? null : parseDate(dateText);
		AppointmentStatus status = null;
		if (statusText != null && !statusText.isBlank()) {
			try {
				status = AppointmentStatus.valueOf(statusText.trim().toUpperCase());
			} catch (IllegalArgumentException e) {
				throw new BadRequestException("Status inválido: use PENDING, CONFIRMED ou CANCELLED.");
			}
		}
		return repository.findByShop(shopId, date, status);
	}

	public List<Appointment> listByClient(long clientId) {
		userService.getById(clientId);
		return repository.findByClient(clientId);
	}

	public Appointment get(long shopId, long id) {
		Appointment appointment = repository.findById(id)
				.orElseThrow(() -> new NotFoundException("Agendamento não encontrado."));
		if (appointment.shopId() != shopId) {
			throw new NotFoundException("Agendamento não encontrado nesta barbearia.");
		}
		return appointment;
	}

	/** Confirmar so vale para agendamento pendente; cancelar so vale se ainda nao estiver cancelado. */
	public Appointment updateStatus(long shopId, long id, AppointmentStatus status) {
		Appointment current = get(shopId, id);
		if (status != AppointmentStatus.CONFIRMED && status != AppointmentStatus.CANCELLED) {
			throw new BadRequestException("Informe o status CONFIRMED ou CANCELLED.");
		}
		if (status == AppointmentStatus.CONFIRMED && current.status() != AppointmentStatus.PENDING) {
			throw new ConflictException("Só é possível confirmar um agendamento pendente.");
		}
		if (status == AppointmentStatus.CANCELLED && current.status() == AppointmentStatus.CANCELLED) {
			throw new ConflictException("Esse agendamento já está cancelado.");
		}
		repository.updateStatus(id, status);
		return get(shopId, id);
	}

	public void delete(long shopId, long id) {
		get(shopId, id);
		repository.delete(id);
	}

	// ---------- auxiliares ----------

	private ServiceItem findService(Shop shop, long serviceId) {
		return shop.services().stream().filter(s -> s.id() == serviceId).findFirst()
				.orElseThrow(() -> new NotFoundException("Serviço não encontrado nesta barbearia."));
	}

	private void ensureOpen(Shop shop, LocalDate date) {
		if (shop.closedDays().contains(date.getDayOfWeek())) {
			throw new BadRequestException("A barbearia não abre em " + date.getDayOfWeek() + " (" + date + ").");
		}
	}

	private LocalDate parseDate(String text) {
		try {
			return LocalDate.parse(text == null ? "" : text.trim());
		} catch (DateTimeParseException e) {
			throw new BadRequestException("Data inválida. Use o formato AAAA-MM-DD, por exemplo 2026-12-10.");
		}
	}

	private LocalDateTime parseDateTime(String text) {
		try {
			return LocalDateTime.parse(text.trim());
		} catch (DateTimeParseException e) {
			throw new BadRequestException("Data e hora inválidas. Use o formato 2026-12-10T14:30:00.");
		}
	}
}
