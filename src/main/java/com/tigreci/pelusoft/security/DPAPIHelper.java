package com.tigreci.pelusoft.security;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.platform.win32.Crypt32;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.ptr.PointerByReference;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;
import java.util.List;

/**
 * DPAPIHelper using JNA to call CryptUnprotectData on Windows.
 *
 * File format expectation:
 * - The secret file must contain a Base64-encoded DPAPI protected blob (bytes) produced by PowerShell.
 *
 * Example PowerShell to create the file (run as the account that will read the secret):
 *   $secure = Read-Host -Prompt "Passphrase" -AsSecureString
 *   $b = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
 *   $ptr = [System.Runtime.InteropServices.Marshal]::PtrToStringBSTR($b)
 *   $bytes = [System.Text.Encoding]::Unicode.GetBytes($ptr)
 *   $protected = [System.Security.Cryptography.ProtectedData]::Protect($bytes, $null, 'CurrentUser')
 *   [System.Convert]::ToBase64String($protected) | Out-File -Encoding ASCII "$env:APPDATA\PeluSoft\secrets\db-passphrase.blob"
 *
 * The Java helper reads that Base64 blob and calls CryptUnprotectData to retrieve the plaintext bytes which are decoded as UTF-16 (Unicode) to string.
 */
public final class DPAPIHelper {

    private DPAPIHelper() {}

    /**
     * Lee la passphrase almacenada con el nombre indicado y la devuelve como String.
     * Busca el fichero en %APPDATA%\PeluSoft\secrets\<secretKeyName>.secret
     *
     * @param secretKeyName nombre lógico del secreto (sin extensión)
     * @return passphrase en claro
     */
    public static String getPassphrase(String secretKeyName) {
        String appdata = System.getenv("APPDATA");
        if (appdata == null || appdata.isEmpty()) {
            throw new IllegalStateException("APPDATA no definido en el entorno; DPAPI helper requiere Windows APPDATA");
        }
        File secretFile = new File(appdata + File.separator + "PeluSoft" + File.separator + "secrets" + File.separator + secretKeyName + ".blob");
        if (!secretFile.exists()) {
            throw new IllegalStateException("Secret file not found: " + secretFile.getAbsolutePath());
        }

        try {
            String b64 = Files.readString(secretFile.toPath(), StandardCharsets.US_ASCII).trim();
            byte[] protectedBytes = Base64.getDecoder().decode(b64);
            byte[] plaintext = decryptDpapi(protectedBytes);
            if (plaintext == null) throw new IllegalStateException("DPAPI decryption returned null");
            // data was protected from Unicode bytes (PowerShell used Unicode)
            return new String(plaintext, StandardCharsets.UTF_16LE);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read/unwrap secret: " + e.getMessage(), e);
        }
    }

    private static byte[] decryptDpapi(byte[] protectedBlob) throws Exception {
        // Prepare DATA_BLOB for input
        Crypt32.DATA_BLOB inBlob = new Crypt32.DATA_BLOB(protectedBlob);
        Crypt32.DATA_BLOB outBlob = new Crypt32.DATA_BLOB();
        boolean res = Crypt32.INSTANCE.CryptUnprotectData(inBlob, (PointerByReference) null, null, null, null, 0, outBlob);
        if (!res) {
            int err = Kernel32.INSTANCE.GetLastError();
            throw new IllegalStateException("CryptUnprotectData failed, Win32 error=" + err);
        }
        try {
            Pointer p = outBlob.pbData;
            int len = outBlob.cbData.intValue();
            byte[] data = p.getByteArray(0, len);
            return data;
        } finally {
            if (outBlob.pbData != null) {
                Kernel32.INSTANCE.LocalFree(outBlob.pbData);
            }
        }
    }
}
