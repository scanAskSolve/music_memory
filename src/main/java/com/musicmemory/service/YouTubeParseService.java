package com.musicmemory.service;

import com.musicmemory.model.vo.MusicParseVO;

/**
 * YouTube 解析服務介面
 */
public interface YouTubeParseService {

    /**
     * 解析 YouTube 網址，擷取音樂元資料
     */
    MusicParseVO parse(String url);
}
