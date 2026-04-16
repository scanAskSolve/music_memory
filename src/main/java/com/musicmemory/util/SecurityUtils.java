package com.musicmemory.util;

import com.musicmemory.common.ResultCode;
import com.musicmemory.common.exception.BizException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全工具類，取得當前登入用戶的 Firebase UID
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * 取得當前已認證的 Firebase UID
     */
    public static String getCurrentUid() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return (String) auth.getPrincipal();
    }
}
