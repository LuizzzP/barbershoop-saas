package com.barbershop.dto;

import com.barbershop.entities.ServiceProvided;

public record ServiceResponse(String name, double price, long minutes) {

    public static ServiceResponse from(ServiceProvided service) {
        return new ServiceResponse(
            service.getName(),
            service.getPrice(),
            service.getMinutesDuration().toMinutes()
        );
    }
}
