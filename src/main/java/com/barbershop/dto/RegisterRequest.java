package com.barbershop.dto;

import com.barbershop.enums.ClientType;

public record RegisterRequest(String email, String name, String password, ClientType type) {}
