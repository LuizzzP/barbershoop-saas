package com.barbershop.model;

import java.time.DayOfWeek;
import java.util.List;

public record Shop(long id, long ownerId, String name,
		List<ServiceItem> services, List<WorkShift> workShifts, List<DayOfWeek> closedDays) {}
