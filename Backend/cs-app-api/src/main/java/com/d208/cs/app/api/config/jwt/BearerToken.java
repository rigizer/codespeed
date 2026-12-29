package com.d208.cs.app.api.config.jwt;

import jakarta.servlet.http.HttpServletRequest;

/** Authorization 헤더의 토큰 */
public final class BearerToken {
    private static final String PREFIX = "Bearer ";

    private BearerToken() {
    }

    /** 헤더가 없거나 Bearer 형식이 아니면 null. 앱이 재시도하면서 헤더를 중복해 보내면 첫 번째 값을 쓴다. */
    public static String from(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.regionMatches(true, 0, PREFIX, 0, PREFIX.length())) {
            return null;
        }
        String token = authorization.substring(PREFIX.length()).trim();
        return token.isEmpty() ? null : token;
    }
}
