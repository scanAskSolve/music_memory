package com.musicmemory.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 音樂標籤關聯實體（對應 t_music_tag 表）
 */
@Data
@TableName("t_music_tag")
public class MusicTag implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long musicId;

    private Long tagId;

    private LocalDateTime createdAt;
}
