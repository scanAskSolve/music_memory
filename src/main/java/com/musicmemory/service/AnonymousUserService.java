package com.musicmemory.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.musicmemory.constant.MusicMemoryConstants;
import com.musicmemory.mapper.UserMapper;
import com.musicmemory.model.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 匿名工作階段使用者：以 {@code anon:<sessionId>} 寫入 {@code t_user.firebase_uid}，無需 Firebase。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnonymousUserService {

    private static final String AUTH_PROVIDER_ANONYMOUS = "anonymous";

    private final UserMapper userMapper;

    /**
     * @param sessionId 建議為標準 UUID 字串（不含前綴）
     * @return principal，格式 {@link MusicMemoryConstants#ANONYMOUS_UID_PREFIX} + sessionId
     */
    @Transactional(rollbackFor = Exception.class)
    public String ensureUser(String sessionId) {
        String uid = MusicMemoryConstants.ANONYMOUS_UID_PREFIX + sessionId;
        User existing = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getFirebaseUid, uid)
        );
        if (existing != null) {
            return uid;
        }
        User user = new User();
        user.setFirebaseUid(uid);
        user.setDisplayName(null);
        user.setEmail(null);
        user.setAvatarUrl(null);
        user.setAuthProvider(AUTH_PROVIDER_ANONYMOUS);
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.insert(user);
        log.info("匿名工作階段使用者已建立, uid={}", uid);
        return uid;
    }

    public static boolean isValidSessionUuid(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return false;
        }
        try {
            UUID.fromString(sessionId.trim());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
