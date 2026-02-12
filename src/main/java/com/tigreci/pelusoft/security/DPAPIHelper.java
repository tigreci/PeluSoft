package com.tigreci.pelusoft.security;

import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Crypt32;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.Kernel32Util;
import com.sun.jna.platform.win32.WinCrypt;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;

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

    private static byte[] decryptDpapi(byte[] protectedBlob) {
        // Prepare DATA_BLOB for input
        // DATA_BLOB is the Win32 structure used by CryptProtectData / CryptUnprotectData:
        // - cbData (DWORD) length of the buffer
        // - pbData (BYTE*) pointer to the data buffer
        // JNA provides a mapping as WinCrypt.DATA_BLOB which helps marshalling the bytes to native code.
        WinCrypt.DATA_BLOB inBlob = new WinCrypt.DATA_BLOB(protectedBlob);
        WinCrypt.DATA_BLOB outBlob = new WinCrypt.DATA_BLOB();
        boolean res;
        try {
            // Pass null for optional parameters. If this is not Windows or JNA is missing
            // the native call will throw UnsatisfiedLinkError / NoClassDefFoundError.
            res = Crypt32.INSTANCE.CryptUnprotectData(inBlob, null, null, null, null, 0, outBlob);
        } catch (UnsatisfiedLinkError | NoClassDefFoundError e) {
            // Native library not available or running on non-Windows platform
            throw new IllegalStateException("Native call to CryptUnprotectData failed - ensure you're running on Windows with JNA on the classpath", e);
        }
        if (!res) {
            int err = Kernel32.INSTANCE.GetLastError();
            String winMsg = Kernel32Util.formatMessageFromLastErrorCode(err);
            throw new IllegalStateException("CryptUnprotectData failed, Win32 error=" + err + " - " + winMsg);
        }
        try {
            Pointer p = outBlob.pbData;
            int len = outBlob.cbData; // WinCrypt.DATA_BLOB.cbData is an int in JNA
            if (p == null || len <= 0) {
                throw new IllegalStateException("CryptUnprotectData returned empty data (pbData=null or length=" + len + ")");
            }
            return p.getByteArray(0, len);
        } finally {
            if (outBlob.pbData != null) {
                Kernel32.INSTANCE.LocalFree(outBlob.pbData);
            }
        }
    }
}
