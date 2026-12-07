package com.barbershop.dto;

import java.time.LocalDateTime;

import com.barbershop.repositories.AppointmentRepository;

public record SlotResponse(String startTime, String endTime) {

	public static SlotResponse of(LocalDateTime start, LocalDateTime end) {
		return new SlotResponse(start.format(AppointmentRepository.FORMAT), end.format(AppointmentRepository.FORMAT));
	}
}
