package com.musicmemory.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 滑動回報請求
 */
@Data
public class SwipeDTO {

    @NotNull(message = "musicId 不可為空")
    private Long musicId;

    @NotBlank(message = "action 不可為空")
    private String action;

    private Integer listenDuration;
}
