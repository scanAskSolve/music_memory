package com.musicmemory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.firebase.auth.UserRecord;
import com.musicmemory.common.ResultCode;
import com.musicmemory.common.exception.BizException;
import com.musicmemory.mapper.UserMapper;
import com.musicmemory.model.dto.UserProfileDTO;
import com.musicmemory.model.entity.User;
import com.musicmemory.model.vo.LinkedAccountVO;
import com.musicmemory.model.vo.UserProfileVO;
import com.musicmemory.model.vo.UserVO;
import com.musicmemory.service.FirebaseAuthService;
import com.musicmemory.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用戶業務服務實作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final FirebaseAuthService firebaseAuthService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO syncUser(String firebaseUid) {
        UserRecord record = firebaseAuthService.getUserByUid(firebaseUid);

        User user = getUserByFirebaseUid(firebaseUid);
        boolean isNewUser = (user == null);

        if (isNewUser) {
            user = new User();
            user.setFirebaseUid(firebaseUid);
            user.setDisplayName(record.getDisplayName());
            user.setEmail(record.getEmail());
            user.setAvatarUrl(record.getPhotoUrl());
            user.setAuthProvider(extractProvider(record));
            user.setLastLoginAt(LocalDateTime.now());
            userMapper.insert(user);
            log.info("新用戶同步成功, uid={}, userId={}", firebaseUid, user.getId());
        } else {
            user.setDisplayName(record.getDisplayName());
            user.setEmail(record.getEmail());
            user.setAvatarUrl(record.getPhotoUrl());
            user.setLastLoginAt(LocalDateTime.now());
            userMapper.updateById(user);
            log.info("用戶資訊更新, uid={}, userId={}", firebaseUid, user.getId());
        }

        return toUserVO(user, isNewUser);
    }

    @Override
    public UserVO getCurrentUser(String firebaseUid) {
        User user = requireUserByFirebaseUid(firebaseUid);
        return toUserVO(user, false);
    }

    @Override
    public UserProfileVO getProfile(String firebaseUid) {
        User user = requireUserByFirebaseUid(firebaseUid);
        return toProfileVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserProfileVO updateProfile(String firebaseUid, UserProfileDTO dto) {
        User user = requireUserByFirebaseUid(firebaseUid);

        if (dto.getDisplayName() != null) {
            user.setDisplayName(dto.getDisplayName());
        }
        if (dto.getAvatarUrl() != null) {
            user.setAvatarUrl(dto.getAvatarUrl());
        }
        userMapper.updateById(user);
        return toProfileVO(user);
    }

    @Override
    public List<LinkedAccountVO> getLinkedAccounts(String firebaseUid) {
        return firebaseAuthService.getLinkedAccounts(firebaseUid);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAccount(String firebaseUid) {
        User user = requireUserByFirebaseUid(firebaseUid);
        userMapper.deleteById(user.getId());
        firebaseAuthService.disableUser(firebaseUid);
        log.info("帳號已註銷, uid={}, userId={}", firebaseUid, user.getId());
    }

    private User getUserByFirebaseUid(String firebaseUid) {
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getFirebaseUid, firebaseUid)
        );
    }

    private User requireUserByFirebaseUid(String firebaseUid) {
        User user = getUserByFirebaseUid(firebaseUid);
        if (user == null) {
            throw new BizException(ResultCode.NOT_FOUND, "用戶不存在，請先同步帳號");
        }
        return user;
    }

    private Long getUserId(String firebaseUid) {
        return requireUserByFirebaseUid(firebaseUid).getId();
    }

    private String extractProvider(UserRecord record) {
        if (record.getProviderData() != null && record.getProviderData().length > 0) {
            return record.getProviderData()[0].getProviderId();
        }
        return "unknown";
    }

    private UserVO toUserVO(User user, boolean isNewUser) {
        UserVO vo = new UserVO();
        vo.setUserId(user.getId());
        vo.setFirebaseUid(user.getFirebaseUid());
        vo.setDisplayName(user.getDisplayName());
        vo.setEmail(user.getEmail());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setProvider(user.getAuthProvider());
        vo.setIsNewUser(isNewUser);
        return vo;
    }

    private UserProfileVO toProfileVO(User user) {
        UserProfileVO vo = new UserProfileVO();
        vo.setUserId(user.getId());
        vo.setDisplayName(user.getDisplayName());
        vo.setEmail(user.getEmail());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setAuthProvider(user.getAuthProvider());
        vo.setLastLoginAt(user.getLastLoginAt());
        vo.setCreatedAt(user.getCreatedAt());
        return vo;
    }
}
