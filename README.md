# HabitProof Backend — AI Habit Tracker & Biometric Proof Engine

HabitProof is a production-grade habit accountability engine built with **Spring Boot 3.3** and **Java 21**, featuring **JWT authentication**, **Google OAuth**, **streak calculations**, and **AI Face Biometric Verification** via Docker & MinIO S3 object storage.

---

## 🛠️ Architecture & Tech Stack

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **Framework** | Spring Boot 3.3.0, Java 21 | Core REST API & Business Logic |
| **Security** | Spring Security 6, JJWT 0.12.5 | JWT Authentication, Google OAuth, BCrypt |
| **Database** | MySQL 8 / PostgreSQL with Flyway | Schema Versioning & Relational Data |
| **Object Storage** | MinIO / AWS S3 / Cloudflare R2 | Encrypted Selfie Verification Storage |
| **Biometric AI** | ZepIris (InsightFace / ArcFace) | Facial Landmark Extraction & Verification |
| **Docs / Health** | SpringDoc OpenAPI 2.5, Actuator | Swagger UI & System Monitoring |

---

## 🚀 Part 1: Local Development Setup (Any Machine)

Follow these steps to run HabitProof on Windows, macOS, or Linux.

### 1. Prerequisites
- **Java 21 JDK** (Eclipse Temurin, Amazon Corretto, or Oracle)
- **Maven 3.9+** (`mvn -v`)
- **Docker Desktop** (for MySQL, MinIO, and ZepIris AI service)
- **Git**

---

### 2. Start Supporting Services (Docker)

Create a `docker-compose.yml` file (or use the one in the project root):

```yaml
version: '3.8'

services:
  # 1. MySQL Database
  mysql:
    image: mysql:8.0
    container_name: habitproof-mysql
    restart: always
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: habitproof
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  # 2. MinIO S3 Object Storage
  minio:
    image: minio/minio:latest
    container_name: habitproof-minio
    restart: always
    command: server /data --console-address ":9001"
    environment:
      MINIO_ROOT_USER: minioadmin
      MINIO_ROOT_PASSWORD: minioadmin
    ports:
      - "9000:9000"
      - "9001:9001"
    volumes:
      - minio_data:/data

  # 3. MinIO Bucket Initializer
  minio-init:
    image: minio/mc:latest
    depends_on:
      - minio
    entrypoint: >
      /bin/sh -c "
      /usr/bin/mc alias set myminio http://minio:9000 minioadmin minioadmin;
      /usr/bin/mc mb myminio/habitproof-proofs --ignore-existing;
      /usr/bin/mc anonymous set download myminio/habitproof-proofs;
      exit 0;
      "

volumes:
  mysql_data:
  minio_data:
```

Start the containers:
```bash
docker compose up -d
```

Verify services:
- **MySQL**: `localhost:3306` (User: `root`, Password: `root`, DB: `habitproof`)
- **MinIO Console**: [http://localhost:9001](http://localhost:9001) (User: `minioadmin`, Password: `minioadmin`)

---

### 3. Configure `application.yml`
Ensure `src/main/resources/application.yml` has the proper local configuration:

```yaml
server:
  port: 8080

spring:
  application:
    name: habitproof-backend
  datasource:
    url: jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:habitproof}?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
    username: ${DB_USER:root}
    password: ${DB_PASSWORD:root}
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false

app:
  jwt:
    secret: ${JWT_SECRET:404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970}
    expiration-ms: 86400000 # 24 Hours
  zepiris:
    base-url: ${ZEPIRIS_URL:http://localhost:8000}
    api-key: ${ZEPIRIS_API_KEY:local-dev-key}
  face:
    match-threshold: 0.75
  storage:
    endpoint: ${STORAGE_ENDPOINT:http://localhost:9000}
    access-key: ${STORAGE_ACCESS_KEY:minioadmin}
    secret-key: ${STORAGE_SECRET_KEY:minioadmin}
    bucket-name: ${STORAGE_BUCKET:habitproof-proofs}
    region: ${STORAGE_REGION:us-east-1}
```

---

### 4. Build and Run the Backend

```bash
# Clean and compile
mvn clean install

# Run the Spring Boot application
mvn spring-boot:run
```

Once started:
- **API Base URL**: `http://localhost:8080`
- **Interactive Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **Actuator Health Check**: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)

---

## 📡 Part 2: API Endpoints & Contracts

### 1. Authentication (Public)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/auth/signup` | Register new user with name, email & password |
| `POST` | `/api/v1/auth/login` | Login with email & password, returns JWT token |
| `POST` | `/api/v1/auth/google` | Authenticate or Sign Up via Google OAuth Token |

#### Google OAuth Request Sample (`POST /api/v1/auth/google`):
```json
{
  "idToken": "eyJhbGciOiJSUzI1NiIs...",
  "email": "athlete@habitproof.com",
  "name": "Alex Rivers"
}
```

### 2. Face Biometrics (Secured: `Authorization: Bearer <JWT>`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/face/enroll` | Upload reference selfie (multipart `file`) |
| `GET` | `/api/v1/face/status` | Check if biometric face profile is enrolled |

### 3. Habit Management (Secured)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/habits` | Create a new habit |
| `GET` | `/api/v1/habits` | List all user habits with streaks |
| `GET` | `/api/v1/habits/{id}` | Get habit details |
| `PUT` | `/api/v1/habits/{id}` | Update habit |
| `DELETE` | `/api/v1/habits/{id}` | Archive / delete habit |

### 4. Check-Ins & Verification (Secured)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/habits/{id}/check-ins` | Log check-in with biometric selfie (`file`) & note |
| `GET` | `/api/v1/habits/{id}/check-ins` | List past check-in proofs |
| `GET` | `/api/v1/dashboard` | Get overall completion stats, active streak & proof feed |

---

## ☁️ Part 3: Free-Tier Hosting & Deployment Guide

You can host the entire HabitProof stack for **$0 / month** using modern free tier cloud providers:

```
┌────────────────────────────────────────────────────────────────────────┐
│                        FREE TIER CLOUD STACK                           │
├───────────────────┬────────────────────────────┬───────────────────────┤
│ Layer             │ Recommended Free Provider  │ Free Tier Limits      │
├───────────────────┼────────────────────────────┼───────────────────────┤
│ 1. Frontend (UI)  │ Vercel                     │ Unlimited Bandwidth   │
│ 2. Backend (API)  │ Render / Koyeb / Railway   │ 512MB RAM, Free Web   │
│ 3. Database       │ Aiven / TiDB / Supabase    │ 5GB Storage, Free SQL │
│ 4. S3 Storage     │ Cloudflare R2 / Supabase   │ 10GB Free Storage     │
└───────────────────┴────────────────────────────┴───────────────────────┘
```

---

### Step-by-Step Production Deployment

#### Step A: Deploy Free Database (Aiven or TiDB)
1. Go to [Aiven.io](https://aiven.io) or [TiDB Cloud](https://tidbcloud.com) and create a **Free MySQL Database**.
2. Note your connection details:
   - `Host`, `Port` (usually 3306 or custom), `User`, `Password`, `Database` (`habitproof`).

#### Step B: Set Up Free S3 Object Storage (Cloudflare R2)
1. Go to [Cloudflare Dashboard](https://dash.cloudflare.com) > **R2 Object Storage**.
2. Create a bucket named `habitproof-proofs`.
3. Create API Tokens with read/write access:
   - `STORAGE_ENDPOINT`: `https://<account-id>.r2.cloudflarestorage.com`
   - `STORAGE_ACCESS_KEY`: `<R2-Access-Key-Id>`
   - `STORAGE_SECRET_KEY`: `<R2-Secret-Access-Key>`
   - `STORAGE_BUCKET`: `habitproof-proofs`

#### Step C: Deploy Backend on Render (Free Tier)
1. Push your backend repository to GitHub.
2. Go to [Render.com](https://render.com) > **New +** > **Web Service**.
3. Connect your GitHub repository (`habitproof-backend`).
4. Select **Docker** or **Java Runtime** (`mvn clean package -DskipTests`).
5. Set Environment Variables in Render Dashboard:
   - `DB_HOST` = `<your-aiven-or-tidb-host>`
   - `DB_PORT` = `3306`
   - `DB_NAME` = `habitproof`
   - `DB_USER` = `<your-db-user>`
   - `DB_PASSWORD` = `<your-db-password>`
   - `JWT_SECRET` = `a-strong-random-64-character-hex-string`
   - `STORAGE_ENDPOINT` = `https://<account-id>.r2.cloudflarestorage.com`
   - `STORAGE_ACCESS_KEY` = `<your-r2-access-key>`
   - `STORAGE_SECRET_KEY` = `<your-r2-secret-key>`
   - `STORAGE_BUCKET` = `habitproof-proofs`
6. Click **Deploy Web Service**. Your backend will be live at `https://habitproof-backend.onrender.com`.

#### Step D: Deploy Frontend on Vercel
1. Go to [Vercel.com](https://vercel.com) and import the `ui` folder.
2. Set Environment Variable:
   - `NEXT_PUBLIC_API_URL` = `https://habitproof-backend.onrender.com`
3. Click **Deploy**. Your mobile & desktop responsive app is live!

---

## 🧪 Part 4: Testing & Verification

Run automated tests:
```bash
mvn test
```

### Health Check:
```bash
curl http://localhost:8080/actuator/health
```

### Swagger Documentation:
Open `http://localhost:8080/swagger-ui.html` in your browser to test all endpoints interactively.
