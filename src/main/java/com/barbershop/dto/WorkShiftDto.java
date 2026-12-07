package com.barbershop.dto;

import java.time.format.DateTimeFormatter;

import com.barbershop.model.WorkShift;

/** Horarios no formato HH:mm, por exemplo 08:30. */
public record WorkShiftDto(String openingTime, String closingTime) {

	private static final DateTimeFormatter HOUR_MINUTE = DateTimeFormatter.ofPattern("HH:mm");

	public static WorkShiftDto from(WorkShift shift) {
		return new WorkShiftDto(shift.opening().format(HOUR_MINUTE), shift.closing().format(HOUR_MINUTE));
	}
}
