package com.musicmemory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.musicmemory.common.ResultCode;
import com.musicmemory.common.exception.BizException;
import com.musicmemory.mapper.LyricMapper;
import com.musicmemory.model.entity.Lyric;
import com.musicmemory.model.vo.LyricVO;
import com.musicmemory.service.LyricService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 歌詞服務實作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LyricServiceImpl implements LyricService {

    private final LyricMapper lyricMapper;

    @Override
    public LyricVO getByMusicId(Long musicId) {
        Lyric lyric = lyricMapper.selectOne(
                new LambdaQueryWrapper<Lyric>().eq(Lyric::getMusicId, musicId)
        );
        if (lyric == null) {
            throw new BizException(ResultCode.LYRIC_NOT_FOUND);
        }
        return toLyricVO(lyric);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LyricVO upload(Long musicId, MultipartFile file) {
        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            return upsertLyric(musicId, content, "manual");
        } catch (IOException e) {
            log.error("讀取歌詞檔案失敗, musicId={}", musicId, e);
            throw new BizException(ResultCode.INTERNAL_ERROR, "讀取歌詞檔案失敗");
        }
    }

    @Override
    public LyricVO search(Long musicId) {
        // TODO: 接入第三方歌詞搜尋 API（如 Musixmatch、NetEase 等）
        throw new BizException(ResultCode.LYRIC_NOT_FOUND, "自動搜尋歌詞功能尚未實作");
    }

    private LyricVO upsertLyric(Long musicId, String content, String source) {
        Lyric existing = lyricMapper.selectOne(
                new LambdaQueryWrapper<Lyric>().eq(Lyric::getMusicId, musicId)
        );

        if (existing != null) {
            existing.setLrcContent(content);
            existing.setSource(source);
            lyricMapper.updateById(existing);
            return toLyricVO(existing);
        }

        Lyric lyric = new Lyric();
        lyric.setMusicId(musicId);
        lyric.setLrcContent(content);
        lyric.setSource(source);
        lyricMapper.insert(lyric);
        return toLyricVO(lyric);
    }

    private LyricVO toLyricVO(Lyric lyric) {
        LyricVO vo = new LyricVO();
        vo.setMusicId(lyric.getMusicId());
        vo.setLrcContent(lyric.getLrcContent());
        vo.setSource(lyric.getSource());
        return vo;
    }
}
