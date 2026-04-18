package com.dailytracker.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import java.util.Date;

public class JwtUtils {
    private static final String SECRET = "daily-tracker-secret-key-2024";
    private static final long EXPIRE_TIME = 24 * 60 * 60 * 1000; // 24 hours

    public static String createToken(Long userId, String role) {
        return JWT.create()
                .withAudience(userId.toString())
                .withClaim("role", role)
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRE_TIME))
                .sign(Algorithm.HMAC256(SECRET));
    }

    public static Long getUserId(String token) {
        try {
            String userId = JWT.decode(token).getAudience().get(0);
            return Long.parseLong(userId);
        } catch (Exception e) {
            return null;
        }
    }

    public static String getRole(String token) {
        try {
            return JWT.decode(token).getClaim("role").asString();
        } catch (Exception e) {
            return null;
        }
    }
}
