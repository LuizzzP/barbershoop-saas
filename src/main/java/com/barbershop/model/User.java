package com.barbershop.model;

import com.barbershop.enums.ClientType;

public record User(long id, String email, String name, String passwordHash, ClientType type) {}
