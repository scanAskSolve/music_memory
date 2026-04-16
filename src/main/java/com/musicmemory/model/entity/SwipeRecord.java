package com.musicmemory.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 滑動記錄實體（對應 t_swipe_record 表）
 */
@Data
@TableName("t_swipe_record")
public class SwipeRecord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long musicId;

    private String action;

    private Integer listenDuration;

    private LocalDateTime createdAt;
}
