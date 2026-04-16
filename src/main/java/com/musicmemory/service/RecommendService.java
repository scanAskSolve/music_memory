package com.musicmemory.service;

import com.musicmemory.model.dto.SwipeDTO;
import com.musicmemory.model.vo.MusicVO;
import com.musicmemory.model.vo.RecommendCardVO;

import java.util.List;

/**
 * AI 推薦服務介面
 */
public interface RecommendService {

    /**
     * 取得推薦卡片列表
     */
    List<RecommendCardVO> getCards(String firebaseUid);

    /**
     * 回報滑動結果
     */
    void swipe(String firebaseUid, SwipeDTO dto);

    /**
     * 取得愛心收藏清單
     */
    List<MusicVO> getFavorites(String firebaseUid);
}
