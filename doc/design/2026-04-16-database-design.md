# 音樂記憶 — 資料庫設計

| 屬性 | 值 |
|------|-----|
| 作者 | Music Memory Team |
| 日期 | 2026-04-16 |
| 狀態 | 草稿 |
| 版本 | v1.0 |

## 背景

定義音樂記憶的 MySQL 資料庫結構，包含所有核心資料表、欄位規格與索引設計。

## 設計原則

- 所有表均包含 `created_at` 與 `updated_at` 時間戳欄位
- 採用邏輯刪除（`deleted` 欄位）
- 用戶認證統一使用 Firebase Authentication，用戶表以 `firebase_uid` 作為唯一識別，不儲存密碼

---

## ER 關係圖

```mermaid
erDiagram
    USER ||--o{ MUSIC : "collects"
    USER ||--o{ PLAY_HISTORY : "plays"
    USER ||--o{ SWIPE_RECORD : "swipes"
    USER ||--o{ FAVORITE : "favorites"
    MUSIC ||--o{ PLAY_HISTORY : "played_in"
    MUSIC ||--o| LYRIC : "has"
    MUSIC ||--o| MUSIC : "cover_of"
    MUSIC ||--o{ MUSIC_TAG : "tagged_with"
    MUSIC ||--o{ SWIPE_RECORD : "swiped_on"
    MUSIC ||--o{ FAVORITE : "in"
    MUSIC ||--o{ DOWNLOAD_TASK : "downloaded_as"
    TAG ||--o{ MUSIC_TAG : "applied_to"
```

---

## 資料表設計

### 1. 用戶表 `t_user`（Firebase 整合）

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| `id` | BIGINT | 主鍵（業務用）| PK, AUTO_INCREMENT |
| `firebase_uid` | VARCHAR(128) | Firebase 用戶唯一 ID | UNIQUE, NOT NULL |
| `display_name` | VARCHAR(100) | 顯示名稱（來自 OAuth）| NULLABLE |
| `email` | VARCHAR(200) | 電子信箱（來自 OAuth）| NULLABLE |
| `avatar_url` | VARCHAR(500) | 頭像 URL | NULLABLE |
| `auth_provider` | VARCHAR(50) | 認證提供者（google.com / apple.com / facebook.com）| NOT NULL |
| `last_login_at` | DATETIME | 最後登入時間 | NULLABLE |
| `created_at` | DATETIME | 建立時間 | DEFAULT CURRENT_TIMESTAMP |
| `updated_at` | DATETIME | 更新時間 | ON UPDATE CURRENT_TIMESTAMP |
| `deleted` | TINYINT(1) | 邏輯刪除 | DEFAULT 0 |

### 2. 音樂表 `t_music`

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| `id` | BIGINT | 主鍵 | PK, AUTO_INCREMENT |
| `user_id` | BIGINT | 所屬用戶 | FK → t_user.id |
| `title` | VARCHAR(200) | 音樂名稱 | NOT NULL |
| `artist` | VARCHAR(200) | 演出者 | NULLABLE |
| `thumbnail_url` | VARCHAR(500) | 封面圖片 | NULLABLE |
| `duration` | INT | 時長（秒）| DEFAULT 0 |
| `youtube_url` | VARCHAR(500) | YouTube 原始網址 | NOT NULL |
| `channel_name` | VARCHAR(200) | 頻道名稱 | NULLABLE |
| `published_at` | DATE | 發布日期 | NULLABLE |
| `is_cover` | TINYINT(1) | 是否為 Cover 曲 | DEFAULT 0 |
| `original_music_id` | BIGINT | 原曲 ID | NULLABLE, FK → t_music.id |
| `sync_original` | TINYINT(1) | 是否同步原曲更新 | DEFAULT 0 |
| `play_count` | INT | 聽歌次數 | DEFAULT 0 |
| `ai_genre` | VARCHAR(50) | AI 曲風分類 | NULLABLE |
| `ai_mood` | VARCHAR(50) | AI 情緒分類 | NULLABLE |
| `ai_scene` | VARCHAR(50) | AI 場景分類 | NULLABLE |
| `created_at` | DATETIME | 上傳時間 | DEFAULT CURRENT_TIMESTAMP |
| `updated_at` | DATETIME | 更新時間 | ON UPDATE CURRENT_TIMESTAMP |
| `deleted` | TINYINT(1) | 邏輯刪除 | DEFAULT 0 |

### 3. 播放歷史表 `t_play_history`

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| `id` | BIGINT | 主鍵 | PK, AUTO_INCREMENT |
| `user_id` | BIGINT | 用戶 ID | FK → t_user.id |
| `music_id` | BIGINT | 音樂 ID | FK → t_music.id |
| `listen_duration` | INT | 實際聽歌時長（秒）| DEFAULT 0 |
| `played_at` | DATETIME | 播放時間 | DEFAULT CURRENT_TIMESTAMP |

### 4. 歌詞表 `t_lyric`

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| `id` | BIGINT | 主鍵 | PK, AUTO_INCREMENT |
| `music_id` | BIGINT | 音樂 ID | FK → t_music.id, UNIQUE |
| `lrc_content` | TEXT | LRC 格式歌詞 | NOT NULL |
| `source` | VARCHAR(50) | 來源（auto / manual）| DEFAULT 'auto' |
| `created_at` | DATETIME | 建立時間 | DEFAULT CURRENT_TIMESTAMP |
| `updated_at` | DATETIME | 更新時間 | ON UPDATE CURRENT_TIMESTAMP |

### 5. 滑動記錄表 `t_swipe_record`

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| `id` | BIGINT | 主鍵 | PK, AUTO_INCREMENT |
| `user_id` | BIGINT | 用戶 ID | FK → t_user.id |
| `music_id` | BIGINT | 音樂 ID | FK → t_music.id |
| `action` | VARCHAR(20) | 操作（like / dislike / love）| NOT NULL |
| `listen_duration` | INT | 試聽時長（秒）| DEFAULT 0 |
| `created_at` | DATETIME | 操作時間 | DEFAULT CURRENT_TIMESTAMP |

### 6. 收藏表 `t_favorite`

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| `id` | BIGINT | 主鍵 | PK, AUTO_INCREMENT |
| `user_id` | BIGINT | 用戶 ID | FK → t_user.id |
| `music_id` | BIGINT | 音樂 ID | FK → t_music.id |
| `created_at` | DATETIME | 收藏時間 | DEFAULT CURRENT_TIMESTAMP |

### 7. 下載任務表 `t_download_task`

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| `id` | BIGINT | 主鍵 | PK, AUTO_INCREMENT |
| `user_id` | BIGINT | 用戶 ID | FK → t_user.id |
| `music_id` | BIGINT | 音樂 ID | FK → t_music.id |
| `status` | VARCHAR(20) | 狀態 | DEFAULT 'pending' |
| `file_path` | VARCHAR(500) | 檔案路徑 | NULLABLE |
| `backup_target` | VARCHAR(50) | 備份目標 | DEFAULT 'local' |
| `progress` | INT | 進度（0-100）| DEFAULT 0 |
| `created_at` | DATETIME | 建立時間 | DEFAULT CURRENT_TIMESTAMP |
| `updated_at` | DATETIME | 更新時間 | ON UPDATE CURRENT_TIMESTAMP |

### 8. 標籤表 `t_tag` 與關聯表 `t_music_tag`

**t_tag：**

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| `id` | BIGINT | 主鍵 | PK, AUTO_INCREMENT |
| `name` | VARCHAR(50) | 標籤名稱 | NOT NULL |
| `category` | VARCHAR(30) | 分類（genre / mood / scene / custom）| NOT NULL |
| `is_system` | TINYINT(1) | 是否為系統預設 | DEFAULT 0 |
| `created_at` | DATETIME | 建立時間 | DEFAULT CURRENT_TIMESTAMP |

**t_music_tag：**

| 欄位 | 類型 | 說明 | 約束 |
|------|------|------|------|
| `id` | BIGINT | 主鍵 | PK, AUTO_INCREMENT |
| `music_id` | BIGINT | 音樂 ID | FK → t_music.id |
| `tag_id` | BIGINT | 標籤 ID | FK → t_tag.id |
| `created_at` | DATETIME | 建立時間 | DEFAULT CURRENT_TIMESTAMP |

---

## 索引設計

| 表名 | 索引欄位 | 索引類型 | 用途 |
|------|----------|----------|------|
| `t_user` | `firebase_uid` | 唯一索引 | Firebase Token 驗證後快速定位用戶 |
| `t_user` | `email` | 索引 | 信箱查詢 |
| `t_music` | `user_id, deleted` | 複合索引 | 用戶音樂清單查詢 |
| `t_music` | `youtube_url` | 唯一索引 | 避免重複收藏 |
| `t_music` | `title, artist` | FULLTEXT | 搜尋功能 |
| `t_play_history` | `user_id, played_at` | 複合索引 | 播放歷史查詢 |
| `t_swipe_record` | `user_id, music_id` | 複合索引 | 避免重複推薦 |
| `t_favorite` | `user_id, music_id` | 唯一索引 | 避免重複收藏 |
| `t_music_tag` | `music_id, tag_id` | 唯一索引 | 避免重複標記 |

---

## 參考

- [Notion 資料庫設計 ERD](https://www.notion.so/34495a2a16f781389434e5ac930abb98)
