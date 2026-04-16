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
}
