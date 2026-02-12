package com.tigreci.pelusoft.security;

/**
 * Factory simple para obtener una implementación de SecretProvider según el OS.
 * Actualmente devuelve la implementación WindowsDPAPI para Windows y DevSecretProvider en otras plataformas.
 */
public final class SecretProviderFactory {

    private SecretProviderFactory() {}

    public static SecretProvider getProvider() {
        String os = System.getProperty("os.name");
        if (os != null && os.toLowerCase().contains("windows")) {
            return new WindowsDpapiSecretProvider();
        }
        // Fallback para desarrollo/no-Windows: lee variables/properties/archivo local
        return new DevSecretProvider();
    }
}
