package com.musicmemory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicmemory.model.entity.Lyric;
import org.apache.ibatis.annotations.Mapper;

/**
 * 歌詞資料存取介面
 */
@Mapper
public interface LyricMapper extends BaseMapper<Lyric> {
}
