package com.barbershop.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.barbershop.dto.AppointmentRequest;
import com.barbershop.dto.AppointmentResponse;
import com.barbershop.dto.SlotResponse;
import com.barbershop.dto.StatusRequest;
import com.barbershop.services.AppointmentService;

@RestController
public class AppointmentController {

	private final AppointmentService appointmentService;

	public AppointmentController(AppointmentService appointmentService) {
		this.appointmentService = appointmentService;
	}

	// GET /shops/{shopId}/availability?date=2026-12-10&serviceId=1 -> 200 com os horarios livres
	@GetMapping("/shops/{shopId}/availability")
	public List<SlotResponse> availability(@PathVariable("shopId") long shopId,
			@RequestParam("date") String date, @RequestParam("serviceId") Long serviceId) {
		return appointmentService.availability(shopId, date, serviceId).stream()
				.map(slot -> SlotResponse.of(slot.start(), slot.end()))
				.toList();
	}

	// POST /shops/{shopId}/appointments -> 201 PENDING; 400 horario invalido; 409 horario ocupado
	@PostMapping("/shops/{shopId}/appointments")
	@ResponseStatus(HttpStatus.CREATED)
	public AppointmentResponse create(@PathVariable("shopId") long shopId, @RequestBody AppointmentRequest request) {
		return AppointmentResponse.from(appointmentService.create(shopId, request));
	}

	// GET /shops/{shopId}/appointments?date=2026-12-10&status=PENDING -> 200 (filtros opcionais)
	@GetMapping("/shops/{shopId}/appointments")
	public List<AppointmentResponse> listByShop(@PathVariable("shopId") long shopId,
			@RequestParam(name = "date", required = false) String date,
			@RequestParam(name = "status", required = false) String status) {
		return appointmentService.listByShop(shopId, date, status).stream().map(AppointmentResponse::from).toList();
	}

	// GET /shops/{shopId}/appointments/{id} -> 200; 404
	@GetMapping("/shops/{shopId}/appointments/{id}")
	public AppointmentResponse get(@PathVariable("shopId") long shopId, @PathVariable("id") long id) {
		return AppointmentResponse.from(appointmentService.get(shopId, id));
	}

	// PUT /shops/{shopId}/appointments/{id} {"status":"CONFIRMED"} -> 200; 409 transicao invalida
	@PutMapping("/shops/{shopId}/appointments/{id}")
	public AppointmentResponse updateStatus(@PathVariable("shopId") long shopId, @PathVariable("id") long id,
			@RequestBody StatusRequest request) {
		return AppointmentResponse.from(appointmentService.updateStatus(shopId, id, request.status()));
	}

	// DELETE /shops/{shopId}/appointments/{id} -> 204; 404
	@DeleteMapping("/shops/{shopId}/appointments/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable("shopId") long shopId, @PathVariable("id") long id) {
		appointmentService.delete(shopId, id);
	}

	// GET /users/{userId}/appointments -> 200 com os agendamentos do cliente
	@GetMapping("/users/{userId}/appointments")
	public List<AppointmentResponse> listByClient(@PathVariable("userId") long userId) {
		return appointmentService.listByClient(userId).stream().map(AppointmentResponse::from).toList();
	}
}
