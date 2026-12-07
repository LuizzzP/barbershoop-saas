package com.barbershop.repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.barbershop.enums.AppointmentStatus;
import com.barbershop.model.Appointment;

@Repository
public class AppointmentRepository {

	/** Formato fixo: como o texto e sempre igual, comparar datas como texto funciona no SQL. */
	public static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

	private static final String SELECT = """
			SELECT a.id, a.shop_id, s.name AS shop_name, a.client_id, u.name AS client_name,
			       a.service_id, sv.name AS service_name, sv.price,
			       a.start_time, a.end_time, a.status
			FROM appointments a
			JOIN shops s ON s.id = a.shop_id
			JOIN users u ON u.id = a.client_id
			JOIN services sv ON sv.id = a.service_id
			""";

	private final Database db;

	public AppointmentRepository(Database db) {
		this.db = db;
	}

	public Optional<Appointment> findById(long id) {
		return db.execute(con -> findById(con, id));
	}

	/** Filtros opcionais: dia (pelo inicio do agendamento) e status. */
	public List<Appointment> findByShop(long shopId, LocalDate date, AppointmentStatus status) {
		return db.execute(con -> {
			StringBuilder sql = new StringBuilder(SELECT).append("WHERE a.shop_id = ? ");
			if (date != null) {
				sql.append("AND a.start_time >= ? AND a.start_time < ? ");
			}
			if (status != null) {
				sql.append("AND a.status = ? ");
			}
			sql.append("ORDER BY a.start_time");
			try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
				int i = 1;
				ps.setLong(i++, shopId);
				if (date != null) {
					ps.setString(i++, date.atStartOfDay().format(FORMAT));
					ps.setString(i++, date.plusDays(1).atStartOfDay().format(FORMAT));
				}
				if (status != null) {
					ps.setString(i++, status.name());
				}
				return readAll(ps);
			}
		});
	}

	public List<Appointment> findByClient(long clientId) {
		return db.execute(con -> {
			try (PreparedStatement ps = con.prepareStatement(
					SELECT + "WHERE a.client_id = ? ORDER BY a.start_time")) {
				ps.setLong(1, clientId);
				return readAll(ps);
			}
		});
	}

	/** Agendamentos do dia que ainda ocupam horario (tudo, menos os cancelados). */
	public List<Appointment> findActiveByShopAndDay(long shopId, LocalDate date) {
		return db.execute(con -> {
			try (PreparedStatement ps = con.prepareStatement(SELECT
					+ "WHERE a.shop_id = ? AND a.status <> 'CANCELLED' "
					+ "AND a.start_time >= ? AND a.start_time < ? ORDER BY a.start_time")) {
				ps.setLong(1, shopId);
				ps.setString(2, date.atStartOfDay().format(FORMAT));
				ps.setString(3, date.plusDays(1).atStartOfDay().format(FORMAT));
				return readAll(ps);
			}
		});
	}

	/**
	 * Confere se o horario esta livre e grava, tudo na mesma transacao.
	 * O synchronized impede que dois pedidos simultaneos passem na conferencia
	 * antes de qualquer um deles gravar (vale para um unico servidor em execucao).
	 * Devolve vazio quando o horario ja esta ocupado.
	 */
	public synchronized Optional<Appointment> insertIfFree(long shopId, long clientId, long serviceId,
			LocalDateTime start, LocalDateTime end) {
		return db.inTransaction(con -> {
			try (PreparedStatement ps = con.prepareStatement(
					"SELECT 1 FROM appointments WHERE shop_id = ? AND status <> 'CANCELLED' "
							+ "AND start_time < ? AND end_time > ? LIMIT 1")) {
				ps.setLong(1, shopId);
				ps.setString(2, end.format(FORMAT));
				ps.setString(3, start.format(FORMAT));
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						return Optional.<Appointment>empty();
					}
				}
			}
			try (PreparedStatement ps = con.prepareStatement(
					"INSERT INTO appointments (shop_id, client_id, service_id, start_time, end_time, status) "
							+ "VALUES (?, ?, ?, ?, ?, 'PENDING')")) {
				ps.setLong(1, shopId);
				ps.setLong(2, clientId);
				ps.setLong(3, serviceId);
				ps.setString(4, start.format(FORMAT));
				ps.setString(5, end.format(FORMAT));
				ps.executeUpdate();
			}
			return findById(con, Database.lastInsertId(con));
		});
	}

	public void updateStatus(long id, AppointmentStatus status) {
		db.execute(con -> {
			try (PreparedStatement ps = con.prepareStatement("UPDATE appointments SET status = ? WHERE id = ?")) {
				ps.setString(1, status.name());
				ps.setLong(2, id);
				return ps.executeUpdate();
			}
		});
	}

	public boolean delete(long id) {
		return db.execute(con -> {
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM appointments WHERE id = ?")) {
				ps.setLong(1, id);
				return ps.executeUpdate() > 0;
			}
		});
	}

	private Optional<Appointment> findById(Connection con, long id) throws SQLException {
		try (PreparedStatement ps = con.prepareStatement(SELECT + "WHERE a.id = ?")) {
			ps.setLong(1, id);
			List<Appointment> found = readAll(ps);
			return found.isEmpty() ? Optional.empty() : Optional.of(found.get(0));
		}
	}

	private List<Appointment> readAll(PreparedStatement ps) throws SQLException {
		List<Appointment> list = new ArrayList<>();
		try (ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(new Appointment(rs.getLong("id"), rs.getLong("shop_id"), rs.getString("shop_name"),
						rs.getLong("client_id"), rs.getString("client_name"),
						rs.getLong("service_id"), rs.getString("service_name"), rs.getDouble("price"),
						LocalDateTime.parse(rs.getString("start_time")), LocalDateTime.parse(rs.getString("end_time")),
						AppointmentStatus.valueOf(rs.getString("status"))));
			}
		}
		return list;
	}
}
