package com.tigreci.pelusoft.dao.sqlite;

import com.tigreci.pelusoft.dao.AppointmentDao;
import com.tigreci.pelusoft.model.Appointment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteAppointmentDao extends SqliteGenericDao<Appointment, Long> implements AppointmentDao {

    @Override
    public Optional<Appointment> findById(Long id) {
        String sql = "SELECT id, salon_id, client_id, employee_id, service_id, start_time, end_time, status FROM appointments WHERE id = ?";
        try (Connection c = getConnection("default"); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return Optional.of(mapRow(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    @Override
    public List<Appointment> findAll() {
        String sql = "SELECT id, salon_id, client_id, employee_id, service_id, start_time, end_time, status FROM appointments";
        List<Appointment> list = new ArrayList<>();
        try (Connection c = getConnection("default"); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override
    public Appointment save(Appointment entity) {
        String sql = "INSERT INTO appointments(salon_id, client_id, employee_id, service_id, start_time, end_time, status) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = getConnection(entity.getSalonId() == null ? "default" : entity.getSalonId().toString());
             PreparedStatement ps = c.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, entity.getSalonId() == null ? 0L : entity.getSalonId());
            ps.setObject(2, entity.getClientId());
            ps.setObject(3, entity.getEmployeeId());
            ps.setObject(4, entity.getServiceId());
            ps.setTimestamp(5, entity.getStartTime() == null ? null : Timestamp.valueOf(entity.getStartTime()));
            ps.setTimestamp(6, entity.getEndTime() == null ? null : Timestamp.valueOf(entity.getEndTime()));
            ps.setString(7, entity.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) entity.setId(keys.getLong(1)); }
            return entity;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public Appointment update(Appointment entity) {
        String sql = "UPDATE appointments SET client_id=?, employee_id=?, service_id=?, start_time=?, end_time=?, status=? WHERE id=?";
        try (Connection c = getConnection(entity.getSalonId() == null ? "default" : entity.getSalonId().toString()); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, entity.getClientId());
            ps.setObject(2, entity.getEmployeeId());
            ps.setObject(3, entity.getServiceId());
            ps.setTimestamp(4, entity.getStartTime() == null ? null : Timestamp.valueOf(entity.getStartTime()));
            ps.setTimestamp(5, entity.getEndTime() == null ? null : Timestamp.valueOf(entity.getEndTime()));
            ps.setString(6, entity.getStatus());
            ps.setLong(7, entity.getId());
            ps.executeUpdate();
            return entity;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM appointments WHERE id = ?";
        try (Connection c = getConnection("default"); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<Appointment> findBySalonCodeAndRange(String salonCode, LocalDateTime from, LocalDateTime to) {
        Long salonId = findSalonIdByCode(salonCode);
        if (salonId == null) return new ArrayList<>();
        String sql = "SELECT id, salon_id, client_id, employee_id, service_id, start_time, end_time, status FROM appointments WHERE salon_id = ? AND start_time >= ? AND start_time <= ?";
        List<Appointment> list = new ArrayList<>();
        try (Connection c = getConnection(salonCode); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, salonId);
            ps.setTimestamp(2, from == null ? null : Timestamp.valueOf(from));
            ps.setTimestamp(3, to == null ? null : Timestamp.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    private Appointment mapRow(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getLong("id"));
        a.setSalonId(rs.getLong("salon_id"));
        a.setClientId(rs.getObject("client_id") == null ? null : rs.getLong("client_id"));
        a.setEmployeeId(rs.getObject("employee_id") == null ? null : rs.getLong("employee_id"));
        a.setServiceId(rs.getObject("service_id") == null ? null : rs.getLong("service_id"));
        Timestamp t1 = rs.getTimestamp("start_time"); if (t1 != null) a.setStartTime(t1.toLocalDateTime());
        Timestamp t2 = rs.getTimestamp("end_time"); if (t2 != null) a.setEndTime(t2.toLocalDateTime());
        a.setStatus(rs.getString("status"));
        return a;
    }
}
