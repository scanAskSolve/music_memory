package com.musicmemory.controller;

import com.musicmemory.common.Result;
import com.musicmemory.model.dto.DownloadRequestDTO;
import com.musicmemory.model.vo.DownloadTaskVO;
import com.musicmemory.service.DownloadService;
import com.musicmemory.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 下載模組 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/download")
@RequiredArgsConstructor
public class DownloadController {

    private final DownloadService downloadService;

    /**
     * 提交下載請求
     */
    @PostMapping("/request")
    public Result<DownloadTaskVO> request(@RequestBody @Valid DownloadRequestDTO dto) {
        log.info("下載請求, musicId={}", dto.getMusicId());
        return Result.success(downloadService.requestDownload(SecurityUtils.getCurrentUid(), dto));
    }

    /**
     * 查詢下載進度
     */
    @GetMapping("/status/{taskId}")
    public Result<DownloadTaskVO> status(@PathVariable Long taskId) {
        return Result.success(downloadService.getStatus(SecurityUtils.getCurrentUid(), taskId));
    }

    /**
     * 備份至雲端
     */
    @PostMapping("/backup")
    public Result<DownloadTaskVO> backup(@RequestBody @Valid DownloadRequestDTO dto) {
        log.info("備份請求, musicId={}", dto.getMusicId());
        return Result.success(downloadService.backup(SecurityUtils.getCurrentUid(), dto));
    }
}
