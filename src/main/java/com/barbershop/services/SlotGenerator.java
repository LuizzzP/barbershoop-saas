package com.barbershop.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.barbershop.model.WorkShift;

/** Gera os horarios de inicio possiveis (de 30 em 30 minutos) dentro dos turnos da barbearia. */
public final class SlotGenerator {

	public static final int STEP_MINUTES = 30;

	private SlotGenerator() {}

	/** Um horario so entra se o servico terminar ate o fechamento do turno. */
	public static List<LocalDateTime> startTimes(List<WorkShift> shifts, LocalDate date, int serviceMinutes) {
		List<LocalDateTime> slots = new ArrayList<>();
		for (WorkShift shift : shifts) {
			LocalDateTime cursor = date.atTime(shift.opening());
			LocalDateTime limit = date.atTime(shift.closing());
			while (!cursor.plusMinutes(serviceMinutes).isAfter(limit)) {
				slots.add(cursor);
				cursor = cursor.plusMinutes(STEP_MINUTES);
			}
		}
		return slots;
	}
}
