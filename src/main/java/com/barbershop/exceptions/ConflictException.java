package com.barbershop.exceptions;

/** Pedido valido, mas em conflito com o estado atual dos dados (vira HTTP 409). */
public class ConflictException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public ConflictException(String message) {
		super(message);
	}
}
