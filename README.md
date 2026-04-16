# 音樂記憶 Music Memory — Backend

音樂伴隨從小到大的記憶，把握現在將所有有印象及回憶的歌進行保存。

## 專案簡介

音樂記憶後端服務，提供 RESTful API 供前端（Flutter）調用。

## 技術棧

| 技術 | 用途 |
|------|------|
| Java 17+ | 基礎語言 |
| Spring Boot 3.3.x | Web 框架 |
| Spring Security | 安全框架 |
| MyBatis-Plus 3.5.x | ORM |
| Firebase Admin SDK | 用戶認證（OAuth） |
| MySQL 8.x | 主資料庫 |
| Redis 7.x | 快取 |
| MinIO / S3 | 物件儲存 |
| RabbitMQ | 消息佇列 |

## 核心功能

- **用戶認證**：Firebase Authentication + OAuth（Google / Apple / Facebook）
- **YouTube 解析**：解析 YouTube 網址，擷取音樂元資料
- **AI 推薦**：基於用戶行為的智慧音樂推薦
- **清單管理**：音樂收藏、分類、排序、搜尋
- **歌詞服務**：LRC 同步歌詞儲存與查詢
- **下載備份**：音樂下載與雲端備份任務管理

## 專案結構

```
music_memory/
├── src/main/java/com/musicmemory/
│   ├── MusicMemoryApplication.java     # 啟動入口
│   ├── config/                         # 配置層
│   │   ├── FirebaseConfig.java         # Firebase Admin SDK
│   │   ├── SecurityConfig.java         # Spring Security
│   │   ├── MyBatisPlusConfig.java      # MyBatis-Plus (分頁+自動填充)
│   │   ├── RedisConfig.java            # Redis 序列化
│   │   ├── WebMvcConfig.java           # CORS
│   │   └── AsyncConfig.java            # 非同步線程池
│   ├── filter/
│   │   └── FirebaseTokenFilter.java    # Firebase Token 驗證過濾器
│   ├── controller/                     # 接口層
│   │   ├── AuthController.java         # 認證 API
│   │   ├── UserController.java         # 用戶 API
│   │   ├── MusicController.java        # 音樂解析+管理 API
│   │   ├── RecommendController.java    # AI 推薦 API
│   │   ├── LyricController.java        # 歌詞 API
│   │   ├── DownloadController.java     # 下載 API
│   │   └── PlayHistoryController.java  # 播放記錄 API
│   ├── service/                        # 業務層
│   │   ├── FirebaseAuthService.java
│   │   ├── UserService.java
│   │   ├── MusicService.java
│   │   ├── YouTubeParseService.java
│   │   ├── RecommendService.java
│   │   ├── LyricService.java
│   │   ├── DownloadService.java
│   │   ├── PlayHistoryService.java
│   │   └── impl/                       # 實作類
│   ├── mapper/                         # 資料層 (MyBatis-Plus)
│   ├── model/
│   │   ├── entity/                     # 資料表實體
│   │   ├── dto/                        # 請求物件
│   │   └── vo/                         # 回應物件
│   ├── common/                         # 通用組件
│   │   ├── Result.java                 # 統一回應封裝
│   │   ├── ResultCode.java             # 錯誤碼
│   │   ├── PageQuery.java              # 分頁查詢
│   │   └── exception/                  # 異常處理
│   ├── constant/                       # 常量
│   ├── enums/                          # 枚舉
│   └── util/                           # 工具類
├── src/main/resources/
│   ├── application.yml                 # 主配置
│   ├── application-dev.yml             # 開發環境
│   └── application-prod.yml            # 生產環境
├── sql/
│   └── init.sql                        # 資料庫初始化腳本
├── doc/
│   ├── DEPLOY.md                       # 部署文件
│   └── design/                         # 設計文件
├── Dockerfile                          # Docker 建構
├── docker-compose.yml                  # 服務編排
└── pom.xml                             # Maven 建構
```

## 快速啟動

### 前置準備

1. 安裝 Java 17+、Maven 3.8+
2. 從 Firebase Console 下載服務帳號金鑰至 `src/main/resources/firebase-service-account.json`

### Docker Compose（推薦）

```bash
docker compose up -d
```

### 手動啟動

```bash
# 初始化資料庫
mysql -u root -p < sql/init.sql

# 編譯打包
mvn clean package -DskipTests

# 啟動
java -jar target/music-memory-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev
```

## API 概覽

| 模組 | Base Path | 說明 |
|------|-----------|------|
| 認證 | `/api/v1/auth` | 用戶同步、登入資訊、帳號註銷 |
| 用戶 | `/api/v1/user` | 個人資料、綁定帳號 |
| 音樂 | `/api/v1/music` | YouTube 解析、清單 CRUD |
| 推薦 | `/api/v1/recommend` | 推薦卡片、滑動回報、收藏 |
| 歌詞 | `/api/v1/lyric` | LRC 歌詞查詢、上傳 |
| 下載 | `/api/v1/download` | 下載任務、備份 |
| 播放 | `/api/v1/play-history` | 播放記錄、統計 |

## 文件目錄

```
doc/
├── DEPLOY.md                               # 部署文件
└── design/
    ├── 2026-04-16-product-requirements.md   # 產品需求規格
    ├── 2026-04-16-technical-architecture.md  # 技術架構設計
    ├── 2026-04-16-api-design.md              # API 設計規劃
    └── 2026-04-16-database-design.md         # 資料庫設計
```

## 關聯專案

- **前端**：[music_memory_ui](../music_memory_ui/) — Flutter (iOS / Android / Web)
- **產品設計文件**：[Notion](https://www.notion.so/34495a2a16f7811391b7dca59db3429e)
