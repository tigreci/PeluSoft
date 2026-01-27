package com.tigreci.pelusoft.dao.sqlite;

import com.tigreci.pelusoft.dao.InventoryDao;
import com.tigreci.pelusoft.db.DatabaseManager;
import com.tigreci.pelusoft.model.InventoryItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteInventoryDao extends SqliteGenericDao<InventoryItem, Long> implements InventoryDao {

    @Override
    public Optional<InventoryItem> findById(Long id) {
        String sql = "SELECT id, salon_id, sku, name, quantity, reorder_level, cost FROM inventory WHERE id = ?";
        try (Connection c = getConnection("default"); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    InventoryItem it = mapRow(rs);
                    return Optional.of(it);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return Optional.empty();
    }

    @Override
    public List<InventoryItem> findAll() {
        String sql = "SELECT id, salon_id, sku, name, quantity, reorder_level, cost FROM inventory";
        List<InventoryItem> list = new ArrayList<>();
        try (Connection c = getConnection("default"); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public InventoryItem save(InventoryItem entity) {
        String sql = "INSERT INTO inventory(salon_id, sku, name, quantity, reorder_level, cost) VALUES(?,?,?,?,?,?)";
        try (Connection c = getConnection(entity.getSalonId() == null ? "default" : entity.getSalonId().toString());
             PreparedStatement ps = c.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, entity.getSalonId() == null ? 0L : entity.getSalonId());
            ps.setString(2, entity.getSku());
            ps.setString(3, entity.getName());
            ps.setInt(4, entity.getQuantity());
            ps.setInt(5, entity.getReorderLevel());
            ps.setDouble(6, entity.getCost());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getLong(1));
                }
            }
            return entity;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public InventoryItem update(InventoryItem entity) {
        String sql = "UPDATE inventory SET sku=?, name=?, quantity=?, reorder_level=?, cost=? WHERE id=?";
        try (Connection c = getConnection(entity.getSalonId() == null ? "default" : entity.getSalonId().toString()); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, entity.getSku());
            ps.setString(2, entity.getName());
            ps.setInt(3, entity.getQuantity());
            ps.setInt(4, entity.getReorderLevel());
            ps.setDouble(5, entity.getCost());
            ps.setLong(6, entity.getId());
            ps.executeUpdate();
            return entity;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM inventory WHERE id = ?";
        try (Connection c = getConnection("default"); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<InventoryItem> findBySalonCode(String salonCode) {
        // resolve salon code -> salon id
        Long salonId = findSalonIdByCode(salonCode);
        if (salonId == null) return new ArrayList<>();
        String sql = "SELECT id, salon_id, sku, name, quantity, reorder_level, cost FROM inventory WHERE salon_id = ?";
        List<InventoryItem> list = new ArrayList<>();
        try (Connection c = getConnection(salonCode); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, salonId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public List<InventoryItem> findLowStock(String salonCode, int threshold) {
        Long salonId = findSalonIdByCode(salonCode);
        if (salonId == null) return new ArrayList<>();
        String sql = "SELECT id, salon_id, sku, name, quantity, reorder_level, cost FROM inventory WHERE salon_id = ? AND quantity <= ?";
        List<InventoryItem> list = new ArrayList<>();
        try (Connection c = getConnection(salonCode); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, salonId);
            ps.setInt(2, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    private InventoryItem mapRow(ResultSet rs) throws SQLException {
        InventoryItem it = new InventoryItem();
        it.setId(rs.getLong("id"));
        it.setSalonId(rs.getLong("salon_id"));
        it.setSku(rs.getString("sku"));
        it.setName(rs.getString("name"));
        it.setQuantity(rs.getInt("quantity"));
        it.setReorderLevel(rs.getInt("reorder_level"));
        it.setCost(rs.getDouble("cost"));
        return it;
    }

}
