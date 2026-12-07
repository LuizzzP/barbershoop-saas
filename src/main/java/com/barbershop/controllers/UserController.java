package com.barbershop.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.barbershop.dto.LoginRequest;
import com.barbershop.dto.RegisterRequest;
import com.barbershop.dto.UserResponse;
import com.barbershop.services.UserService;

@RestController
@RequestMapping("/users")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	// POST /users -> 201 com o usuario criado; 400 dados invalidos; 409 email ja cadastrado
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UserResponse register(@RequestBody RegisterRequest request) {
		return UserResponse.from(
				userService.register(request.email(), request.name(), request.password(), request.type()));
	}

	// POST /users/login -> 200 com o usuario; 401 email ou senha invalidos
	@PostMapping("/login")
	public UserResponse login(@RequestBody LoginRequest request) {
		return UserResponse.from(userService.login(request.email(), request.password()));
	}
}
