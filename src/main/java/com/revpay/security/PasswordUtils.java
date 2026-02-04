package com.revpay.security;

import org.mindrot.jbcrypt.BCrypt;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PasswordUtils {

    private static final Logger logger = LogManager.getLogger(PasswordUtils.class);

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            logger.warn("Attempt to hash null or empty password");
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        String hashed = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        logger.debug("Password hashed successfully");
        return hashed;
    }

    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            logger.warn("Null password or hash provided for verification");
            return false;
        }
        try {
            boolean matches = BCrypt.checkpw(plainPassword, hashedPassword);
            logger.debug("Password verification result: " + matches);
            return matches;
        } catch (Exception e) {
            logger.error("Error verifying password: " + e.getMessage());
            return false;
        }
    }

    public static String hashPin(String plainPin) {
        if (plainPin == null || plainPin.isEmpty()) {
            logger.warn("Attempt to hash null or empty PIN");
            throw new IllegalArgumentException("PIN cannot be null or empty");
        }
        String hashed = BCrypt.hashpw(plainPin, BCrypt.gensalt());
        logger.debug("PIN hashed successfully");
        return hashed;
    }

    public static boolean verifyPin(String plainPin, String hashedPin) {
        if (plainPin == null || hashedPin == null) {
            logger.warn("Null PIN or hash provided for verification");
            return false;
        }
        try {
            boolean matches = BCrypt.checkpw(plainPin, hashedPin);
            logger.debug("PIN verification result: " + matches);
            return matches;
        } catch (Exception e) {
            logger.error("Error verifying PIN: " + e.getMessage());
            return false;
        }
    }
}
