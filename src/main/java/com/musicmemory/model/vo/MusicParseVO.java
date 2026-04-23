package com.musicmemory.model.vo;

import lombok.Data;

import java.time.LocalDate;

/**
 * YouTube 解析結果回應
 */
@Data
public class MusicParseVO {

    private String title;

    private String artist;

    /** 縮圖 URL（對應前端 coverUrl） */
    private String coverUrl;

    /** 時長（秒），對應前端 durationSeconds */
    private Integer durationSeconds;

    private LocalDate publishedAt;

    private String channelName;

    /** 原始 YouTube 網址（對應前端 youtubeUrl） */
    private String youtubeUrl;

    private Boolean isCover;
}
