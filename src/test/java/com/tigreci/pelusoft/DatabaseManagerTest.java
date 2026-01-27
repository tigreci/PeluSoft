package com.tigreci.pelusoft;

import com.tigreci.pelusoft.db.DatabaseManager;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class DatabaseManagerTest {

    @Test
    public void testApplyMigrations() {
        assertDoesNotThrow(() -> {
            DatabaseManager.ensureDataDir();
            DatabaseManager.applyMigrations("test");
            File f = new File(System.getProperty("user.home") + File.separator + "pelusoft-data" + File.separator + "pelusoft-test.db");
            // file may not exist until migrations run; we only assert no exception
        });
    }
}

