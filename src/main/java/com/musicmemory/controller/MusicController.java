package com.musicmemory.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.musicmemory.common.Result;
import com.musicmemory.common.ResultCode;
import com.musicmemory.common.exception.BizException;
import com.musicmemory.model.dto.CoverDTO;
import com.musicmemory.model.dto.CoverSyncDTO;
import com.musicmemory.model.dto.MusicParseDTO;
import com.musicmemory.model.dto.MusicQueryDTO;
import com.musicmemory.model.dto.MusicSaveDTO;
import com.musicmemory.model.dto.MusicUpdateDTO;
import com.musicmemory.model.vo.MusicParseVO;
import com.musicmemory.model.vo.MusicVO;
import com.musicmemory.service.MusicService;
import com.musicmemory.service.YouTubeParseService;
import com.musicmemory.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 音樂解析模組 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/music")
@RequiredArgsConstructor
public class MusicController {

    private final MusicService musicService;
    private final YouTubeParseService youTubeParseService;

    /**
     * 解析 YouTube 網址
     */
    @PostMapping("/parse")
    public Result<MusicParseVO> parse(@RequestBody @Valid MusicParseDTO dto) {
        log.info("YouTube 解析請求, url={}", dto.getUrl());
        return Result.success(youTubeParseService.parse(dto.getUrl()));
    }

    /**
     * 儲存解析結果至用戶清單
     */
    @PostMapping("/save")
    public Result<MusicVO> save(@RequestBody @Valid MusicSaveDTO dto) {
        return Result.success(musicService.save(SecurityUtils.getCurrentUid(), dto));
    }

    /**
     * 取得用戶音樂清單（分頁、排序、篩選）— F3 暫緩
     */
    @GetMapping("/list")
    public Result<IPage<MusicVO>> list(@Valid MusicQueryDTO query) {
        throw new BizException(ResultCode.NOT_IMPLEMENTED);
    }

    /**
     * 取得單曲詳情 — F3 暫緩
     */
    @GetMapping("/{id}")
    public Result<MusicVO> getById(@PathVariable Long id) {
        throw new BizException(ResultCode.NOT_IMPLEMENTED);
    }

    /**
     * 更新音樂資訊 — F3 暫緩
     */
    @PutMapping("/{id}")
    public Result<MusicVO> update(@PathVariable Long id, @RequestBody MusicUpdateDTO dto) {
        throw new BizException(ResultCode.NOT_IMPLEMENTED);
    }

    /**
     * 刪除音樂 — F3 暫緩
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        throw new BizException(ResultCode.NOT_IMPLEMENTED);
    }

    /**
     * 標記/取消 Cover 曲 — F3 暫緩
     */
    @PutMapping("/{id}/cover")
    public Result<Void> updateCover(@PathVariable Long id, @RequestBody CoverDTO dto) {
        throw new BizException(ResultCode.NOT_IMPLEMENTED);
    }

    /**
     * 開關 Cover 曲原曲同步 — F3 暫緩
     */
    @PutMapping("/{id}/cover/sync")
    public Result<Void> updateCoverSync(@PathVariable Long id, @RequestBody CoverSyncDTO dto) {
        throw new BizException(ResultCode.NOT_IMPLEMENTED);
    }
}
