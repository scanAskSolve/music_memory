package com.musicmemory.model.dto;

import lombok.Data;

/**
 * Cover 曲標記請求
 */
@Data
public class CoverDTO {

    private Boolean isCover;

    private Long originalMusicId;
}
