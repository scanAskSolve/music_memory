package com.musicmemory.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 音樂更新請求
 */
@Data
public class MusicUpdateDTO {

    private String title;

    private String artist;

    @JsonProperty("coverUrl")
    private String thumbnailUrl;

    private String channelName;
}
