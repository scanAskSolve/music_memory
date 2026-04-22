package com.musicmemory.controller;

import com.musicmemory.common.Result;
import com.musicmemory.model.dto.UserProfileDTO;
import com.musicmemory.model.vo.LinkedAccountVO;
import com.musicmemory.model.vo.UserProfileVO;
import com.musicmemory.service.UserService;
import com.musicmemory.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用戶模組 Controller
 */
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 取得個人資料
     */
    @GetMapping("/profile")
    public Result<UserProfileVO> getProfile() {
        SecurityUtils.requireFirebaseUser();
        return Result.success(userService.getProfile(SecurityUtils.getCurrentUid()));
    }

    /**
     * 更新個人資料
     */
    @PutMapping("/profile")
    public Result<UserProfileVO> updateProfile(@RequestBody UserProfileDTO dto) {
        SecurityUtils.requireFirebaseUser();
        return Result.success(userService.updateProfile(SecurityUtils.getCurrentUid(), dto));
    }

    /**
     * 查看已綁定 OAuth 帳號
     */
    @GetMapping("/linked-accounts")
    public Result<List<LinkedAccountVO>> linkedAccounts() {
        SecurityUtils.requireFirebaseUser();
        return Result.success(userService.getLinkedAccounts(SecurityUtils.getCurrentUid()));
    }
}
