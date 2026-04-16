package com.musicmemory.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.musicmemory.common.Result;
import com.musicmemory.common.ResultCode;
import com.musicmemory.constant.MusicMemoryConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

/**
 * Firebase ID Token 驗證過濾器。
 * 從 Authorization header 取得 Bearer token，透過 Firebase Admin SDK 驗證，
 * 驗證結果快取至 Redis 以減少對 Firebase 的請求。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FirebaseTokenFilter extends OncePerRequestFilter {

    private final FirebaseAuth firebaseAuth;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader(MusicMemoryConstants.HEADER_AUTHORIZATION);

        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith(MusicMemoryConstants.TOKEN_PREFIX)) {
            writeUnauthorized(response);
            return;
        }

        String idToken = authHeader.substring(MusicMemoryConstants.TOKEN_PREFIX.length());

        try {
            FirebaseToken decodedToken = verifyToken(idToken);
            String uid = decodedToken.getUid();

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(uid, decodedToken, Collections.emptyList());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            filterChain.doFilter(request, response);
        } catch (FirebaseAuthException e) {
            log.warn("Firebase Token 驗證失敗: {}", e.getMessage());
            writeUnauthorized(response);
        }
    }

    /**
     * 驗證 Token，優先從 Redis 快取取得已驗證結果
     */
    private FirebaseToken verifyToken(String idToken) throws FirebaseAuthException {
        String cacheKey = MusicMemoryConstants.REDIS_TOKEN_KEY + idToken.hashCode();
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof String uid) {
            return firebaseAuth.verifyIdToken(idToken);
        }

        FirebaseToken decodedToken = firebaseAuth.verifyIdToken(idToken);
        redisTemplate.opsForValue().set(
                cacheKey,
                decodedToken.getUid(),
                MusicMemoryConstants.TOKEN_CACHE_TTL_SECONDS,
                TimeUnit.SECONDS
        );
        return decodedToken;
    }

    private void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        Result<Void> result = Result.fail(ResultCode.UNAUTHORIZED);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator") || path.equals("/error");
    }
}
