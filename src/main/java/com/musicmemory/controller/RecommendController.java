package com.musicmemory.controller;

import com.musicmemory.common.Result;
import com.musicmemory.model.dto.SwipeDTO;
import com.musicmemory.model.vo.MusicVO;
import com.musicmemory.model.vo.RecommendCardVO;
import com.musicmemory.service.RecommendService;
import com.musicmemory.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * AI 推薦模組 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/recommend")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService recommendService;

    /**
     * 取得推薦卡片列表
     */
    @GetMapping("/cards")
    public Result<List<RecommendCardVO>> getCards() {
        return Result.success(recommendService.getCards(SecurityUtils.getCurrentUid()));
    }

    /**
     * 回報滑動結果
     */
    @PostMapping("/swipe")
    public Result<Void> swipe(@RequestBody @Valid SwipeDTO dto) {
        log.info("滑動回報, musicId={}, action={}", dto.getMusicId(), dto.getAction());
        recommendService.swipe(SecurityUtils.getCurrentUid(), dto);
        return Result.success();
    }

    /**
     * 取得愛心收藏清單
     */
    @GetMapping("/favorites")
    public Result<List<MusicVO>> getFavorites() {
        return Result.success(recommendService.getFavorites(SecurityUtils.getCurrentUid()));
    }
}
