package com.musicmemory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicmemory.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用戶資料存取介面
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
