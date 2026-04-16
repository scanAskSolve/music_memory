package com.musicmemory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.musicmemory.common.ResultCode;
import com.musicmemory.common.exception.BizException;
import com.musicmemory.constant.MusicMemoryConstants;
import com.musicmemory.enums.SwipeActionEnum;
import com.musicmemory.mapper.FavoriteMapper;
import com.musicmemory.mapper.MusicMapper;
import com.musicmemory.mapper.SwipeRecordMapper;
import com.musicmemory.mapper.UserMapper;
import com.musicmemory.model.dto.SwipeDTO;
import com.musicmemory.model.entity.Favorite;
import com.musicmemory.model.entity.Music;
import com.musicmemory.model.entity.SwipeRecord;
import com.musicmemory.model.entity.User;
import com.musicmemory.model.vo.MusicVO;
import com.musicmemory.model.vo.RecommendCardVO;
import com.musicmemory.service.RecommendService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * AI 推薦服務實作。
 * 目前為基礎隨機推薦，後續可接入 ML 模型進行個性化推薦。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendServiceImpl implements RecommendService {

    private final MusicMapper musicMapper;
    private final SwipeRecordMapper swipeRecordMapper;
    private final FavoriteMapper favoriteMapper;
    private final UserMapper userMapper;

    @Override
    public List<RecommendCardVO> getCards(String firebaseUid) {
        Long userId = getUserId(firebaseUid);

        Set<Long> swipedIds = swipeRecordMapper.selectSwipedMusicIds(userId)
                .stream()
                .collect(Collectors.toSet());

        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<Music>()
                .ne(Music::getUserId, userId);

        if (!swipedIds.isEmpty()) {
            wrapper.notIn(Music::getId, swipedIds);
        }

        wrapper.last("ORDER BY RAND() LIMIT " + MusicMemoryConstants.RECOMMEND_PRELOAD_SIZE);

        List<Music> candidates = musicMapper.selectList(wrapper);
        return candidates.stream().map(this::toCardVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void swipe(String firebaseUid, SwipeDTO dto) {
        Long userId = getUserId(firebaseUid);
        SwipeActionEnum action = SwipeActionEnum.fromValue(dto.getAction());

        SwipeRecord record = new SwipeRecord();
        record.setUserId(userId);
        record.setMusicId(dto.getMusicId());
        record.setAction(action.getValue());
        record.setListenDuration(dto.getListenDuration() != null ? dto.getListenDuration() : 0);
        record.setCreatedAt(LocalDateTime.now());
        swipeRecordMapper.insert(record);

        if (action == SwipeActionEnum.LOVE) {
            LambdaQueryWrapper<Favorite> existWrapper = new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getUserId, userId)
                    .eq(Favorite::getMusicId, dto.getMusicId());
            if (favoriteMapper.selectCount(existWrapper) == 0) {
                Favorite fav = new Favorite();
                fav.setUserId(userId);
                fav.setMusicId(dto.getMusicId());
                fav.setCreatedAt(LocalDateTime.now());
                favoriteMapper.insert(fav);
            }
        }

        log.info("滑動記錄, userId={}, musicId={}, action={}", userId, dto.getMusicId(), action.getValue());
    }

    @Override
    public List<MusicVO> getFavorites(String firebaseUid) {
        Long userId = getUserId(firebaseUid);

        List<Favorite> favorites = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreatedAt)
        );

        if (favorites.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> musicIds = favorites.stream().map(Favorite::getMusicId).collect(Collectors.toList());
        List<Music> musicList = musicMapper.selectBatchIds(musicIds);
        return musicList.stream().map(this::toMusicVO).collect(Collectors.toList());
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

    private RecommendCardVO toCardVO(Music music) {
        RecommendCardVO vo = new RecommendCardVO();
        vo.setMusicId(music.getId());
        vo.setTitle(music.getTitle());
        vo.setArtist(music.getArtist());
        vo.setThumbnailUrl(music.getThumbnailUrl());
        vo.setDuration(music.getDuration());
        vo.setYoutubeUrl(music.getYoutubeUrl());
        vo.setAiGenre(music.getAiGenre());
        vo.setAiMood(music.getAiMood());
        return vo;
    }

    private MusicVO toMusicVO(Music music) {
        MusicVO vo = new MusicVO();
        vo.setId(music.getId());
        vo.setTitle(music.getTitle());
        vo.setArtist(music.getArtist());
        vo.setThumbnailUrl(music.getThumbnailUrl());
        vo.setDuration(music.getDuration());
        vo.setYoutubeUrl(music.getYoutubeUrl());
        vo.setChannelName(music.getChannelName());
        vo.setPublishedAt(music.getPublishedAt());
        vo.setPlayCount(music.getPlayCount());
        vo.setCreatedAt(music.getCreatedAt());
        return vo;
    }
}
