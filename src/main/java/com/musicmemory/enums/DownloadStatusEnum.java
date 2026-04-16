package com.musicmemory.enums;

import lombok.Getter;

/**
 * 下載任務狀態枚舉
 */
@Getter
public enum DownloadStatusEnum {

    PENDING("pending", "等待中"),
    DOWNLOADING("downloading", "下載中"),
    COMPLETED("completed", "已完成"),
    FAILED("failed", "失敗");

    private final String value;
    private final String description;

    DownloadStatusEnum(String value, String description) {
        this.value = value;
        this.description = description;
    }
}
