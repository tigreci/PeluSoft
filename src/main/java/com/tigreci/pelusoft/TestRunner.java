package com.tigreci.pelusoft;

import com.tigreci.pelusoft.db.DatabaseManager;
import com.tigreci.pelusoft.db.MigrationRunner;
import com.tigreci.pelusoft.dao.sqlite.SqliteInventoryDao;
import com.tigreci.pelusoft.model.InventoryItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * TestRunner: aplica migraciones y ejecuta un CRUD de ejemplo en la DB del salon 'test'.
 * Uso: java -cp target/PeluSoft-1.0-SNAPSHOT.jar com.tigreci.pelusoft.TestRunner
 */
public class TestRunner {

    public static void main(String[] args) {
        String salonCode = "test";
        try {
            System.out.println("Ensuring data directory...");
            DatabaseManager.ensureDataDir();

            System.out.println("Applying migrations for salon: " + salonCode);
            MigrationRunner.main(new String[]{salonCode});

            // Ensure there's a salon row with code 'test'
            ensureSalonRow(salonCode);

            SqliteInventoryDao dao = new SqliteInventoryDao();

            // Insert sample item
            InventoryItem item = new InventoryItem();
            item.setSalonId(getSalonId(salonCode));
            item.setSku("SKU-001");
            item.setName("Shampoo Sample");
            item.setQuantity(10);
            item.setReorderLevel(2);
            item.setCost(3.5);

            System.out.println("Saving inventory item...");
            dao.save(item);
            System.out.println("Saved item id=" + item.getId());

            System.out.println("Listing inventory for salon '" + salonCode + "':");
            List<InventoryItem> items = dao.findBySalonCode(salonCode);
            for (InventoryItem it : items) {
                System.out.println(" - " + it.getId() + " | " + it.getSku() + " | " + it.getName() + " | qty=" + it.getQuantity());
            }

            System.out.println("TestRunner completed.");
        } catch (Exception e) {
            System.err.println("TestRunner failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void ensureSalonRow(String salonCode) throws SQLException {
        try (Connection c = DatabaseManager.getConnection(salonCode, false)) {
            // Check if salon with code exists
            String q = "SELECT id FROM salon WHERE code = ? LIMIT 1";
            try (PreparedStatement ps = c.prepareStatement(q)) {
                ps.setString(1, salonCode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return; // exists
                }
            }

            // Insert salon row
            String ins = "INSERT INTO salon(code, name) VALUES(?,?)";
            try (PreparedStatement ps = c.prepareStatement(ins)) {
                ps.setString(1, salonCode);
                ps.setString(2, "Salon de prueba");
                ps.executeUpdate();
            }
        }
    }

    private static Long getSalonId(String salonCode) throws SQLException {
        try (Connection c = DatabaseManager.getConnection(salonCode, false)) {
            String q = "SELECT id FROM salon WHERE code = ? LIMIT 1";
            try (PreparedStatement ps = c.prepareStatement(q)) {
                ps.setString(1, salonCode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return rs.getLong("id");
                }
            }
        }
        return null;
    }
}

