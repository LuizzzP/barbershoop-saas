package com.barbershop.model;

import java.time.LocalTime;

public record WorkShift(LocalTime opening, LocalTime closing) {}
