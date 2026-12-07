package com.barbershop.dto;

import java.util.List;

import com.barbershop.model.Shop;

public record ShopResponse(long id, long ownerId, String name, List<ServiceResponse> services,
		List<WorkShiftDto> workShifts, List<String> closedDays) {

	public static ShopResponse from(Shop shop) {
		return new ShopResponse(
				shop.id(),
				shop.ownerId(),
				shop.name(),
				shop.services().stream().map(ServiceResponse::from).toList(),
				shop.workShifts().stream().map(WorkShiftDto::from).toList(),
				shop.closedDays().stream().map(d -> d.name()).toList());
	}
}
