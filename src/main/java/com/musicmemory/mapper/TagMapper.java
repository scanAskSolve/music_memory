package com.musicmemory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicmemory.model.entity.Tag;
import org.apache.ibatis.annotations.Mapper;

/**
 * 標籤資料存取介面
 */
@Mapper
public interface TagMapper extends BaseMapper<Tag> {
}
