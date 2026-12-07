package com.barbershop.model;

import java.time.LocalDateTime;

import com.barbershop.enums.AppointmentStatus;

public record Appointment(long id, long shopId, String shopName, long clientId, String clientName,
		long serviceId, String serviceName, double price,
		LocalDateTime start, LocalDateTime end, AppointmentStatus status) {}
