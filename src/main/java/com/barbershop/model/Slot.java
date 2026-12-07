package com.barbershop.model;

import java.time.LocalDateTime;

/** Um horario livre: inicio e fim do servico escolhido. */
public record Slot(LocalDateTime start, LocalDateTime end) {}
