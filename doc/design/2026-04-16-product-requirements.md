# 音樂記憶 — 後端需求規格

| 屬性 | 值 |
|------|-----|
| 作者 | Music Memory Team |
| 日期 | 2026-04-16 |
| 狀態 | 草稿 |
| 版本 | v1.0 |

## 背景

音樂記憶 (Music Memory) 是一款結合 YouTube 音樂解析、AI 智慧推薦與社交探索的跨平台音樂應用程式。本文件定義後端服務的功能需求與技術規格。

## 專案資訊

| 項目 | 內容 |
|------|------|
| 專案名稱 | music_memory |
| 語言 | Java 17+ |
| 框架 | Spring Boot 3.x |
| 資料庫 | MySQL 8.x |
| 快取 | Redis |
| 認證 | Firebase Authentication (OAuth) |

---

## 功能需求

### F0：用戶認證（Firebase Authentication + OAuth）

所有用戶認證統一透過 Firebase Authentication 處理，後端不自行管理密碼，僅透過 Firebase Admin SDK 驗證 ID Token。

**支援的 OAuth 提供者：**

| 提供者 | 優先級 | 說明 |
|--------|--------|------|
| Google | P0 | 必須支援 |
| Apple | P0 | iOS 上架必要條件 |
| Facebook | P1 | 社交平台覆蓋 |
| Email/Password | P1 | 備用方案 |
| 匿名登入 | P2 | 試用後可綁定帳號 |

**認證流程：**

```
Flutter App → Firebase Auth (OAuth) → 取得 ID Token
                                          ↓
Spring Boot API ← Authorization: Bearer <ID Token>
       ↓
Firebase Admin SDK 驗證 Token → 取得 uid + 用戶資訊
       ↓
MySQL UPSERT t_user (firebase_uid) → 回傳業務數據
```

### F1：YouTube 音樂解析

- 接收前端傳來的 YouTube 網址
- 解析並擷取：音樂名稱、演出者、封面圖片、影片時長、發布日期、頻道名稱
- 支援 `youtu.be` 與 `youtube.com` 格式
- Cover 曲辨識標記與原曲關聯
- Cover 曲可選擇是否同步更新原曲資訊
- 解析時間 < 3 秒

### F2：AI 智慧推薦

- 根據用戶行為數據（喜歡/不喜歡/聽歌次數/聽歌時長）訓練推薦模型
- 推薦因素：音樂風格、演出者、情緒標籤、聽歌時段、用戶偏好歷史
- 推薦列表預載充不少於 20 首
- 不重複推薦已跳過的歌曲
- 記錄滑動行為（like / dislike / love）

### F3：音樂清單管理

- 列出用戶所有已收藏音樂
- 支援多維度排序：發行時間、上傳時間、聽歌次數、AI 分類、是否原曲
- 支援搜尋功能（歌名 / 演出者）
- 支援批量操作（刪除 / 移動）
- AI 自動分類：曲風（Pop/Rock/Jazz...）、情緒（快樂/憂傷/平靜...）、場景（運動/工作/睡前...）

### F4：下載與備份（進階功能）

- 支援單曲/批量下載任務管理
- 下載進度追蹤
- 備份至雲端（Google Drive / iCloud）
- 非同步任務處理（消息佇列）

### F5：歌詞功能（進階功能）

- 支援 LRC 格式歌詞儲存與查詢
- 自動搜尋線上歌詞來源
- 支援手動上傳 LRC 檔案

---

## 非功能性需求

| 類別 | 需求 | 指標 |
|------|------|------|
| 效能 | API 回應時間 | P95 < 500ms |
| 可用性 | 服務可用率 | ≥ 99.5% |
| 安全性 | 認證機制 | Firebase Authentication + OAuth 2.0 |
| 安全性 | 傳輸加密 | TLS 1.3 |
| 安全性 | 數據加密 | AES-256（敏感數據）|

---

## 參考

- [Notion 產品設計文件](https://www.notion.so/34495a2a16f7811391b7dca59db3429e)
