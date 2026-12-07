package com.barbershop.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.barbershop.dto.*;
import com.barbershop.entities.User;
import com.barbershop.services.UserService;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody RegisterRequest request) {
        User user = userService.registerUser(
            request.email(), request.name(), request.password(), request.type());
        return UserResponse.from(user);
    }

    @PostMapping("/login")
    public UserResponse login(@RequestBody LoginRequest request) {
        User user = userService.loginUser(request.email(), request.password());
        return UserResponse.from(user);
    }
}
