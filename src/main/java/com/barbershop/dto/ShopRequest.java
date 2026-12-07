package com.barbershop.dto;

import java.util.List;

/**
 * Corpo de POST /shops e PUT /shops/{id}.
 * ownerId so e usado na criacao. Na atualizacao, campos ausentes nao mudam.
 * closedDays usa os nomes MONDAY, TUESDAY, ... SUNDAY.
 */
public record ShopRequest(Long ownerId, String name, List<ServiceRequest> services,
		List<WorkShiftDto> workShifts, List<String> closedDays) {}
