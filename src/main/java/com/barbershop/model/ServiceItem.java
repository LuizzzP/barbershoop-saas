package com.barbershop.model;

public record ServiceItem(long id, long shopId, String name, int minutes, double price) {}
