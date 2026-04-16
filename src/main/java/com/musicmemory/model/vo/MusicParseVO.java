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

    private String thumbnail;

    private Integer duration;

    private LocalDate publishedAt;

    private String channelName;

    private String originalUrl;

    private Boolean isCover;
}
