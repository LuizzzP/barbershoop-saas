package com.barbershop.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.barbershop.dto.ShopResponse;
import com.barbershop.services.BarbershopService;

@RestController
@RequestMapping("/shops")
public class ShopController {

    private final BarbershopService barbershopService;

    public ShopController(BarbershopService barbershopService) {
        this.barbershopService = barbershopService;
    }

    @GetMapping
    public List<ShopResponse> listShops() {
        return barbershopService.getBarbershopsList().stream()
            .map(ShopResponse::from)
            .toList();
    }
}