# 音樂記憶 — API 設計規劃

| 屬性 | 值 |
|------|-----|
| 作者 | Music Memory Team |
| 日期 | 2026-04-16 |
| 狀態 | 草稿 |
| 版本 | v1.0 |

## 背景

定義音樂記憶後端所有 RESTful API 的介面規格，供前後端開發對接使用。

## 通用規範

- Base URL：`/api/v1`
- 回傳格式：JSON
- 認證：Firebase ID Token，放於 `Authorization: Bearer <Firebase ID Token>` Header
- 後端透過 Firebase Admin SDK 驗證 Token 有效性

### 統一回應格式

```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": 1713254400000
}
```

---

## 1. 認證模組 `/api/v1/auth`

認證由 Firebase Authentication 全權處理，後端不提供註冊/登入 API。

| 方法 | 路徑 | 說明 | 認證 |
|------|------|------|------|
| POST | `/sync` | 首次登入同步用戶資訊至本地 DB | ✔ Firebase Token |
| GET | `/me` | 取得當前登入用戶資訊 | ✔ Firebase Token |
| DELETE | `/account` | 註銷帳號 | ✔ Firebase Token |

### 同步用戶回應範例

```json
{
  "code": 200,
  "data": {
    "userId": 1001,
    "firebaseUid": "abc123def456",
    "displayName": "John Doe",
    "email": "john@gmail.com",
    "avatarUrl": "https://lh3.googleusercontent.com/...",
    "provider": "google.com",
    "isNewUser": true
  }
}
```

## 2. 用戶模組 `/api/v1/user`

| 方法 | 路徑 | 說明 | 認證 |
|------|------|------|------|
| GET | `/profile` | 取得個人資料 | ✔ Firebase Token |
| PUT | `/profile` | 更新個人資料 | ✔ Firebase Token |
| GET | `/linked-accounts` | 查看已綁定 OAuth 帳號 | ✔ Firebase Token |

## 3. 音樂解析模組 `/api/v1/music`

| 方法 | 路徑 | 說明 | 認證 |
|------|------|------|------|
| POST | `/parse` | 解析 YouTube 網址 | ✔ |
| POST | `/save` | 儲存解析結果至用戶清單 | ✔ |
| GET | `/list` | 取得用戶音樂清單（分頁、排序、篩選）| ✔ |
| GET | `/{id}` | 取得單曲詳情 | ✔ |
| PUT | `/{id}` | 更新音樂資訊 | ✔ |
| DELETE | `/{id}` | 刪除音樂 | ✔ |
| PUT | `/{id}/cover` | 標記/取消 Cover 曲 | ✔ |
| PUT | `/{id}/cover/sync` | 開關 Cover 曲原曲同步 | ✔ |

### 解析請求/回應範例

```json
// POST /api/v1/music/parse
// Request:
{ "url": "https://www.youtube.com/watch?v=dQw4w9WgXcQ" }

// Response:
{
  "code": 200,
  "data": {
    "title": "Never Gonna Give You Up",
    "artist": "Rick Astley",
    "thumbnail": "https://i.ytimg.com/vi/xxx/maxresdefault.jpg",
    "duration": 213,
    "publishedAt": "2009-10-25",
    "channelName": "Rick Astley",
    "originalUrl": "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
    "isCover": false
  }
}
```

### 清單查詢參數

```
GET /api/v1/music/list?page=1&size=20&sort=playCount&order=desc&filter=cover&keyword=愛
```

## 4. AI 推薦模組 `/api/v1/recommend`

| 方法 | 路徑 | 說明 | 認證 |
|------|------|------|------|
| GET | `/cards` | 取得推薦卡片列表（預載 20 張）| ✔ |
| POST | `/swipe` | 回報滑動結果 | ✔ |
| GET | `/favorites` | 取得愛心收藏清單 | ✔ |

### 滑動回報範例

```json
{ "musicId": 12345, "action": "like", "listenDuration": 45 }
```

## 5. 歌詞模組 `/api/v1/lyric`

| 方法 | 路徑 | 說明 | 認證 |
|------|------|------|------|
| GET | `/{musicId}` | 取得 LRC 歌詞 | ✔ |
| POST | `/{musicId}/upload` | 上傳 LRC 檔案 | ✔ |
| GET | `/{musicId}/search` | 自動搜尋歌詞來源 | ✔ |

## 6. 下載模組 `/api/v1/download`

| 方法 | 路徑 | 說明 | 認證 |
|------|------|------|------|
| POST | `/request` | 提交下載請求 | ✔ |
| GET | `/status/{taskId}` | 查詢下載進度 | ✔ |
| GET | `/file/{taskId}` | 取得下載檔案 | ✔ |
| POST | `/backup` | 備份至雲端 | ✔ |

## 7. 播放記錄模組 `/api/v1/play-history`

| 方法 | 路徑 | 說明 | 認證 |
|------|------|------|------|
| POST | `/record` | 記錄一次播放 | ✔ |
| GET | `/stats` | 取得播放統計 | ✔ |

---

## 錯誤碼定義

| Code | 說明 |
|------|------|
| 200 | 成功 |
| 400 | 請求參數錯誤 |
| 401 | Firebase Token 無效或過期 |
| 403 | 無權限 |
| 404 | 資源不存在 |
| 1001 | YouTube 網址解析失敗 |
| 1002 | 不支援的網址格式 |
| 1003 | Firebase 帳號同步失敗 |
| 1004 | 帳號已被停用 |
| 2001 | 下載任務失敗 |
| 2002 | 歌詞未找到 |

---

## 參考

- [Notion API 設計規劃](https://www.notion.so/34495a2a16f78136a360eddaa94bc6cc)
