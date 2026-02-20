package edu.univ.erp.util;

import java.security.MessageDigest;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

public class PasswordUtil {

    public static String hashPassword(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean verifyPassword(String plain, String hashed) {
        return hashPassword(plain).equals(hashed);
    }
    

}