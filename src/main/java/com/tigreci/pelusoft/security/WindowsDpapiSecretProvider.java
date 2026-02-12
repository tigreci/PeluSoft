package com.tigreci.pelusoft.security;

/**
 * Implementación de SecretProvider para Windows DPAPI.
 * Simple wrapper alrededor de DPAPIHelper para permitir reemplazo en el futuro.
 */
public class WindowsDpapiSecretProvider implements SecretProvider {

    @Override
    public String getPassphrase(String secretKeyName) {
        return DPAPIHelper.getPassphrase(secretKeyName);
    }
}
