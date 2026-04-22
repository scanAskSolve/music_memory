package com.musicmemory.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.musicmemory.common.Result;
import com.musicmemory.common.ResultCode;
import com.musicmemory.constant.MusicMemoryConstants;
import com.musicmemory.service.AnonymousUserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpMethod;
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
 * 身分驗證：Firebase Bearer Token，或匿名工作階段 {@link MusicMemoryConstants#HEADER_ANONYMOUS_SESSION}。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FirebaseTokenFilter extends OncePerRequestFilter {

    private final FirebaseAuth firebaseAuth;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final AnonymousUserService anonymousUserService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader(MusicMemoryConstants.HEADER_AUTHORIZATION);

        if (StringUtils.hasText(authHeader) && authHeader.startsWith(MusicMemoryConstants.TOKEN_PREFIX)) {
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
            return;
        }

        String sessionHeader = request.getHeader(MusicMemoryConstants.HEADER_ANONYMOUS_SESSION);
        if (StringUtils.hasText(sessionHeader) && AnonymousUserService.isValidSessionUuid(sessionHeader)) {
            String uid = anonymousUserService.ensureUser(sessionHeader.trim());
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(uid, null, Collections.emptyList());
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
            return;
        }

        // 沒有 Bearer / X-Session-Id 時不直接 401：讓後續 DeviceIdFilter 嘗試以
        // X-Device-Id 建立匿名 principal，再由 SecurityConfig 的 authorize 規則
        // 與 AuthenticationEntryPoint 決定是否拒絕。
        filterChain.doFilter(request, response);
    }

    private FirebaseToken verifyToken(String idToken) throws FirebaseAuthException {
        String cacheKey = MusicMemoryConstants.REDIS_TOKEN_KEY + idToken.hashCode();
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof String) {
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
        if (path.startsWith("/actuator") || path.equals("/error")) {
            return true;
        }
        // 靜態 Web 入口（classpath:/static）
        if (HttpMethod.GET.matches(request.getMethod())) {
            return "/".equals(path)
                    || "/index.html".equals(path)
                    || path.startsWith("/css/")
                    || path.startsWith("/js/")
                    || path.startsWith("/assets/");
        }
        return false;
    }
}
