package com.example.ciphervault.crypto;

import java.io.ByteArrayOutputStream;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class AesEncryptor {

    private static final int KEY_LENGTH = 256;
    private static final int ITERATIONS = 65536;

    public static SecretKey deriveKey(char[] password, byte[] salt) {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
            byte[] keyBytes = factory.generateSecret(spec).getEncoded();
            return new SecretKeySpec(keyBytes, "AES");
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Failed to derive key", e);
        }
    }

    public static byte[] encrypt(byte[] plaintext, char[] password) {
        try {
            byte[] salt = new byte[16];
            byte[] iv = new byte[12];
            SecureRandom random = new SecureRandom();
            random.nextBytes(salt);
            random.nextBytes(iv);

            SecretKey key = deriveKey(password, salt);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(128, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, spec);

            byte[] ciphertext = cipher.doFinal(plaintext);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            outputStream.write(salt);
            outputStream.write(iv);
            outputStream.write(ciphertext);
            return outputStream.toByteArray();
            // your part: combine salt + iv + ciphertext into one byte array, and return it
            // hint: ByteArrayOutputStream has a write(byte[]) method, and toByteArray() at
            // the end

        } catch (Exception e) {
            throw new RuntimeException("Encryption failed", e);
        }
    }

    public static byte[] decrypt(byte[] input, char[] password) {
        try {
            byte[] salt = Arrays.copyOfRange(input, 0, 16);
            byte[] iv = Arrays.copyOfRange(input, 16, 28);
            byte[] ciphertext = Arrays.copyOfRange(input, 28, input.length);

            // your part:
            // 1. derive the key the same way encrypt() did — deriveKey(password, salt)
            SecretKey secretKey = deriveKey(password, salt);
            // 2. get a Cipher instance, same algorithm string as encrypt():
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            // "AES/GCM/NoPadding"
            // 3. build a GCMParameterSpec(128, iv) — same as encrypt
            GCMParameterSpec spec = new GCMParameterSpec(128, iv);
            // 4. cipher.init(...) — but this time use Cipher.DECRYPT_MODE, not ENCRYPT_MODE
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec);
            // 5. return cipher.doFinal(ciphertext)
            return cipher.doFinal(ciphertext);

        } catch (Exception e) {
            throw new RuntimeException("Decryption failed — wrong password or corrupted file", e);
        }
    }
}