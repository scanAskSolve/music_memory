package com.musicmemory.service;

import com.musicmemory.model.dto.UserProfileDTO;
import com.musicmemory.model.vo.LinkedAccountVO;
import com.musicmemory.model.vo.UserProfileVO;
import com.musicmemory.model.vo.UserVO;

import java.util.List;

/**
 * 用戶業務服務介面
 */
public interface UserService {

    /**
     * 同步 Firebase 用戶至本地 DB（首次登入 UPSERT）
     */
    UserVO syncUser(String firebaseUid);

    /**
     * 取得當前用戶資訊
     */
    UserVO getCurrentUser(String firebaseUid);

    /**
     * 取得個人資料
     */
    UserProfileVO getProfile(String firebaseUid);

    /**
     * 更新個人資料
     */
    UserProfileVO updateProfile(String firebaseUid, UserProfileDTO dto);

    /**
     * 取得已綁定帳號
     */
    List<LinkedAccountVO> getLinkedAccounts(String firebaseUid);

    /**
     * 註銷帳號（邏輯刪除）
     */
    void deleteAccount(String firebaseUid);
}
