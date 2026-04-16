package com.musicmemory.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 下載請求
 */
@Data
public class DownloadRequestDTO {

    @NotNull(message = "musicId 不可為空")
    private Long musicId;

    private String backupTarget;
}
