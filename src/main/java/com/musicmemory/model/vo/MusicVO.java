package com.musicmemory.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 音樂詳情回應
 */
@Data
public class MusicVO {

    private Long id;

    private String title;

    private String artist;

    @JsonProperty("coverUrl")
    private String thumbnailUrl;

    @JsonProperty("durationSeconds")
    private Integer duration;

    private String youtubeUrl;

    private String channelName;

    private LocalDate publishedAt;

    private Boolean isCover;

    private Long originalMusicId;

    private Boolean syncOriginal;

    private Integer playCount;

    private String aiGenre;

    private String aiMood;

    private String aiScene;

    private LocalDateTime createdAt;
}
