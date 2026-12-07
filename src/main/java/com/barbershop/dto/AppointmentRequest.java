package com.barbershop.dto;

/** startTime no formato 2026-12-10T14:30:00. */
public record AppointmentRequest(Long clientId, Long serviceId, String startTime) {}
