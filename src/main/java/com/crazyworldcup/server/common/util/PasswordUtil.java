package com.crazyworldcup.server.common.util;

import org.bouncycastle.crypto.digests.SM3Digest;
import org.bouncycastle.util.encoders.Hex;

import java.nio.charset.StandardCharsets;

public final class PasswordUtil {

    private static final String PASSWORD_SALT = "crazy-world-cup";

    private PasswordUtil() {
    }

    public static String hash(String rawPassword, Long userId) {
        if (rawPassword == null || userId == null) {
            throw new IllegalArgumentException("rawPassword and userId must not be null");
        }

        byte[] input = (rawPassword + ":" + userId + ":" + PASSWORD_SALT).getBytes(StandardCharsets.UTF_8);
        SM3Digest digest = new SM3Digest();
        digest.update(input, 0, input.length);
        byte[] result = new byte[digest.getDigestSize()];
        digest.doFinal(result, 0);
        return Hex.toHexString(result);
    }

    public static boolean matches(String rawPassword, Long userId, String passwordHash) {
        if (rawPassword == null || userId == null || passwordHash == null) {
            return false;
        }
        return hash(rawPassword, userId).equalsIgnoreCase(passwordHash);
    }
}
