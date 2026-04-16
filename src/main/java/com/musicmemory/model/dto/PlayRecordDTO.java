package com.musicmemory.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 播放記錄請求
 */
@Data
public class PlayRecordDTO {

    @NotNull(message = "musicId 不可為空")
    private Long musicId;

    private Integer listenDuration;
}
