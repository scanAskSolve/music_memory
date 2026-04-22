package com.musicmemory.constant;

/**
 * 全域常量定義
 */
public final class MusicMemoryConstants {

    private MusicMemoryConstants() {
    }

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int RECOMMEND_PRELOAD_SIZE = 20;

    public static final String REDIS_KEY_PREFIX = "music-memory";
    public static final String REDIS_USER_KEY = REDIS_KEY_PREFIX + ":user:";
    public static final String REDIS_TOKEN_KEY = REDIS_KEY_PREFIX + ":token:";
    public static final String REDIS_RECOMMEND_KEY = REDIS_KEY_PREFIX + ":recommend:";

    public static final long TOKEN_CACHE_TTL_SECONDS = 3600L;
    public static final long RECOMMEND_CACHE_TTL_SECONDS = 1800L;

    public static final String YOUTUBE_URL_REGEX =
            "^(https?://)?(www\\.)?(youtube\\.com/watch\\?v=|youtu\\.be/)[\\w-]+.*$";

    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * 匿名工作階段 ID（建議為 UUID），用於無 Firebase 登入時辨識使用者。
     */
    public static final String HEADER_ANONYMOUS_SESSION = "X-Session-Id";

    /**
     * 客戶端裝置／瀏覽器識別（建議為 UUID）。F0 暫緩期間，前端統一帶這個 header，
     * 由 {@code DeviceIdFilter} 將其映射為匿名 {@code anon:<uuid>} principal。
     */
    public static final String HEADER_DEVICE_ID = "X-Device-Id";

    public static final String ANONYMOUS_UID_PREFIX = "anon:";

    /**
     * 完全沒有任何識別 header 時的兜底 principal（保證 SecurityUtils 不為 null）。
     */
    public static final String GUEST_UID = ANONYMOUS_UID_PREFIX + "guest";
}
