package com.barbershop.services;



import org.springframework.stereotype.Service;


import com.barbershop.entities.ClientUser;
import com.barbershop.entities.ProfessionalUser;
import com.barbershop.entities.User;
import com.barbershop.enums.ClientType;
import com.barbershop.exceptions.EmailAlreadyExistsException;
import com.barbershop.exceptions.InvalidCredentialsException;
import com.barbershop.repositories.UserRepository;


@Service
public class UserService {
	

	private final UserRepository repository;
	
	public UserService(UserRepository repository) {
		this.repository = repository;
	}
	
	
	public User registerUser(String email, String name, String passwordHash, ClientType type) {
	    if (repository.emailExists(email)) throw new EmailAlreadyExistsException("Esse email já possui conta.");
	    Long id = repository.getNextId();

	    User user = switch (type) {
	        case CLIENT -> new ClientUser(id, email, name, passwordHash);
	        case PROFESSIONAL -> new ProfessionalUser(id, email, name, passwordHash);
	        default -> throw new IllegalArgumentException("Unexpected value: " + type);
	    };

	    repository.saveUser(user);
	    return user;
	}
	
	public User loginUser(String email, String passwordHash) {
		User user = repository.findByEmail(email).orElseThrow(() -> new InvalidCredentialsException("Email ou senha inválidos")); 
		if(user.checkPassword(passwordHash)) return user;
		else throw new InvalidCredentialsException("Email ou senha inválidos");
	}
	
}
