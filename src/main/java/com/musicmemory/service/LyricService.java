package com.musicmemory.service;

import com.musicmemory.model.vo.LyricVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 歌詞服務介面
 */
public interface LyricService {

    /**
     * 取得歌詞
     */
    LyricVO getByMusicId(Long musicId);

    /**
     * 上傳 LRC 歌詞檔案
     */
    LyricVO upload(Long musicId, MultipartFile file);

    /**
     * 自動搜尋歌詞來源
     */
    LyricVO search(Long musicId);
}
