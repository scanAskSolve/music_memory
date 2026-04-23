package com.musicmemory.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDate;

/**
 * 音樂實體（對應 t_music 表）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_music")
@ToString
public class Music extends BaseEntity {

    private Long userId;

    private String title;

    private String artist;

    private String thumbnailUrl;

    private Integer duration;

    private String youtubeUrl;

    private String channelName;

    private LocalDate publishedAt;

    private Integer isCover;

    private Long originalMusicId;

    private Integer syncOriginal;

    private Integer playCount;

    private String aiGenre;

    private String aiMood;

    private String aiScene;
}
