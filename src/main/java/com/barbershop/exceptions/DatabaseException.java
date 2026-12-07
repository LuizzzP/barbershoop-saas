package com.barbershop.exceptions;

import java.sql.SQLException;

/** Falha inesperada no banco de dados (vira HTTP 500). */
public class DatabaseException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public DatabaseException(SQLException cause) {
		super("Erro ao acessar o banco de dados", cause);
	}
}
