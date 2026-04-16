package com.musicmemory.service;

import com.musicmemory.model.dto.DownloadRequestDTO;
import com.musicmemory.model.vo.DownloadTaskVO;

/**
 * 下載服務介面
 */
public interface DownloadService {

    /**
     * 提交下載請求
     */
    DownloadTaskVO requestDownload(String firebaseUid, DownloadRequestDTO dto);

    /**
     * 查詢下載進度
     */
    DownloadTaskVO getStatus(String firebaseUid, Long taskId);

    /**
     * 備份至雲端
     */
    DownloadTaskVO backup(String firebaseUid, DownloadRequestDTO dto);
}
