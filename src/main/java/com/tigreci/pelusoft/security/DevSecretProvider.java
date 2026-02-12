package com.tigreci.pelusoft.security;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;

/**
 * Proveedor sencillo para desarrollo/entornos no-Windows.
 * Orden de resolución:
 * 1) System property "pelusoft.secret.<name>"
 * 2) Environment variable "PELUSOFT_SECRET_<NAME_UPPER>"
 * 3) File in ${user.home}/.pelusoft/secrets/<name>.txt (UTF-8)
 */
public class DevSecretProvider implements SecretProvider {

    @Override
    public String getPassphrase(String secretKeyName) {
        // 1) system property
        String prop = System.getProperty("pelusoft.secret." + secretKeyName);
        if (prop != null && !prop.isEmpty()) return prop;

        // 2) environment variable
        String envName = ("PELUSOFT_SECRET_" + secretKeyName).toUpperCase(Locale.ROOT);
        String env = System.getenv(envName);
        if (env != null && !env.isEmpty()) return env;

        // 3) file in user home
        String userHome = System.getProperty("user.home");
        if (userHome != null) {
            File f = new File(userHome + File.separator + ".pelusoft" + File.separator + "secrets" + File.separator + secretKeyName + ".txt");
            if (f.exists()) {
                try {
                    byte[] b = Files.readAllBytes(f.toPath());
                    return new String(b, StandardCharsets.UTF_8).trim();
                } catch (Exception e) {
                    throw new IllegalStateException("Failed to read dev secret file: " + f.getAbsolutePath(), e);
                }
            }
        }

        throw new IllegalStateException("Dev secret not found for: " + secretKeyName + ". Set system property 'pelusoft.secret." + secretKeyName + "' or env var '" + envName + "' or create file in ~/.pelusoft/secrets/" + secretKeyName + ".txt");
    }
}

