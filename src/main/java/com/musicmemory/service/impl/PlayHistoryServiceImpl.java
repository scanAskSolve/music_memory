package com.musicmemory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.musicmemory.common.ResultCode;
import com.musicmemory.common.exception.BizException;
import com.musicmemory.mapper.MusicMapper;
import com.musicmemory.mapper.PlayHistoryMapper;
import com.musicmemory.mapper.UserMapper;
import com.musicmemory.model.dto.PlayRecordDTO;
import com.musicmemory.model.entity.Music;
import com.musicmemory.model.entity.PlayHistory;
import com.musicmemory.model.entity.User;
import com.musicmemory.model.vo.PlayStatsVO;
import com.musicmemory.service.PlayHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 播放記錄服務實作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PlayHistoryServiceImpl implements PlayHistoryService {

    private final PlayHistoryMapper playHistoryMapper;
    private final MusicMapper musicMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void record(String firebaseUid, PlayRecordDTO dto) {
        Long userId = getUserId(firebaseUid);

        PlayHistory history = new PlayHistory();
        history.setUserId(userId);
        history.setMusicId(dto.getMusicId());
        history.setListenDuration(dto.getListenDuration() != null ? dto.getListenDuration() : 0);
        history.setPlayedAt(LocalDateTime.now());
        playHistoryMapper.insert(history);

        musicMapper.update(null,
                new LambdaUpdateWrapper<Music>()
                        .eq(Music::getId, dto.getMusicId())
                        .setSql("play_count = play_count + 1")
        );

        log.info("播放記錄, userId={}, musicId={}", userId, dto.getMusicId());
    }

    @Override
    public PlayStatsVO getStats(String firebaseUid) {
        Long userId = getUserId(firebaseUid);

        PlayStatsVO vo = new PlayStatsVO();
        vo.setTotalPlays(playHistoryMapper.countByUserId(userId));
        vo.setTotalListenDuration(playHistoryMapper.sumListenDurationByUserId(userId));
        vo.setUniqueSongs(playHistoryMapper.countDistinctMusicByUserId(userId));
        return vo;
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
}
