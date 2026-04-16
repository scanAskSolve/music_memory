package com.musicmemory.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用戶個人資料回應
 */
@Data
public class UserProfileVO {

    private Long userId;

    private String displayName;

    private String email;

    private String avatarUrl;

    private String authProvider;

    private LocalDateTime lastLoginAt;

    private LocalDateTime createdAt;
}
