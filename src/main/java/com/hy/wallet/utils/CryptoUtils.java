package com.hy.wallet.utils;

import java.security.SecureRandom;

/**
 * General crypto and security utility.
 * Provides:
 * - a secure random number instance
 */
public class CryptoUtils {

    private static final SecureRandom INSTANCE = new SecureRandom();

    /**
     * Get the global secure random number generator (strong randomness).
     *
     * @return SecureRandom instance
     */
    public static SecureRandom secureRandom() {
        // the default JDK implementation is a strong random source, satisfying the true randomness requirement
        return INSTANCE;
    }
}
