package com.musicmemory.util;

import com.musicmemory.common.ResultCode;
import com.musicmemory.common.exception.BizException;
import com.musicmemory.constant.MusicMemoryConstants;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全工具類：取得當前 Principal（Firebase UID 或匿名 {@code anon:...}）
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * 取得當前已認證使用者的 UID（Firebase 或匿名前綴）。
     *
     * <p>F0 暫緩期間，{@code DeviceIdFilter} 會保證 P0 endpoints 一定有 principal
     * （至少是 {@link MusicMemoryConstants#GUEST_UID}），所以這裡僅在「authenticated()
     * 受保護路由 + 所有 filter 都未注入 principal」這種異常路徑才會丟例外。</p>
     */
    public static String getCurrentUid() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return (String) auth.getPrincipal();
    }

    /**
     * 取得當前 UID，若沒有則回傳 {@link MusicMemoryConstants#GUEST_UID}。
     * 用在純讀取 / 對 anonymous 容錯的 service。
     */
    public static String getCurrentUidOrGuest() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            return MusicMemoryConstants.GUEST_UID;
        }
        return (String) auth.getPrincipal();
    }

    public static boolean isAnonymousUid(String uid) {
        return uid != null && uid.startsWith(MusicMemoryConstants.ANONYMOUS_UID_PREFIX);
    }

    /**
     * 會員／Firebase 專用 API：匿名工作階段不可呼叫
     */
    public static void requireFirebaseUser() {
        String uid = getCurrentUid();
        if (isAnonymousUid(uid)) {
            throw new BizException(ResultCode.FORBIDDEN, "此功能需 Firebase 登入（會員功能暫緩）");
        }
    }
}
