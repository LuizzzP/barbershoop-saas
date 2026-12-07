package com.barbershop.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.barbershop.dto.ErrorResponse;
import com.barbershop.exceptions.BadRequestException;
import com.barbershop.exceptions.ConflictException;
import com.barbershop.exceptions.DatabaseException;
import com.barbershop.exceptions.EmailAlreadyExistsException;
import com.barbershop.exceptions.InvalidCredentialsException;
import com.barbershop.exceptions.NotFoundException;

/** Traduz as excecoes de negocio em codigos HTTP, sempre com o corpo {"message": "..."}. */
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(BadRequestException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponse handleBadRequest(BadRequestException e) {
		return new ErrorResponse(e.getMessage());
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponse handleUnreadableBody(HttpMessageNotReadableException e) {
		return new ErrorResponse("Corpo da requisição ausente, mal formado ou com valor de tipo inválido.");
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	@ResponseStatus(HttpStatus.UNAUTHORIZED)
	public ErrorResponse handleInvalidCredentials(InvalidCredentialsException e) {
		return new ErrorResponse(e.getMessage());
	}

	@ExceptionHandler(NotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ErrorResponse handleNotFound(NotFoundException e) {
		return new ErrorResponse(e.getMessage());
	}

	@ExceptionHandler(EmailAlreadyExistsException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public ErrorResponse handleEmailExists(EmailAlreadyExistsException e) {
		return new ErrorResponse(e.getMessage());
	}

	@ExceptionHandler(ConflictException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public ErrorResponse handleConflict(ConflictException e) {
		return new ErrorResponse(e.getMessage());
	}

	@ExceptionHandler(DatabaseException.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public ErrorResponse handleDatabase(DatabaseException e) {
		e.printStackTrace();
		return new ErrorResponse("Erro interno ao acessar o banco de dados.");
	}
}
