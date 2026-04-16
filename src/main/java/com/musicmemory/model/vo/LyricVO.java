package com.musicmemory.model.vo;

import lombok.Data;

/**
 * 歌詞回應
 */
@Data
public class LyricVO {

    private Long musicId;

    private String lrcContent;

    private String source;
}
