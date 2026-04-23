package com.musicmemory.filter;

import com.musicmemory.constant.MusicMemoryConstants;
import com.musicmemory.service.AnonymousUserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * 在 {@link FirebaseTokenFilter} 之後執行；F0 會員登入暫緩期間，把 {@code X-Device-Id}
 * 映射成匿名 principal，確保 P0 endpoints（permitAll）也能取得穩定的 uid 進行
 * 行為記錄與推薦個人化。
 *
 * <p>處理順序：</p>
 * <ol>
 *     <li>若 SecurityContext 已有 authentication（Bearer / X-Session-Id 已通過）→ 跳過。</li>
 *     <li>若帶有合法 UUID 的 {@link MusicMemoryConstants#HEADER_DEVICE_ID} →
 *         呼叫 {@link AnonymousUserService#ensureUser(String)} 建立 / 取得 {@code anon:<uuid>} 並設入 context。</li>
 *     <li>都沒有 → 設一個固定的 {@link MusicMemoryConstants#GUEST_UID} 兜底，
 *         避免 controller 呼叫 {@code SecurityUtils.getCurrentUid()} 拿到 null。</li>
 * </ol>
 *
 * <p>對於 SecurityConfig 設為 {@code authenticated()} 的 endpoint，這個 filter 設的
 * principal 仍然算「已認證」，但 service 端可呼叫 {@code SecurityUtils.requireFirebaseUser()}
 * 來阻擋匿名使用者。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceIdFilter extends OncePerRequestFilter {

    private final AnonymousUserService anonymousUserService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (log.isDebugEnabled()) {
            log.debug("收到請求: {} {}", request.getMethod(), request.getRequestURI());
        }

        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            String uid = resolveAnonymousUid(request);
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(uid, null, Collections.emptyList());
            SecurityContextHolder.getContext().setAuthentication(authentication);
            if (log.isDebugEnabled()) {
                log.debug("DeviceIdFilter set anonymous principal uid={} path={}", uid, request.getRequestURI());
            }
        }
        filterChain.doFilter(request, response);
    }

    private String resolveAnonymousUid(HttpServletRequest request) {
        String deviceId = request.getHeader(MusicMemoryConstants.HEADER_DEVICE_ID);
        if (StringUtils.hasText(deviceId) && AnonymousUserService.isValidSessionUuid(deviceId)) {
            return anonymousUserService.ensureUser(deviceId.trim());
        }
        // 完全沒帶 X-Device-Id 時：仍走 ensureUser("guest")，確保 t_user 內存在
        // anon:guest 這列，避免 RecommendServiceImpl#getUserId 等 service 拋 NOT_FOUND。
        return anonymousUserService.ensureUser("guest");
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.startsWith("/actuator") || path.equals("/error")) {
            return true;
        }
        return false;
    }
}
