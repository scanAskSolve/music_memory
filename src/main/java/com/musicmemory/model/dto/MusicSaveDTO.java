package com.musicmemory.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

/**
 * 音樂儲存請求
 */
@Data
public class MusicSaveDTO {

    @NotBlank(message = "歌曲名稱不可為空")
    private String title;

    private String artist;

    @JsonProperty("coverUrl")
    private String thumbnailUrl;

    @JsonProperty("durationSeconds")
    private Integer duration;

    @NotBlank(message = "YouTube 網址不可為空")
    private String youtubeUrl;

    private String channelName;

    private LocalDate publishedAt;

    private Boolean isCover;

    private Long originalMusicId;

    private Boolean syncOriginal;
}
