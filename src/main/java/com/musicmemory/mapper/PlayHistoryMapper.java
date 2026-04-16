package com.musicmemory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicmemory.model.entity.PlayHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 播放歷史資料存取介面
 */
@Mapper
public interface PlayHistoryMapper extends BaseMapper<PlayHistory> {

    @Select("SELECT COUNT(*) FROM t_play_history WHERE user_id = #{userId}")
    int countByUserId(Long userId);

    @Select("SELECT COALESCE(SUM(listen_duration), 0) FROM t_play_history WHERE user_id = #{userId}")
    long sumListenDurationByUserId(Long userId);

    @Select("SELECT COUNT(DISTINCT music_id) FROM t_play_history WHERE user_id = #{userId}")
    int countDistinctMusicByUserId(Long userId);
}
