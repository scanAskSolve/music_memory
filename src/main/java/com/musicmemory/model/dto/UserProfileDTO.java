package com.musicmemory.model.dto;

import lombok.Data;

/**
 * 用戶個人資料更新請求
 */
@Data
public class UserProfileDTO {

    private String displayName;

    private String avatarUrl;
}
