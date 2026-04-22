package com.musicmemory.common;

import lombok.Getter;

/**
 * 統一業務錯誤碼定義
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "success"),
    BAD_REQUEST(400, "請求參數錯誤"),
    UNAUTHORIZED(401, "Firebase Token 無效或過期"),
    FORBIDDEN(403, "無權限"),
    NOT_FOUND(404, "資源不存在"),
    INTERNAL_ERROR(500, "伺服器內部錯誤"),

    YOUTUBE_PARSE_FAILED(1001, "YouTube 網址解析失敗"),
    UNSUPPORTED_URL(1002, "不支援的網址格式"),
    FIREBASE_SYNC_FAILED(1003, "Firebase 帳號同步失敗"),
    ACCOUNT_DISABLED(1004, "帳號已被停用"),

    DOWNLOAD_FAILED(2001, "下載任務失敗"),
    LYRIC_NOT_FOUND(2002, "歌詞未找到"),

    /** F3 等暫緩功能 */
    NOT_IMPLEMENTED(501, "此功能暫緩開放");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
