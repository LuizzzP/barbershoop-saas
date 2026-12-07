package com.barbershop.repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.barbershop.model.ServiceItem;
import com.barbershop.model.Shop;
import com.barbershop.model.WorkShift;

/** Barbearias e as tabelas que pertencem a elas: servicos, turnos e dias fechados. */
@Repository
public class ShopRepository {

	private final Database db;

	public ShopRepository(Database db) {
		this.db = db;
	}

	// ---------- barbearias ----------

	public List<Shop> findAll() {
		return db.execute(con -> {
			List<Shop> shops = new ArrayList<>();
			try (Statement st = con.createStatement();
					ResultSet rs = st.executeQuery("SELECT id, owner_id, name FROM shops ORDER BY id")) {
				while (rs.next()) {
					shops.add(load(con, rs.getLong("id"), rs.getLong("owner_id"), rs.getString("name")));
				}
			}
			return shops;
		});
	}

	public Optional<Shop> findById(long id) {
		return db.execute(con -> findById(con, id));
	}

	public Shop create(long ownerId, String name, List<ServiceItem> services,
			List<WorkShift> shifts, List<DayOfWeek> closedDays) {
		return db.inTransaction(con -> {
			try (PreparedStatement ps = con.prepareStatement("INSERT INTO shops (owner_id, name) VALUES (?, ?)")) {
				ps.setLong(1, ownerId);
				ps.setString(2, name);
				ps.executeUpdate();
			}
			long shopId = Database.lastInsertId(con);
			for (ServiceItem s : services) {
				insertService(con, shopId, s.name(), s.minutes(), s.price());
			}
			replaceShifts(con, shopId, shifts);
			replaceClosedDays(con, shopId, closedDays);
			return findById(con, shopId).orElseThrow();
		});
	}

	/** Campos nulos nao sao alterados. */
	public Optional<Shop> update(long id, String name, List<WorkShift> shifts, List<DayOfWeek> closedDays) {
		return db.inTransaction(con -> {
			if (findById(con, id).isEmpty()) {
				return Optional.<Shop>empty();
			}
			if (name != null) {
				try (PreparedStatement ps = con.prepareStatement("UPDATE shops SET name = ? WHERE id = ?")) {
					ps.setString(1, name);
					ps.setLong(2, id);
					ps.executeUpdate();
				}
			}
			if (shifts != null) {
				replaceShifts(con, id, shifts);
			}
			if (closedDays != null) {
				replaceClosedDays(con, id, closedDays);
			}
			return findById(con, id);
		});
	}

	/** Apaga a barbearia; servicos, turnos, dias fechados e agendamentos saem junto (ON DELETE CASCADE). */
	public boolean delete(long id) {
		return db.execute(con -> {
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM shops WHERE id = ?")) {
				ps.setLong(1, id);
				return ps.executeUpdate() > 0;
			}
		});
	}

	// ---------- servicos ----------

	public ServiceItem addService(long shopId, String name, int minutes, double price) {
		return db.execute(con -> {
			long id = insertService(con, shopId, name, minutes, price);
			return new ServiceItem(id, shopId, name, minutes, price);
		});
	}

	public Optional<ServiceItem> findService(long shopId, long serviceId) {
		return db.execute(con -> {
			try (PreparedStatement ps = con.prepareStatement(
					"SELECT id, shop_id, name, minutes, price FROM services WHERE id = ? AND shop_id = ?")) {
				ps.setLong(1, serviceId);
				ps.setLong(2, shopId);
				try (ResultSet rs = ps.executeQuery()) {
					return rs.next() ? Optional.of(mapService(rs)) : Optional.<ServiceItem>empty();
				}
			}
		});
	}

	public void updateService(long serviceId, String name, int minutes, double price) {
		db.execute(con -> {
			try (PreparedStatement ps = con.prepareStatement(
					"UPDATE services SET name = ?, minutes = ?, price = ? WHERE id = ?")) {
				ps.setString(1, name);
				ps.setInt(2, minutes);
				ps.setDouble(3, price);
				ps.setLong(4, serviceId);
				return ps.executeUpdate();
			}
		});
	}

	public void deleteService(long serviceId) {
		db.execute(con -> {
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM services WHERE id = ?")) {
				ps.setLong(1, serviceId);
				return ps.executeUpdate();
			}
		});
	}

	public boolean serviceHasAppointments(long serviceId) {
		return db.execute(con -> {
			try (PreparedStatement ps = con.prepareStatement(
					"SELECT 1 FROM appointments WHERE service_id = ? LIMIT 1")) {
				ps.setLong(1, serviceId);
				try (ResultSet rs = ps.executeQuery()) {
					return rs.next();
				}
			}
		});
	}

	// ---------- auxiliares (sempre reutilizam a conexao recebida) ----------

	private Optional<Shop> findById(Connection con, long id) throws SQLException {
		try (PreparedStatement ps = con.prepareStatement("SELECT id, owner_id, name FROM shops WHERE id = ?")) {
			ps.setLong(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) {
					return Optional.empty();
				}
				return Optional.of(load(con, rs.getLong("id"), rs.getLong("owner_id"), rs.getString("name")));
			}
		}
	}

	private Shop load(Connection con, long id, long ownerId, String name) throws SQLException {
		List<ServiceItem> services = new ArrayList<>();
		try (PreparedStatement ps = con.prepareStatement(
				"SELECT id, shop_id, name, minutes, price FROM services WHERE shop_id = ? ORDER BY id")) {
			ps.setLong(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					services.add(mapService(rs));
				}
			}
		}
		List<WorkShift> shifts = new ArrayList<>();
		try (PreparedStatement ps = con.prepareStatement(
				"SELECT opening_time, closing_time FROM work_shifts WHERE shop_id = ? ORDER BY opening_time")) {
			ps.setLong(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					shifts.add(new WorkShift(LocalTime.parse(rs.getString("opening_time")),
							LocalTime.parse(rs.getString("closing_time"))));
				}
			}
		}
		List<DayOfWeek> closedDays = new ArrayList<>();
		try (PreparedStatement ps = con.prepareStatement(
				"SELECT day_of_week FROM closed_days WHERE shop_id = ? ORDER BY day_of_week")) {
			ps.setLong(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					closedDays.add(DayOfWeek.of(rs.getInt("day_of_week")));
				}
			}
		}
		return new Shop(id, ownerId, name, services, shifts, closedDays);
	}

	private long insertService(Connection con, long shopId, String name, int minutes, double price)
			throws SQLException {
		try (PreparedStatement ps = con.prepareStatement(
				"INSERT INTO services (shop_id, name, minutes, price) VALUES (?, ?, ?, ?)")) {
			ps.setLong(1, shopId);
			ps.setString(2, name);
			ps.setInt(3, minutes);
			ps.setDouble(4, price);
			ps.executeUpdate();
		}
		return Database.lastInsertId(con);
	}

	private void replaceShifts(Connection con, long shopId, List<WorkShift> shifts) throws SQLException {
		try (PreparedStatement ps = con.prepareStatement("DELETE FROM work_shifts WHERE shop_id = ?")) {
			ps.setLong(1, shopId);
			ps.executeUpdate();
		}
		for (WorkShift shift : shifts) {
			try (PreparedStatement ps = con.prepareStatement(
					"INSERT INTO work_shifts (shop_id, opening_time, closing_time) VALUES (?, ?, ?)")) {
				ps.setLong(1, shopId);
				ps.setString(2, shift.opening().toString());
				ps.setString(3, shift.closing().toString());
				ps.executeUpdate();
			}
		}
	}

	private void replaceClosedDays(Connection con, long shopId, List<DayOfWeek> days) throws SQLException {
		try (PreparedStatement ps = con.prepareStatement("DELETE FROM closed_days WHERE shop_id = ?")) {
			ps.setLong(1, shopId);
			ps.executeUpdate();
		}
		for (DayOfWeek day : days) {
			try (PreparedStatement ps = con.prepareStatement(
					"INSERT INTO closed_days (shop_id, day_of_week) VALUES (?, ?)")) {
				ps.setLong(1, shopId);
				ps.setInt(2, day.getValue());
				ps.executeUpdate();
			}
		}
	}

	private ServiceItem mapService(ResultSet rs) throws SQLException {
		return new ServiceItem(rs.getLong("id"), rs.getLong("shop_id"), rs.getString("name"),
				rs.getInt("minutes"), rs.getDouble("price"));
	}
}
