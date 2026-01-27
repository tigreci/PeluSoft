package com.tigreci.pelusoft.dao.sqlite;

import com.tigreci.pelusoft.dao.ClientDao;
import com.tigreci.pelusoft.model.Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteClientDao extends SqliteGenericDao<Client, Long> implements ClientDao {

    @Override
    public Optional<Client> findById(Long id) {
        String sql = "SELECT id, salon_id, first_name, last_name, phone, email, notes, created_at FROM clients WHERE id = ?";
        try (Connection c = getConnection("default"); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return Optional.empty();
    }

    @Override
    public List<Client> findAll() {
        String sql = "SELECT id, salon_id, first_name, last_name, phone, email, notes, created_at FROM clients";
        List<Client> list = new ArrayList<>();
        try (Connection c = getConnection("default"); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override
    public Client save(Client entity) {
        String sql = "INSERT INTO clients(salon_id, first_name, last_name, phone, email, notes) VALUES(?,?,?,?,?,?)";
        try (Connection c = getConnection(entity.getSalonCode() == null ? "default" : entity.getSalonCode());
             PreparedStatement ps = c.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, entity.getSalonCode() == null ? 0L : (findSalonIdByCode(entity.getSalonCode()) == null ? 0L : findSalonIdByCode(entity.getSalonCode())));
            ps.setString(2, entity.getFirstName());
            ps.setString(3, entity.getLastName());
            ps.setString(4, entity.getPhone());
            ps.setString(5, entity.getEmail());
            ps.setString(6, entity.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) entity.setId(keys.getLong(1)); }
            return entity;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public Client update(Client entity) {
        String sql = "UPDATE clients SET first_name=?, last_name=?, phone=?, email=?, notes=? WHERE id=?";
        try (Connection c = getConnection(entity.getSalonCode() == null ? "default" : entity.getSalonCode()); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());
            ps.setString(3, entity.getPhone());
            ps.setString(4, entity.getEmail());
            ps.setString(5, entity.getNotes());
            ps.setLong(6, entity.getId());
            ps.executeUpdate();
            return entity;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM clients WHERE id = ?";
        try (Connection c = getConnection("default"); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<Client> findBySalonCode(String salonCode) {
        Long salonId = findSalonIdByCode(salonCode);
        if (salonId == null) return new ArrayList<>();
        String sql = "SELECT id, salon_id, first_name, last_name, phone, email, notes, created_at FROM clients WHERE salon_id = ?";
        List<Client> list = new ArrayList<>();
        try (Connection c = getConnection(salonCode); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, salonId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override
    public List<Client> searchByName(String salonCode, String q) {
        Long salonId = findSalonIdByCode(salonCode);
        if (salonId == null) return new ArrayList<>();
        String sql = "SELECT id, salon_id, first_name, last_name, phone, email, notes, created_at FROM clients WHERE salon_id = ? AND (first_name LIKE ? OR last_name LIKE ?)";
        List<Client> list = new ArrayList<>();
        try (Connection c = getConnection(salonCode); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, salonId);
            String pattern = "%" + q + "%";
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setId(rs.getLong("id"));
        long sid = rs.getLong("salon_id");
        if (!rs.wasNull()) c.setSalonCode(String.valueOf(sid));
        c.setFirstName(rs.getString("first_name"));
        c.setLastName(rs.getString("last_name"));
        c.setPhone(rs.getString("phone"));
        c.setEmail(rs.getString("email"));
        c.setNotes(rs.getString("notes"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) c.setCreatedAt(ts.toLocalDateTime());
        return c;
    }
}
