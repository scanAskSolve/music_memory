package com.musicmemory.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.google.firebase.auth.UserRecord;
import com.musicmemory.common.ResultCode;
import com.musicmemory.common.exception.BizException;
import com.musicmemory.model.vo.LinkedAccountVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Firebase 認證服務，封裝 Firebase Admin SDK 操作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FirebaseAuthService {

    private final FirebaseAuth firebaseAuth;

    /**
     * 取得 Firebase 用戶資訊
     */
    public UserRecord getUserByUid(String uid) {
        try {
            return firebaseAuth.getUser(uid);
        } catch (FirebaseAuthException e) {
            log.error("取得 Firebase 用戶失敗, uid={}", uid, e);
            throw new BizException(ResultCode.FIREBASE_SYNC_FAILED, e);
        }
    }

    /**
     * 取得已綁定的 OAuth 帳號列表
     */
    public List<LinkedAccountVO> getLinkedAccounts(String uid) {
        UserRecord userRecord = getUserByUid(uid);
        List<LinkedAccountVO> accounts = new ArrayList<>();
        for (UserRecord.UserInfo provider : userRecord.getProviderData()) {
            LinkedAccountVO vo = new LinkedAccountVO();
            vo.setProvider(provider.getProviderId());
            vo.setEmail(provider.getEmail());
            vo.setDisplayName(provider.getDisplayName());
            accounts.add(vo);
        }
        return accounts;
    }

    /**
     * 停用 Firebase 用戶
     */
    public void disableUser(String uid) {
        try {
            UserRecord.UpdateRequest request = new UserRecord.UpdateRequest(uid).setDisabled(true);
            firebaseAuth.updateUser(request);
            log.info("Firebase 用戶已停用, uid={}", uid);
        } catch (FirebaseAuthException e) {
            log.error("停用 Firebase 用戶失敗, uid={}", uid, e);
            throw new BizException(ResultCode.FIREBASE_SYNC_FAILED, e);
        }
    }
}
