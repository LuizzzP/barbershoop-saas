package com.barbershop.dto;

import java.util.List;
import com.barbershop.entities.Shop;

public record ShopResponse(long id, String name, List<ServiceResponse> services) {

    public static ShopResponse from(Shop shop) {
        return new ShopResponse(
            shop.getId(),
            shop.getName(),
            shop.getServiceList().stream().map(ServiceResponse::from).toList()
        );
    }
}