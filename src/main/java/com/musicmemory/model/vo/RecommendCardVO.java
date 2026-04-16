package com.musicmemory.model.vo;

import lombok.Data;

/**
 * 推薦卡片回應
 */
@Data
public class RecommendCardVO {

    private Long musicId;

    private String title;

    private String artist;

    private String thumbnailUrl;

    private Integer duration;

    private String youtubeUrl;

    private String aiGenre;

    private String aiMood;
}
