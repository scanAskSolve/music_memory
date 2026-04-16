package com.musicmemory.model.vo;

import lombok.Data;

/**
 * 已綁定 OAuth 帳號回應
 */
@Data
public class LinkedAccountVO {

    private String provider;

    private String email;

    private String displayName;
}
