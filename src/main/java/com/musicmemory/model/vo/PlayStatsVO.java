package com.musicmemory.model.vo;

import lombok.Data;

/**
 * 播放統計回應
 */
@Data
public class PlayStatsVO {

    private Integer totalPlays;

    private Long totalListenDuration;

    private Integer uniqueSongs;
}
