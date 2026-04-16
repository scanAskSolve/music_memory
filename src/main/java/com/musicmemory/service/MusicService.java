package com.musicmemory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.musicmemory.model.dto.CoverDTO;
import com.musicmemory.model.dto.CoverSyncDTO;
import com.musicmemory.model.dto.MusicQueryDTO;
import com.musicmemory.model.dto.MusicSaveDTO;
import com.musicmemory.model.dto.MusicUpdateDTO;
import com.musicmemory.model.vo.MusicVO;

/**
 * 音樂業務服務介面
 */
public interface MusicService {

    /**
     * 儲存解析結果至用戶清單
     */
    MusicVO save(String firebaseUid, MusicSaveDTO dto);

    /**
     * 取得用戶音樂清單（分頁、排序、篩選）
     */
    IPage<MusicVO> listByUser(String firebaseUid, MusicQueryDTO query);

    /**
     * 取得單曲詳情
     */
    MusicVO getById(String firebaseUid, Long id);

    /**
     * 更新音樂資訊
     */
    MusicVO update(String firebaseUid, Long id, MusicUpdateDTO dto);

    /**
     * 刪除音樂（邏輯刪除）
     */
    void delete(String firebaseUid, Long id);

    /**
     * 標記/取消 Cover 曲
     */
    void updateCover(String firebaseUid, Long id, CoverDTO dto);

    /**
     * 開關 Cover 曲原曲同步
     */
    void updateCoverSync(String firebaseUid, Long id, CoverSyncDTO dto);
}
