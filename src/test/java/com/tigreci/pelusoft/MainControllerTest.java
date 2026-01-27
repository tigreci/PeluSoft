package com.tigreci.pelusoft;

import com.tigreci.pelusoft.ui.MainController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class MainControllerTest {

    @Test
    public void testInitialize() {
        assertDoesNotThrow(() -> {
            MainController c = new MainController();
            c.initialize();
        });
    }
}

