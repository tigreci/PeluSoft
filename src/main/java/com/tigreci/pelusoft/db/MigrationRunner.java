package com.tigreci.pelusoft.db;

/**
 * Utility runner to apply Flyway migrations from the packaged jar.
 * Usage: java -cp PeluSoft.jar com.tigreci.pelusoft.db.MigrationRunner <salonCode>
 */
public class MigrationRunner {
    public static void main(String[] args) {
        String salon = "default";
        if (args.length > 0) salon = args[0];
        try {
            DatabaseManager.ensureDataDir();
            DatabaseManager.applyMigrations(salon);
            System.out.println("Migrations applied for salon: " + salon);
        } catch (Exception e) {
            System.err.println("Migration failed: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(2);
        }
    }
}

