package com.gabriel.estoqueapp.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Hash de senha com salt aleatório (SHA-256). Garante que a senha nunca é
 * gravada em texto puro no banco local. Em um backend real de produção o
 * ideal seria usar BCrypt/Argon2 no servidor, mas para este app 100% local
 * isso já resolve o problema mais grave de segurança.
 */
public class PasswordUtils {

    private PasswordUtils() {
    }

    public static String gerarSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return bytesParaHex(salt);
    }

    public static String gerarHash(String senha, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt.getBytes());
            byte[] hash = digest.digest(senha.getBytes());
            return bytesParaHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean senhaConfere(String senhaDigitada, String salt, String hashSalvo) {
        String hashDigitado = gerarHash(senhaDigitada, salt);
        return hashDigitado.equals(hashSalvo);
    }

    private static String bytesParaHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
