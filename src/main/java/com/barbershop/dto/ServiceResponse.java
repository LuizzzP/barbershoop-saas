package com.barbershop.dto;

import com.barbershop.model.ServiceItem;

public record ServiceResponse(long id, String name, double price, int minutes) {

	public static ServiceResponse from(ServiceItem service) {
		return new ServiceResponse(service.id(), service.name(), service.price(), service.minutes());
	}
}
