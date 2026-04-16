package com.musicmemory.model.dto;

import lombok.Data;

/**
 * 音樂更新請求
 */
@Data
public class MusicUpdateDTO {

    private String title;

    private String artist;

    private String thumbnailUrl;

    private String channelName;
}
