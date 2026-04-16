package com.musicmemory.controller;

import com.musicmemory.common.Result;
import com.musicmemory.model.vo.LyricVO;
import com.musicmemory.service.LyricService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 歌詞模組 Controller
 */
@RestController
@RequestMapping("/api/v1/lyric")
@RequiredArgsConstructor
public class LyricController {

    private final LyricService lyricService;

    /**
     * 取得 LRC 歌詞
     */
    @GetMapping("/{musicId}")
    public Result<LyricVO> get(@PathVariable Long musicId) {
        return Result.success(lyricService.getByMusicId(musicId));
    }

    /**
     * 上傳 LRC 檔案
     */
    @PostMapping("/{musicId}/upload")
    public Result<LyricVO> upload(@PathVariable Long musicId,
                                  @RequestParam("file") MultipartFile file) {
        return Result.success(lyricService.upload(musicId, file));
    }

    /**
     * 自動搜尋歌詞來源
     */
    @GetMapping("/{musicId}/search")
    public Result<LyricVO> search(@PathVariable Long musicId) {
        return Result.success(lyricService.search(musicId));
    }
}
