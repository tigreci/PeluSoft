package com.tigreci.pelusoft.db;

import org.flywaydb.core.Flyway;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseManager: gestiona conexiones SQLite / SQLCipher y migraciones Flyway.
 * - En perfil dev usa org.xerial sqlite-jdbc
 * - En perfil prod debe configurarse para usar SQLCipher y leer passphrase de DPAPI/KeyStore
 */
public class DatabaseManager {

    private static final String DEFAULT_DATA_DIR = System.getProperty("pelusoft.home", System.getProperty("user.home") + File.separator + "pelusoft-data");

    public static Connection getConnection(String salonCode, boolean prodProfile) throws SQLException {
        String dbPath = DEFAULT_DATA_DIR + File.separator + "pelusoft-" + salonCode + ".db";
        String url = "jdbc:sqlite:" + dbPath;
        if (prodProfile) {
            // TODO: integrar SQLCipher driver and passphrase handling
            // Example: url = "jdbc:sqlite:" + dbPath + "?cipher=sqlcipher&key='...'");
        }
        return DriverManager.getConnection(url);
    }

    public static void applyMigrations(String salonCode) {
        String dbPath = DEFAULT_DATA_DIR + File.separator + "pelusoft-" + salonCode + ".db";
        String url = "jdbc:sqlite:" + dbPath;
        Flyway flyway = Flyway.configure()
                .dataSource(url, null, null)
                .locations("classpath:db/migrations")
                .load();
        flyway.migrate();
    }

    public static void ensureDataDir() {
        File dir = new File(DEFAULT_DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static void backupDatabase(String salonCode, String targetFilePath) throws SQLException {
        // Simple backup: copy file. Ensure DB is closed by clients before calling.
        String dbPath = DEFAULT_DATA_DIR + File.separator + "pelusoft-" + salonCode + ".db";
        File src = new File(dbPath);
        File dst = new File(targetFilePath);
        try {
            java.nio.file.Files.copy(src.toPath(), dst.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            throw new SQLException("Backup failed: " + e.getMessage(), e);
        }
    }
}

