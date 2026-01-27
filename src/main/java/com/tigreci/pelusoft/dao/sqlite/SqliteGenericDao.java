package com.tigreci.pelusoft.dao.sqlite;

import com.tigreci.pelusoft.dao.GenericDao;
import com.tigreci.pelusoft.db.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementación base minimal para DAOs que usan SQLite.
 * Métodos concretos deben implementar consultas específicas.
 */
public abstract class SqliteGenericDao<T, ID> implements GenericDao<T, ID> {

    protected Connection getConnection(String salonCode) throws SQLException {
        return DatabaseManager.getConnection(salonCode, false);
    }

    @Override
    public Optional<T> findById(ID id) {
        throw new UnsupportedOperationException("Implement in subclass");
    }

    @Override
    public List<T> findAll() {
        throw new UnsupportedOperationException("Implement in subclass");
    }

    @Override
    public T save(T entity) {
        throw new UnsupportedOperationException("Implement in subclass");
    }

    @Override
    public T update(T entity) {
        throw new UnsupportedOperationException("Implement in subclass");
    }

    @Override
    public boolean deleteById(ID id) {
        throw new UnsupportedOperationException("Implement in subclass");
    }

    /**
     * Busca el id de salon por su código (code). Retorna null si no existe.
     */
    protected Long findSalonIdByCode(String salonCode) {
        String sql = "SELECT id FROM salon WHERE code = ? LIMIT 1";
        try (Connection c = getConnection(salonCode); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, salonCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong("id");
            }
        } catch (SQLException e) {
            // ignore and return null
        }
        return null;
    }
}
