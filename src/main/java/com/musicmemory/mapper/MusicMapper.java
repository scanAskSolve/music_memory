package com.musicmemory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicmemory.model.entity.Music;
import org.apache.ibatis.annotations.Mapper;

/**
 * 音樂資料存取介面
 */
@Mapper
public interface MusicMapper extends BaseMapper<Music> {
}
