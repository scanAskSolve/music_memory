package com.musicmemory.enums;

import lombok.Getter;

/**
 * 滑動操作類型枚舉
 */
@Getter
public enum SwipeActionEnum {

    LIKE("like", "喜歡"),
    DISLIKE("dislike", "不喜歡"),
    LOVE("love", "愛心收藏");

    private final String value;
    private final String description;

    SwipeActionEnum(String value, String description) {
        this.value = value;
        this.description = description;
    }

    public static SwipeActionEnum fromValue(String value) {
        for (SwipeActionEnum action : values()) {
            if (action.getValue().equals(value)) {
                return action;
            }
        }
        throw new IllegalArgumentException("不支援的滑動操作: " + value);
    }
}
