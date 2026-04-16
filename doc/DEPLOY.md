# 音樂記憶 Music Memory — 部署文件

| 屬性 | 值 |
|------|-----|
| 作者 | Music Memory Team |
| 日期 | 2026-04-16 |
| 版本 | v1.0 |

---

## 1. 環境需求

| 項目 | 最低版本 | 說明 |
|------|----------|------|
| Java | 17+ | LTS 版本，推薦 Eclipse Temurin |
| Maven | 3.8+ | 建構工具 |
| MySQL | 8.0+ | 主資料庫 |
| Redis | 7.0+ | 快取 |
| RabbitMQ | 3.12+ | 消息佇列 |
| Docker | 24.0+ | 容器化部署（可選） |
| Docker Compose | 2.20+ | 服務編排（可選） |

---

## 2. 快速啟動（Docker Compose）

### 2.1 前置準備

1. **Firebase 服務帳號金鑰**

   從 [Firebase Console](https://console.firebase.google.com/) 下載服務帳號 JSON 金鑰，放置至：

   ```
   src/main/resources/firebase-service-account.json
   ```

2. **複製環境變數範本**（可選，自訂帳密）

   修改 `docker-compose.yml` 中的環境變數。

### 2.2 一鍵啟動

```bash
# 啟動所有服務（MySQL + Redis + RabbitMQ + MinIO + App）
docker compose up -d

# 查看日誌
docker compose logs -f app

# 檢查服務狀態
docker compose ps
```

### 2.3 驗證服務

```bash
# Health Check
curl http://localhost:8080/actuator/health

# 預期回應
# {"status":"UP"}
```

### 2.4 停止服務

```bash
# 停止所有服務
docker compose down

# 停止並清除資料卷（慎用）
docker compose down -v
```

---

## 3. 手動部署

### 3.1 資料庫初始化

```bash
# 連接 MySQL
mysql -u root -p

# 執行初始化腳本
source sql/init.sql;
```

### 3.2 建構

```bash
# 打包（跳過測試）
mvn clean package -DskipTests

# 產物位於
# target/music-memory-1.0.0-SNAPSHOT.jar
```

### 3.3 執行

```bash
# 開發環境
java -jar target/music-memory-1.0.0-SNAPSHOT.jar \
  --spring.profiles.active=dev

# 生產環境（透過環境變數注入敏感資訊）
export DB_HOST=your-db-host
export DB_PASSWORD=your-db-password
export REDIS_HOST=your-redis-host
export REDIS_PASSWORD=your-redis-password

java -Xms512m -Xmx1024m -XX:+UseG1GC \
  -jar target/music-memory-1.0.0-SNAPSHOT.jar \
  --spring.profiles.active=prod
```

---

## 4. 生產環境配置

### 4.1 環境變數清單

| 變數名 | 必填 | 預設值 | 說明 |
|--------|------|--------|------|
| `SPRING_PROFILES_ACTIVE` | 是 | `dev` | 環境 profile（dev / prod） |
| `DB_HOST` | 是 | `localhost` | MySQL 主機位址 |
| `DB_PORT` | 否 | `3306` | MySQL 連接埠 |
| `DB_NAME` | 否 | `music_memory` | 資料庫名稱 |
| `DB_USERNAME` | 是 | - | 資料庫使用者名稱 |
| `DB_PASSWORD` | 是 | - | 資料庫密碼 |
| `REDIS_HOST` | 是 | `localhost` | Redis 主機位址 |
| `REDIS_PORT` | 否 | `6379` | Redis 連接埠 |
| `REDIS_PASSWORD` | 否 | - | Redis 密碼 |
| `MQ_HOST` | 是 | `localhost` | RabbitMQ 主機位址 |
| `MQ_PORT` | 否 | `5672` | RabbitMQ 連接埠 |
| `MQ_USERNAME` | 否 | `guest` | RabbitMQ 使用者名稱 |
| `MQ_PASSWORD` | 否 | `guest` | RabbitMQ 密碼 |

### 4.2 Firebase 設定

將 Firebase 服務帳號金鑰放至 classpath 或透過 Volume 掛載：

```yaml
# docker-compose.yml 中已配置
volumes:
  - ./firebase-service-account.json:/app/config/firebase-service-account.json:ro
```

或設定環境變數指定路徑：

```bash
export FIREBASE_SERVICE_ACCOUNT_PATH=/path/to/firebase-service-account.json
```

### 4.3 JVM 參數建議

| 環境 | 記憶體 | GC | 說明 |
|------|--------|-----|------|
| 開發 | `-Xms256m -Xmx512m` | G1GC | 本地開發 |
| 測試 | `-Xms512m -Xmx1024m` | G1GC | 壓力測試 |
| 生產 | `-Xms1g -Xmx2g` | G1GC | 雙節點部署 |

---

## 5. 部署架構

### 5.1 單機部署（開發/測試）

```
┌──────────────────────────────┐
│         Docker Host          │
│  ┌────────┐  ┌────────────┐  │
│  │  App   │──│   MySQL    │  │
│  │ :8080  │  │   :3306    │  │
│  └────┬───┘  └────────────┘  │
│       │      ┌────────────┐  │
│       ├──────│   Redis    │  │
│       │      │   :6379    │  │
│       │      └────────────┘  │
│       │      ┌────────────┐  │
│       └──────│  RabbitMQ  │  │
│              │   :5672    │  │
│              └────────────┘  │
└──────────────────────────────┘
```

### 5.2 生產部署（雙節點 + 負載均衡）

```
                    ┌───────────┐
                    │   Nginx   │
                    │    LB     │
                    └─────┬─────┘
                    ┌─────┴─────┐
              ┌─────┤           ├─────┐
              │     │           │     │
        ┌─────▼──┐  │     ┌─────▼──┐  │
        │ App-1  │  │     │ App-2  │  │
        │ :8080  │  │     │ :8080  │  │
        └────┬───┘  │     └────┬───┘  │
             │      │          │      │
        ┌────▼──────▼──────────▼──┐   │
        │     MySQL Master        │   │
        │        :3306            │   │
        └─────────┬───────────────┘   │
                  │                   │
        ┌─────────▼───────────────┐   │
        │    MySQL Replica        │   │
        │       :3307             │   │
        └─────────────────────────┘   │
                                      │
        ┌────────────────────┐        │
        │   Redis Cluster    │────────┘
        │      :6379         │
        └────────────────────┘
```

### 5.3 Nginx 配置範例

```nginx
upstream music_memory {
    server app-1:8080 weight=1;
    server app-2:8080 weight=1;
}

server {
    listen 80;
    server_name api.musicmemory.app;

    # 強制 HTTPS
    return 301 https://$host$request_uri;
}

server {
    listen 443 ssl http2;
    server_name api.musicmemory.app;

    ssl_certificate     /etc/nginx/ssl/fullchain.pem;
    ssl_certificate_key /etc/nginx/ssl/privkey.pem;
    ssl_protocols       TLSv1.2 TLSv1.3;

    location / {
        proxy_pass http://music_memory;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

        proxy_connect_timeout 10s;
        proxy_read_timeout 30s;
        proxy_send_timeout 30s;
    }

    location /actuator/health {
        proxy_pass http://music_memory;
        access_log off;
    }
}
```

---

## 6. CI/CD 建議

### 6.1 GitHub Actions 範例

```yaml
name: Build & Deploy

on:
  push:
    branches: [main]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'

      - name: Build with Maven
        run: mvn clean package -DskipTests -B

      - name: Build Docker Image
        run: docker build -t music-memory:${{ github.sha }} .

      - name: Push to Registry
        run: |
          docker tag music-memory:${{ github.sha }} your-registry/music-memory:latest
          docker push your-registry/music-memory:latest
```

### 6.2 部署流程

```
Code Push → GitHub Actions → Build JAR → Docker Image → Push Registry → Deploy to Server
```

---

## 7. 監控與運維

### 7.1 健康檢查

```bash
# Actuator Health
GET /actuator/health

# Actuator Info
GET /actuator/info

# Actuator Metrics
GET /actuator/metrics
```

### 7.2 日誌管理

- 日誌預設輸出至 stdout（Docker 友好）
- 生產環境建議接入 ELK / Loki 等日誌收集系統
- 日誌級別透過 `logging.level` 配置調整

### 7.3 備份策略

| 項目 | 頻率 | 保留天數 | 方式 |
|------|------|----------|------|
| MySQL 全量備份 | 每日 02:00 | 30 天 | mysqldump + 壓縮 |
| MySQL binlog | 即時 | 7 天 | 主從同步 |
| Redis RDB | 每小時 | 3 天 | Redis 自動 |
| MinIO 資料 | 每日 | 30 天 | mc mirror |

---

## 8. 故障排除

| 問題 | 可能原因 | 解決方案 |
|------|----------|----------|
| 啟動失敗 `FirebaseApp` | firebase-service-account.json 缺失 | 確認檔案存在於 classpath |
| DB 連線失敗 | MySQL 未啟動或帳密錯誤 | 檢查環境變數和 MySQL 狀態 |
| Redis 連線超時 | Redis 未啟動或防火牆 | 確認 Redis 服務和網路 |
| 401 Unauthorized | Firebase Token 無效 | 前端重新取得 Token |
| OOM | JVM 記憶體不足 | 調整 `-Xmx` 參數 |
