package com.barbershop.repositories;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.barbershop.enums.ClientType;
import com.barbershop.model.User;

@Repository
public class UserRepository {

	private static final String SELECT = "SELECT id, email, name, password_hash, type FROM users ";

	private final Database db;

	public UserRepository(Database db) {
		this.db = db;
	}

	public Optional<User> findByEmail(String email) {
		return db.execute(con -> {
			try (PreparedStatement ps = con.prepareStatement(SELECT + "WHERE email = ?")) {
				ps.setString(1, email);
				try (ResultSet rs = ps.executeQuery()) {
					return rs.next() ? Optional.of(map(rs)) : Optional.<User>empty();
				}
			}
		});
	}

	public Optional<User> findById(long id) {
		return db.execute(con -> {
			try (PreparedStatement ps = con.prepareStatement(SELECT + "WHERE id = ?")) {
				ps.setLong(1, id);
				try (ResultSet rs = ps.executeQuery()) {
					return rs.next() ? Optional.of(map(rs)) : Optional.<User>empty();
				}
			}
		});
	}

	public User save(String email, String name, String passwordHash, ClientType type) {
		long id = db.execute(con -> {
			try (PreparedStatement ps = con.prepareStatement(
					"INSERT INTO users (email, name, password_hash, type) VALUES (?, ?, ?, ?)")) {
				ps.setString(1, email);
				ps.setString(2, name);
				ps.setString(3, passwordHash);
				ps.setString(4, type.name());
				ps.executeUpdate();
			}
			return Database.lastInsertId(con);
		});
		return new User(id, email, name, passwordHash, type);
	}

	private User map(ResultSet rs) throws SQLException {
		return new User(rs.getLong("id"), rs.getString("email"), rs.getString("name"),
				rs.getString("password_hash"), ClientType.valueOf(rs.getString("type")));
	}
}
