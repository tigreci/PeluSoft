package com.tigreci.pelusoft.security;

/**
 * Abstracción para leer secretos/passphrases por nombre lógico.
 * Implementaciones concretas pueden usar DPAPI (Windows), un keyring, o un fichero cifrado.
 */
public interface SecretProvider {
    /**
     * Devuelve la passphrase en claro para el nombre lógico indicado.
     * @param secretKeyName nombre lógico del secreto (sin extensión)
     * @return passphrase en texto plano
     * @throws RuntimeException si no se puede obtener el secreto
     */
    String getPassphrase(String secretKeyName);
}

