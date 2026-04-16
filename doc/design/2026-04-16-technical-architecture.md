# 音樂記憶 — 後端技術架構設計

| 屬性 | 值 |
|------|-----|
| 作者 | Music Memory Team |
| 日期 | 2026-04-16 |
| 狀態 | 草稿 |
| 版本 | v1.0 |

## 背景

定義音樂記憶後端服務的技術選型、模組劃分與部署架構。

## 技術選型

| 技術 | 用途 | 說明 |
|------|------|------|
| Java 17+ | 基礎語言 | LTS 版本 |
| Spring Boot 3.x | Web 框架 | RESTful API 開發 |
| MyBatis-Plus | ORM 框架 | 資料庫操作 |
| Spring Security + Firebase Admin SDK | 認證授權 | 驗證 Firebase ID Token |
| firebase-admin (Java) | Firebase 服務端 SDK | Token 驗證、用戶資訊取得 |
| Redis | 快取 | 熱點數據快取、Token 驗證結果快取 |
| MySQL 8.x | 主資料庫 | 核心業務資料儲存 |
| MinIO / AWS S3 | 物件儲存 | 音樂檔案、封面圖片儲存 |
| RabbitMQ / Kafka | 消息佇列 | 非同步任務處理（解析、下載）|

## 整體架構

```mermaid
graph TB
    subgraph Client["Flutter 前端"]
        A["iOS App"]
        B["Android App"]
        C["Web App"]
    end

    subgraph Auth["Firebase 認證"]
        FA["Firebase Authentication"]
    end

    subgraph Gateway["API 網關"]
        D["Nginx / API Gateway"]
    end

    subgraph Backend["Java 後端"]
        E["Spring Boot API"]
        EF["Firebase Admin SDK"]
        F["YouTube 解析服務"]
        G["AI 推薦服務"]
        H["歌詞服務"]
        I["下載服務"]
    end

    subgraph Storage["資料儲存"]
        J["MySQL"]
        K["Redis Cache"]
        L["MinIO / S3"]
    end

    Client --> FA
    Client --> D
    D --> E
    E --> EF
    EF -.-> FA
    E --> F
    E --> G
    E --> H
    E --> I
    E --> J
    E --> K
    F --> L
    I --> L
```

## 認證流程

```mermaid
sequenceDiagram
    participant App as Flutter App
    participant Firebase as Firebase Auth
    participant API as Spring Boot API
    participant DB as MySQL

    App->>Firebase: signInWithGoogle() / signInWithApple()
    Firebase-->>App: Firebase ID Token
    App->>API: POST /api/v1/auth/sync + Bearer Token
    API->>Firebase: verifyIdToken(token)
    Firebase-->>API: uid, email, displayName, photoURL, provider
    API->>DB: UPSERT t_user (firebase_uid)
    API-->>App: 用戶資訊 + 業務數據
```

## 模組劃分

```mermaid
graph TB
    subgraph Filter["安全過濾層"]
        F0["FirebaseTokenFilter"]
    end

    subgraph API["接口層 Controller"]
        A1["MusicController"]
        A2["UserController"]
        A3["RecommendController"]
        A4["LyricController"]
        A5["DownloadController"]
    end

    subgraph Service["服務層 Service"]
        S0["FirebaseAuthService"]
        S1["YouTubeParseService"]
        S2["MusicService"]
        S3["AIRecommendService"]
        S4["LyricService"]
        S5["DownloadService"]
        S6["UserService"]
    end

    subgraph DAO["資料層 Mapper"]
        D1["MusicMapper"]
        D2["UserMapper"]
        D3["PlayHistoryMapper"]
        D4["LyricMapper"]
    end

    F0 --> API
    API --> Service
    Service --> DAO
```

## 專案結構

```
music_memory/
├── src/main/java/com/musicmemory/
│   ├── config/
│   │   ├── FirebaseConfig.java
│   │   └── SecurityConfig.java
│   ├── filter/
│   │   └── FirebaseTokenFilter.java
│   ├── controller/
│   ├── service/
│   │   ├── impl/
│   │   └── FirebaseAuthService.java
│   ├── mapper/
│   ├── model/
│   │   ├── entity/
│   │   ├── dto/
│   │   └── vo/
│   ├── common/
│   └── MusicMemoryApplication.java
├── src/main/resources/
│   ├── firebase-service-account.json
│   ├── mapper/
│   └── application.yml
└── pom.xml
```

## 部署架構

```mermaid
graph LR
    subgraph Production["生產環境"]
        LB["Nginx 負載均衡"]
        APP1["Spring Boot 節點 1"]
        APP2["Spring Boot 節點 2"]
        DB[("MySQL Master")]
        DB_R[("MySQL Replica")]
        REDIS[("Redis Cluster")]
        OSS[("MinIO / S3")]
    end

    subgraph Google["Google Cloud"]
        FIRE["Firebase Authentication"]
    end

    LB --> APP1
    LB --> APP2
    APP1 --> DB
    APP2 --> DB
    DB --> DB_R
    APP1 --> REDIS
    APP2 --> REDIS
    APP1 --> OSS
    APP2 --> OSS
    APP1 -.-> FIRE
    APP2 -.-> FIRE
```

---

## 參考

- [Notion 技術架構設計](https://www.notion.so/34495a2a16f781e39791c09d0c157fcd)
