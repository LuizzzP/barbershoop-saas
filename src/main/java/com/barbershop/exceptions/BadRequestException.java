package com.barbershop.exceptions;

/** Dados invalidos enviados pelo cliente (vira HTTP 400). */
public class BadRequestException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public BadRequestException(String message) {
		super(message);
	}
}
