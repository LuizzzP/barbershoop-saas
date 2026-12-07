package com.barbershop.dto;

import com.barbershop.enums.AppointmentStatus;
import com.barbershop.model.Appointment;
import com.barbershop.repositories.AppointmentRepository;

public record AppointmentResponse(long id, long shopId, String shopName, long clientId, String clientName,
		long serviceId, String serviceName, double price, String startTime, String endTime,
		AppointmentStatus status) {

	public static AppointmentResponse from(Appointment a) {
		return new AppointmentResponse(a.id(), a.shopId(), a.shopName(), a.clientId(), a.clientName(),
				a.serviceId(), a.serviceName(), a.price(),
				a.start().format(AppointmentRepository.FORMAT), a.end().format(AppointmentRepository.FORMAT),
				a.status());
	}
}
