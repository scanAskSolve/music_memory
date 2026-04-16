package com.musicmemory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicmemory.model.entity.SwipeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 滑動記錄資料存取介面
 */
@Mapper
public interface SwipeRecordMapper extends BaseMapper<SwipeRecord> {

    @Select("SELECT music_id FROM t_swipe_record WHERE user_id = #{userId}")
    List<Long> selectSwipedMusicIds(Long userId);
}
