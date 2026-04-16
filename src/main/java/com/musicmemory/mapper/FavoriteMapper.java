package com.musicmemory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicmemory.model.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

/**
 * 收藏資料存取介面
 */
@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
}
