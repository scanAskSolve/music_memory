-- =====================================================
-- 音樂記憶 Music Memory — 資料庫初始化腳本
-- 資料庫: MySQL 8.x
-- 編碼: UTF-8 (utf8mb4)
-- =====================================================

CREATE DATABASE IF NOT EXISTS `music_memory`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE `music_memory`;

-- -------------------------------------------
-- 1. 用戶表 t_user
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `t_user` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    `firebase_uid`   VARCHAR(128) NOT NULL COMMENT 'Firebase 用戶唯一 ID',
    `display_name`   VARCHAR(100)          DEFAULT NULL COMMENT '顯示名稱',
    `email`          VARCHAR(200)          DEFAULT NULL COMMENT '電子信箱',
    `avatar_url`     VARCHAR(500)          DEFAULT NULL COMMENT '頭像 URL',
    `auth_provider`  VARCHAR(50)  NOT NULL COMMENT '認證提供者 (google.com / apple.com / facebook.com)',
    `last_login_at`  DATETIME              DEFAULT NULL COMMENT '最後登入時間',
    `created_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    `updated_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    `deleted`        TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '邏輯刪除 (0=正常, 1=已刪除)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_firebase_uid` (`firebase_uid`),
    KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用戶表';

-- -------------------------------------------
-- 2. 音樂表 t_music
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `t_music` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    `user_id`           BIGINT       NOT NULL COMMENT '所屬用戶 ID',
    `title`             VARCHAR(200) NOT NULL COMMENT '音樂名稱',
    `artist`            VARCHAR(200)          DEFAULT NULL COMMENT '演出者',
    `thumbnail_url`     VARCHAR(500)          DEFAULT NULL COMMENT '封面圖片 URL',
    `duration`          INT          NOT NULL DEFAULT 0 COMMENT '時長 (秒)',
    `youtube_url`       VARCHAR(500) NOT NULL COMMENT 'YouTube 原始網址',
    `channel_name`      VARCHAR(200)          DEFAULT NULL COMMENT '頻道名稱',
    `published_at`      DATE                  DEFAULT NULL COMMENT '發布日期',
    `is_cover`          TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否為 Cover 曲',
    `original_music_id` BIGINT                DEFAULT NULL COMMENT '原曲 ID',
    `sync_original`     TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否同步原曲更新',
    `play_count`        INT          NOT NULL DEFAULT 0 COMMENT '聽歌次數',
    `ai_genre`          VARCHAR(50)           DEFAULT NULL COMMENT 'AI 曲風分類',
    `ai_mood`           VARCHAR(50)           DEFAULT NULL COMMENT 'AI 情緒分類',
    `ai_scene`          VARCHAR(50)           DEFAULT NULL COMMENT 'AI 場景分類',
    `created_at`        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上傳時間',
    `updated_at`        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    `deleted`           TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '邏輯刪除',
    PRIMARY KEY (`id`),
    KEY `idx_user_deleted` (`user_id`, `deleted`),
    UNIQUE KEY `uk_user_youtube` (`user_id`, `youtube_url`),
    FULLTEXT KEY `ft_title_artist` (`title`, `artist`),
    KEY `fk_music_original` (`original_music_id`),
    CONSTRAINT `fk_music_user` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`),
    CONSTRAINT `fk_music_original` FOREIGN KEY (`original_music_id`) REFERENCES `t_music` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='音樂表';

-- -------------------------------------------
-- 3. 播放歷史表 t_play_history
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `t_play_history` (
    `id`              BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    `user_id`         BIGINT   NOT NULL COMMENT '用戶 ID',
    `music_id`        BIGINT   NOT NULL COMMENT '音樂 ID',
    `listen_duration` INT      NOT NULL DEFAULT 0 COMMENT '實際聽歌時長 (秒)',
    `played_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '播放時間',
    PRIMARY KEY (`id`),
    KEY `idx_user_played` (`user_id`, `played_at`),
    CONSTRAINT `fk_ph_user` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`),
    CONSTRAINT `fk_ph_music` FOREIGN KEY (`music_id`) REFERENCES `t_music` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='播放歷史表';

-- -------------------------------------------
-- 4. 歌詞表 t_lyric
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `t_lyric` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    `music_id`    BIGINT      NOT NULL COMMENT '音樂 ID',
    `lrc_content` TEXT        NOT NULL COMMENT 'LRC 格式歌詞',
    `source`      VARCHAR(50) NOT NULL DEFAULT 'auto' COMMENT '來源 (auto / manual)',
    `created_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    `updated_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_music_id` (`music_id`),
    CONSTRAINT `fk_lyric_music` FOREIGN KEY (`music_id`) REFERENCES `t_music` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌詞表';

-- -------------------------------------------
-- 5. 滑動記錄表 t_swipe_record
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `t_swipe_record` (
    `id`              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    `user_id`         BIGINT      NOT NULL COMMENT '用戶 ID',
    `music_id`        BIGINT      NOT NULL COMMENT '音樂 ID',
    `action`          VARCHAR(20) NOT NULL COMMENT '操作 (like / dislike / love)',
    `listen_duration` INT         NOT NULL DEFAULT 0 COMMENT '試聽時長 (秒)',
    `created_at`      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作時間',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_music` (`user_id`, `music_id`),
    CONSTRAINT `fk_sr_user` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`),
    CONSTRAINT `fk_sr_music` FOREIGN KEY (`music_id`) REFERENCES `t_music` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='滑動記錄表';

-- -------------------------------------------
-- 6. 收藏表 t_favorite
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `t_favorite` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    `user_id`    BIGINT   NOT NULL COMMENT '用戶 ID',
    `music_id`   BIGINT   NOT NULL COMMENT '音樂 ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏時間',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_music` (`user_id`, `music_id`),
    CONSTRAINT `fk_fav_user` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`),
    CONSTRAINT `fk_fav_music` FOREIGN KEY (`music_id`) REFERENCES `t_music` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- -------------------------------------------
-- 7. 下載任務表 t_download_task
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `t_download_task` (
    `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    `user_id`       BIGINT      NOT NULL COMMENT '用戶 ID',
    `music_id`      BIGINT      NOT NULL COMMENT '音樂 ID',
    `status`        VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '狀態 (pending / downloading / completed / failed)',
    `file_path`     VARCHAR(500)         DEFAULT NULL COMMENT '檔案路徑',
    `backup_target` VARCHAR(50) NOT NULL DEFAULT 'local' COMMENT '備份目標 (local / cloud)',
    `progress`      INT         NOT NULL DEFAULT 0 COMMENT '進度 (0-100)',
    `created_at`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    `updated_at`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    PRIMARY KEY (`id`),
    KEY `idx_user_status` (`user_id`, `status`),
    CONSTRAINT `fk_dt_user` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`),
    CONSTRAINT `fk_dt_music` FOREIGN KEY (`music_id`) REFERENCES `t_music` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='下載任務表';

-- -------------------------------------------
-- 8. 標籤表 t_tag
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `t_tag` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    `name`       VARCHAR(50) NOT NULL COMMENT '標籤名稱',
    `category`   VARCHAR(30) NOT NULL COMMENT '分類 (genre / mood / scene / custom)',
    `is_system`  TINYINT(1)  NOT NULL DEFAULT 0 COMMENT '是否為系統預設',
    `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name_category` (`name`, `category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='標籤表';

-- -------------------------------------------
-- 9. 音樂標籤關聯表 t_music_tag
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `t_music_tag` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主鍵',
    `music_id`   BIGINT   NOT NULL COMMENT '音樂 ID',
    `tag_id`     BIGINT   NOT NULL COMMENT '標籤 ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_music_tag` (`music_id`, `tag_id`),
    CONSTRAINT `fk_mt_music` FOREIGN KEY (`music_id`) REFERENCES `t_music` (`id`),
    CONSTRAINT `fk_mt_tag` FOREIGN KEY (`tag_id`) REFERENCES `t_tag` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='音樂標籤關聯表';

-- -------------------------------------------
-- 系統預設標籤 (曲風)
-- -------------------------------------------
INSERT IGNORE INTO `t_tag` (`name`, `category`, `is_system`) VALUES
('Pop', 'genre', 1),
('Rock', 'genre', 1),
('Jazz', 'genre', 1),
('R&B', 'genre', 1),
('Hip-Hop', 'genre', 1),
('Electronic', 'genre', 1),
('Classical', 'genre', 1),
('Country', 'genre', 1),
('Folk', 'genre', 1),
('Metal', 'genre', 1);

-- -------------------------------------------
-- 系統預設標籤 (情緒)
-- -------------------------------------------
INSERT IGNORE INTO `t_tag` (`name`, `category`, `is_system`) VALUES
('快樂', 'mood', 1),
('憂傷', 'mood', 1),
('平靜', 'mood', 1),
('激動', 'mood', 1),
('浪漫', 'mood', 1),
('懷舊', 'mood', 1);

-- -------------------------------------------
-- 系統預設標籤 (場景)
-- -------------------------------------------
INSERT IGNORE INTO `t_tag` (`name`, `category`, `is_system`) VALUES
('運動', 'scene', 1),
('工作', 'scene', 1),
('睡前', 'scene', 1),
('通勤', 'scene', 1),
('聚會', 'scene', 1),
('閱讀', 'scene', 1);
