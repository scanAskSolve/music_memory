package com.musicmemory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicmemory.model.entity.DownloadTask;
import org.apache.ibatis.annotations.Mapper;

/**
 * 下載任務資料存取介面
 */
@Mapper
public interface DownloadTaskMapper extends BaseMapper<DownloadTask> {
}
