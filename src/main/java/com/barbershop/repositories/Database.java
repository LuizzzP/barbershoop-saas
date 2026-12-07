package com.barbershop.repositories;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.springframework.stereotype.Component;

import com.barbershop.exceptions.DatabaseException;

/**
 * Ponto unico de acesso ao banco. Abre a conexao, liga as chaves estrangeiras
 * (o SQLite as desliga por padrao) e converte SQLException em DatabaseException.
 * Com pool de uma conexao, nenhum trecho pode abrir outra enquanto usa a sua:
 * por isso os repositorios sempre reutilizam a Connection recebida.
 */
@Component
public class Database {

	@FunctionalInterface
	public interface SqlWork<T> {
		T run(Connection con) throws SQLException;
	}

	private final DataSource dataSource;

	public Database(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	private Connection open() throws SQLException {
		Connection con = dataSource.getConnection();
		try (Statement st = con.createStatement()) {
			st.execute("PRAGMA foreign_keys = ON");
		} catch (SQLException e) {
			con.close();
			throw e;
		}
		return con;
	}

	/** Executa uma consulta ou um comando isolado. */
	public <T> T execute(SqlWork<T> work) {
		try (Connection con = open()) {
			return work.run(con);
		} catch (SQLException e) {
			throw new DatabaseException(e);
		}
	}

	/** Executa varios comandos como uma unidade: ou todos valem, ou nenhum. */
	public <T> T inTransaction(SqlWork<T> work) {
		try (Connection con = open()) {
			con.setAutoCommit(false);
			try {
				T result = work.run(con);
				con.commit();
				return result;
			} catch (SQLException | RuntimeException e) {
				con.rollback();
				throw e;
			}
		} catch (SQLException e) {
			throw new DatabaseException(e);
		}
	}

	/** Id da ultima linha inserida nesta conexao. */
	public static long lastInsertId(Connection con) throws SQLException {
		try (Statement st = con.createStatement();
				ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
			rs.next();
			return rs.getLong(1);
		}
	}
}
