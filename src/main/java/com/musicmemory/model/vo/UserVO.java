package com.musicmemory.model.vo;

import lombok.Data;

/**
 * 用戶資訊回應
 */
@Data
public class UserVO {

    private Long userId;

    private String firebaseUid;

    private String displayName;

    private String email;

    private String avatarUrl;

    private String provider;

    private Boolean isNewUser;
}
