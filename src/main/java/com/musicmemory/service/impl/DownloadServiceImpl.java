package com.musicmemory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.musicmemory.common.ResultCode;
import com.musicmemory.common.exception.BizException;
import com.musicmemory.enums.DownloadStatusEnum;
import com.musicmemory.mapper.DownloadTaskMapper;
import com.musicmemory.mapper.UserMapper;
import com.musicmemory.model.dto.DownloadRequestDTO;
import com.musicmemory.model.entity.DownloadTask;
import com.musicmemory.model.entity.User;
import com.musicmemory.model.vo.DownloadTaskVO;
import com.musicmemory.service.DownloadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 下載服務實作。
 * 實際下載邏輯透過非同步任務執行，可接入消息佇列進行任務分發。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DownloadServiceImpl implements DownloadService {

    private final DownloadTaskMapper downloadTaskMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DownloadTaskVO requestDownload(String firebaseUid, DownloadRequestDTO dto) {
        Long userId = getUserId(firebaseUid);

        DownloadTask task = new DownloadTask();
        task.setUserId(userId);
        task.setMusicId(dto.getMusicId());
        task.setStatus(DownloadStatusEnum.PENDING.getValue());
        task.setBackupTarget(dto.getBackupTarget() != null ? dto.getBackupTarget() : "local");
        task.setProgress(0);
        downloadTaskMapper.insert(task);

        log.info("下載任務已建立, taskId={}, musicId={}", task.getId(), dto.getMusicId());
        processDownloadAsync(task.getId());

        return toTaskVO(task);
    }

    @Override
    public DownloadTaskVO getStatus(String firebaseUid, Long taskId) {
        Long userId = getUserId(firebaseUid);
        DownloadTask task = downloadTaskMapper.selectById(taskId);
        if (task == null || !task.getUserId().equals(userId)) {
            throw new BizException(ResultCode.NOT_FOUND, "下載任務不存在");
        }
        return toTaskVO(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DownloadTaskVO backup(String firebaseUid, DownloadRequestDTO dto) {
        Long userId = getUserId(firebaseUid);

        DownloadTask task = new DownloadTask();
        task.setUserId(userId);
        task.setMusicId(dto.getMusicId());
        task.setStatus(DownloadStatusEnum.PENDING.getValue());
        task.setBackupTarget(dto.getBackupTarget() != null ? dto.getBackupTarget() : "cloud");
        task.setProgress(0);
        downloadTaskMapper.insert(task);

        log.info("備份任務已建立, taskId={}, musicId={}", task.getId(), dto.getMusicId());
        return toTaskVO(task);
    }

    @Async("downloadExecutor")
    public void processDownloadAsync(Long taskId) {
        // TODO: 實作實際的下載邏輯（yt-dlp 或其他工具）
        log.info("下載任務處理中, taskId={}", taskId);
    }

    private Long getUserId(String firebaseUid) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getFirebaseUid, firebaseUid)
                        .select(User::getId)
        );
        if (user == null) {
            throw new BizException(ResultCode.NOT_FOUND, "用戶不存在");
        }
        return user.getId();
    }

    private DownloadTaskVO toTaskVO(DownloadTask task) {
        DownloadTaskVO vo = new DownloadTaskVO();
        vo.setTaskId(task.getId());
        vo.setMusicId(task.getMusicId());
        vo.setStatus(task.getStatus());
        vo.setProgress(task.getProgress());
        vo.setBackupTarget(task.getBackupTarget());
        vo.setCreatedAt(task.getCreatedAt());
        return vo;
    }
}
