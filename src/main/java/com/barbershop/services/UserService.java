package com.barbershop.services;

import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.barbershop.enums.ClientType;
import com.barbershop.exceptions.BadRequestException;
import com.barbershop.exceptions.EmailAlreadyExistsException;
import com.barbershop.exceptions.InvalidCredentialsException;
import com.barbershop.exceptions.NotFoundException;
import com.barbershop.model.User;
import com.barbershop.repositories.UserRepository;
import com.barbershop.security.PasswordHasher;

@Service
public class UserService {

	private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
	private static final int MIN_PASSWORD_LENGTH = 6;

	private final UserRepository repository;

	public UserService(UserRepository repository) {
		this.repository = repository;
	}

	// synchronized: a conferencia do email e a gravacao nao podem ser separadas por outro cadastro
	public synchronized User register(String email, String name, String password, ClientType type) {
		if (email == null || !EMAIL.matcher(email.trim()).matches()) {
			throw new BadRequestException("Informe um email válido.");
		}
		if (name == null || name.isBlank()) {
			throw new BadRequestException("Informe o nome.");
		}
		if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
			throw new BadRequestException("A senha deve ter pelo menos " + MIN_PASSWORD_LENGTH + " caracteres.");
		}
		if (type != ClientType.CLIENT && type != ClientType.PROFESSIONAL) {
			throw new BadRequestException("O tipo deve ser CLIENT ou PROFESSIONAL.");
		}
		String cleanEmail = email.trim();
		if (repository.findByEmail(cleanEmail).isPresent()) {
			throw new EmailAlreadyExistsException("Esse email já possui conta.");
		}
		return repository.save(cleanEmail, name.trim(), PasswordHasher.hash(password), type);
	}

	public User login(String email, String password) {
		if (email == null || password == null) {
			throw new InvalidCredentialsException("Email ou senha inválidos");
		}
		User user = repository.findByEmail(email.trim())
				.orElseThrow(() -> new InvalidCredentialsException("Email ou senha inválidos"));
		if (!PasswordHasher.matches(password, user.passwordHash())) {
			throw new InvalidCredentialsException("Email ou senha inválidos");
		}
		return user;
	}

	public User getById(long id) {
		return repository.findById(id).orElseThrow(() -> new NotFoundException("Usuário não encontrado."));
	}
}
