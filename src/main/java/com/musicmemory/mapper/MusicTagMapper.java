package com.musicmemory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicmemory.model.entity.MusicTag;
import org.apache.ibatis.annotations.Mapper;

/**
 * 音樂標籤關聯資料存取介面
 */
@Mapper
public interface MusicTagMapper extends BaseMapper<MusicTag> {
}
