package com.revpay.security;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TwoFactorAuthService {

    private static final Logger logger = LogManager.getLogger(TwoFactorAuthService.class);
    private static TwoFactorAuthService instance;
    private Map<Integer, String> userCodes = new HashMap<>();
    private Map<Integer, LocalDateTime> codeExpiry = new HashMap<>();

    private TwoFactorAuthService() {
    }

    public static synchronized TwoFactorAuthService getInstance() {
        if (instance == null) {
            instance = new TwoFactorAuthService();
        }
        return instance;
    }

    public String generateCode(int userId) {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        String codeStr = String.valueOf(code);
        userCodes.put(userId, codeStr);
        codeExpiry.put(userId, LocalDateTime.now().plusMinutes(5));
        logger.info("2FA code generated for user: " + userId);
        System.out.println("[2FA] Your verification code is: " + codeStr);
        return codeStr;
    }

    public boolean verifyCode(int userId, String code) {
        if (!userCodes.containsKey(userId)) {
            logger.warn("No 2FA code found for user: " + userId);
            return false;
        }
        LocalDateTime expiry = codeExpiry.get(userId);
        if (LocalDateTime.now().isAfter(expiry)) {
            logger.warn("2FA code expired for user: " + userId);
            userCodes.remove(userId);
            codeExpiry.remove(userId);
            return false;
        }
        String storedCode = userCodes.get(userId);
        boolean matches = storedCode.equals(code);
        if (matches) {
            logger.info("2FA code verified successfully for user: " + userId);
            userCodes.remove(userId);
            codeExpiry.remove(userId);
        } else {
            logger.warn("Invalid 2FA code for user: " + userId);
        }
        return matches;
    }

    public void clearCode(int userId) {
        userCodes.remove(userId);
        codeExpiry.remove(userId);
        logger.debug("2FA code cleared for user: " + userId);
    }
}
