package com.musicmemory.service;

import com.musicmemory.model.dto.PlayRecordDTO;
import com.musicmemory.model.vo.PlayStatsVO;

/**
 * 播放記錄服務介面
 */
public interface PlayHistoryService {

    /**
     * 記錄一次播放
     */
    void record(String firebaseUid, PlayRecordDTO dto);

    /**
     * 取得播放統計
     */
    PlayStatsVO getStats(String firebaseUid);
}
