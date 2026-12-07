package com.barbershop.dto;

import com.barbershop.enums.ClientType;
import com.barbershop.model.User;

/** Nunca inclui a senha nem o hash dela. */
public record UserResponse(Long id, String name, String email, ClientType type) {

	public static UserResponse from(User user) {
		return new UserResponse(user.id(), user.name(), user.email(), user.type());
	}
}
