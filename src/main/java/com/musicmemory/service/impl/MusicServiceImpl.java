package com.musicmemory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.musicmemory.common.ResultCode;
import com.musicmemory.common.exception.BizException;
import com.musicmemory.mapper.MusicMapper;
import com.musicmemory.mapper.UserMapper;
import com.musicmemory.model.dto.CoverDTO;
import com.musicmemory.model.dto.CoverSyncDTO;
import com.musicmemory.model.dto.MusicQueryDTO;
import com.musicmemory.model.dto.MusicSaveDTO;
import com.musicmemory.model.dto.MusicUpdateDTO;
import com.musicmemory.model.entity.Music;
import com.musicmemory.model.entity.User;
import com.musicmemory.model.vo.MusicVO;
import com.musicmemory.service.MusicService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 音樂業務服務實作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MusicServiceImpl implements MusicService {

    private final MusicMapper musicMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MusicVO save(String firebaseUid, MusicSaveDTO dto) {
        Long userId = getUserId(firebaseUid);

        Music music = new Music();
        music.setUserId(userId);
        music.setTitle(dto.getTitle());
        music.setArtist(dto.getArtist());
        music.setThumbnailUrl(dto.getThumbnailUrl());
        music.setDuration(dto.getDuration() != null ? dto.getDuration() : 0);
        music.setYoutubeUrl(dto.getYoutubeUrl());
        music.setChannelName(dto.getChannelName());
        music.setPublishedAt(dto.getPublishedAt());
        music.setIsCover(Boolean.TRUE.equals(dto.getIsCover()) ? 1 : 0);
        music.setOriginalMusicId(dto.getOriginalMusicId());
        music.setSyncOriginal(Boolean.TRUE.equals(dto.getSyncOriginal()) ? 1 : 0);
        music.setPlayCount(0);

        musicMapper.insert(music);
        log.info("音樂已儲存, userId={}, musicId={}, title={}", userId, music.getId(), music.getTitle());
        return toMusicVO(music);
    }

    @Override
    public IPage<MusicVO> listByUser(String firebaseUid, MusicQueryDTO query) {
        Long userId = getUserId(firebaseUid);

        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<Music>()
                .eq(Music::getUserId, userId);

        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(Music::getTitle, query.getKeyword())
                    .or()
                    .like(Music::getArtist, query.getKeyword())
            );
        }
        if ("cover".equalsIgnoreCase(query.getFilter())) {
            wrapper.eq(Music::getIsCover, 1);
        }

        applySort(wrapper, query.getSort(), query.getOrder());

        Page<Music> page = new Page<>(query.getPage(), query.getSize());
        IPage<Music> musicPage = musicMapper.selectPage(page, wrapper);
        return musicPage.convert(this::toMusicVO);
    }

    @Override
    public MusicVO getById(String firebaseUid, Long id) {
        Music music = requireMusicOwned(firebaseUid, id);
        return toMusicVO(music);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MusicVO update(String firebaseUid, Long id, MusicUpdateDTO dto) {
        Music music = requireMusicOwned(firebaseUid, id);

        if (StringUtils.hasText(dto.getTitle())) {
            music.setTitle(dto.getTitle());
        }
        if (StringUtils.hasText(dto.getArtist())) {
            music.setArtist(dto.getArtist());
        }
        if (StringUtils.hasText(dto.getThumbnailUrl())) {
            music.setThumbnailUrl(dto.getThumbnailUrl());
        }
        if (StringUtils.hasText(dto.getChannelName())) {
            music.setChannelName(dto.getChannelName());
        }
        musicMapper.updateById(music);
        return toMusicVO(music);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String firebaseUid, Long id) {
        Music music = requireMusicOwned(firebaseUid, id);
        musicMapper.deleteById(music.getId());
        log.info("音樂已刪除, musicId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCover(String firebaseUid, Long id, CoverDTO dto) {
        Music music = requireMusicOwned(firebaseUid, id);
        music.setIsCover(Boolean.TRUE.equals(dto.getIsCover()) ? 1 : 0);
        music.setOriginalMusicId(dto.getOriginalMusicId());
        musicMapper.updateById(music);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCoverSync(String firebaseUid, Long id, CoverSyncDTO dto) {
        Music music = requireMusicOwned(firebaseUid, id);
        music.setSyncOriginal(Boolean.TRUE.equals(dto.getSyncOriginal()) ? 1 : 0);
        musicMapper.updateById(music);
    }

    private Long getUserId(String firebaseUid) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getFirebaseUid, firebaseUid)
                .select(User::getId);
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            throw new BizException(ResultCode.NOT_FOUND, "用戶不存在");
        }
        return user.getId();
    }

    private Music requireMusicOwned(String firebaseUid, Long musicId) {
        Long userId = getUserId(firebaseUid);
        Music music = musicMapper.selectById(musicId);
        if (music == null || !music.getUserId().equals(userId)) {
            throw new BizException(ResultCode.NOT_FOUND, "音樂不存在或無權限");
        }
        return music;
    }

    private void applySort(LambdaQueryWrapper<Music> wrapper, String sort, String order) {
        boolean isAsc = "asc".equalsIgnoreCase(order);
        if (sort == null) {
            wrapper.orderBy(true, false, Music::getCreatedAt);
            return;
        }
        switch (sort) {
            case "publishedAt" -> wrapper.orderBy(true, isAsc, Music::getPublishedAt);
            case "playCount" -> wrapper.orderBy(true, isAsc, Music::getPlayCount);
            case "title" -> wrapper.orderBy(true, isAsc, Music::getTitle);
            default -> wrapper.orderBy(true, false, Music::getCreatedAt);
        }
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
        vo.setIsCover(music.getIsCover() == 1);
        vo.setOriginalMusicId(music.getOriginalMusicId());
        vo.setSyncOriginal(music.getSyncOriginal() == 1);
        vo.setPlayCount(music.getPlayCount());
        vo.setAiGenre(music.getAiGenre());
        vo.setAiMood(music.getAiMood());
        vo.setAiScene(music.getAiScene());
        vo.setCreatedAt(music.getCreatedAt());
        return vo;
    }
}
