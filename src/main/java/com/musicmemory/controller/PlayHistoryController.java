package com.musicmemory.controller;

import com.musicmemory.common.Result;
import com.musicmemory.model.dto.PlayRecordDTO;
import com.musicmemory.model.vo.PlayStatsVO;
import com.musicmemory.service.PlayHistoryService;
import com.musicmemory.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 播放記錄模組 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/play-history")
@RequiredArgsConstructor
public class PlayHistoryController {

    private final PlayHistoryService playHistoryService;

    /**
     * 記錄一次播放
     */
    @PostMapping("/record")
    public Result<Void> record(@RequestBody @Valid PlayRecordDTO dto) {
        playHistoryService.record(SecurityUtils.getCurrentUid(), dto);
        return Result.success();
    }

    /**
     * 取得播放統計
     */
    @GetMapping("/stats")
    public Result<PlayStatsVO> stats() {
        return Result.success(playHistoryService.getStats(SecurityUtils.getCurrentUid()));
    }
}
