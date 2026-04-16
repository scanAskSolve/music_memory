package com.musicmemory.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 下載任務狀態回應
 */
@Data
public class DownloadTaskVO {

    private Long taskId;

    private Long musicId;

    private String status;

    private Integer progress;

    private String backupTarget;

    private LocalDateTime createdAt;
}
