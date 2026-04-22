package com.musicmemory.controller;

import com.musicmemory.common.Result;
import com.musicmemory.model.vo.UserVO;
import com.musicmemory.service.UserService;
import com.musicmemory.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 認證模組 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 首次登入同步用戶資訊至本地 DB
     */
    @PostMapping("/sync")
    public Result<UserVO> sync() {
        SecurityUtils.requireFirebaseUser();
        String uid = SecurityUtils.getCurrentUid();
        log.info("用戶同步請求, uid={}", uid);
        return Result.success(userService.syncUser(uid));
    }

    /**
     * 取得當前登入用戶資訊
     */
    @GetMapping("/me")
    public Result<UserVO> me() {
        SecurityUtils.requireFirebaseUser();
        String uid = SecurityUtils.getCurrentUid();
        return Result.success(userService.getCurrentUser(uid));
    }

    /**
     * 註銷帳號
     */
    @DeleteMapping("/account")
    public Result<Void> deleteAccount() {
        SecurityUtils.requireFirebaseUser();
        String uid = SecurityUtils.getCurrentUid();
        log.info("帳號註銷請求, uid={}", uid);
        userService.deleteAccount(uid);
        return Result.success();
    }
}
