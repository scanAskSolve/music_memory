package com.musicmemory.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用戶實體（對應 t_user 表）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_user")
public class User extends BaseEntity {

    private String firebaseUid;

    private String displayName;

    private String email;

    private String avatarUrl;

    private String authProvider;

    private LocalDateTime lastLoginAt;
}
