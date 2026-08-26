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
| **Biometric AI** | [ZepIris](https://github.com/zepto-labs/zepiris) (InsightFace / ArcFace) | Facial Landmark Extraction & Verification |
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

  # 4. ZepIris Face Biometric AI Service
  zepiris:
    image: zeptolabs/zepiris:latest
    container_name: habitproof-zepiris
    restart: always
    ports:
      - "8000:8000"
    environment:
      - PORT=8000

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
- **ZepIris API**: [http://localhost:8000/docs](http://localhost:8000/docs) (OpenAPI / Health check: `http://localhost:8000/healthz`)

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
    timeout-seconds: 15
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

## 🤖 Part 3: Free-Tier Hosting for ZepIris AI Face Service

ZepIris ([github.com/zepto-labs/zepiris](https://github.com/zepto-labs/zepiris)) is an open-source face recognition and vector search service using InsightFace and ONNX Runtime.

Here are the best **100% Free Tier options** to host ZepIris in production:

### 🌟 Option 1: Hugging Face Spaces (Recommended — 16GB RAM Free)
Hugging Face offers free Docker Spaces with **2 vCPUs and 16 GB RAM**, which is ideal for running AI / ONNX inference models without memory limits.

1. Create a free account on [HuggingFace.co](https://huggingface.co).
2. Click **"New Space"** (`https://huggingface.co/new-space`).
3. Set:
   - **Space Name**: `habitproof-zepiris`
   - **Space SDK**: `Docker` > **Blank**
   - **Hardware**: `CPU basic • 2 vCPU • 16 GB RAM` (**Free**)
4. Clone your Space repository locally:
   ```bash
   git clone https://huggingface.co/spaces/<your-username>/habitproof-zepiris
   cd habitproof-zepiris
   ```
5. Clone or copy the Dockerfile from [zepto-labs/zepiris](https://github.com/zepto-labs/zepiris):
   ```dockerfile
   FROM zeptolabs/zepiris:latest
   EXPOSE 7860
   ENV PORT=7860
   CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "7860"]
   ```
6. Commit and push:
   ```bash
   git add .
   git commit -m "Deploy ZepIris"
   git push
   ```
7. Your free ZepIris endpoint will be:
   `https://<your-username>-habitproof-zepiris.hf.space`
8. In your Spring Boot backend, set:
   ```env
   ZEPIRIS_URL=https://<your-username>-habitproof-zepiris.hf.space
   ```

---

### 🚀 Option 2: Koyeb (Free Nano Instance)
[Koyeb.com](https://www.koyeb.com) provides a free 512MB Docker instance:

1. Create an account on Koyeb.
2. Click **"Create App"** > Select **Docker**.
3. Image: `zeptolabs/zepiris:latest` (or your GitHub fork of `zepto-labs/zepiris`).
4. Set Port to `8000`.
5. Deploy. You will receive a public URL: `https://<app-name>.koyeb.app`.

---

### ☁️ Option 3: Google Cloud Run (Free Tier — 2M Requests/Mo)
Google Cloud Run includes a generous free tier (2 million requests/month and 360,000 GB-seconds):

1. Install Google Cloud SDK (`gcloud`).
2. Run:
   ```bash
   gcloud auth login
   gcloud config set project <your-gcp-project-id>
   gcloud run deploy zepiris \
     --image=zeptolabs/zepiris:latest \
     --platform=managed \
     --region=us-central1 \
     --allow-unauthenticated \
     --port=8000 \
     --memory=2Gi
   ```
3. Cloud Run will output your live URL: `https://zepiris-xyz-uc.a.run.app`.

---

## ☁️ Part 4: Complete Free-Tier Production Stack ($0/month)

```
┌────────────────────────────────────────────────────────────────────────┐
│                        FREE TIER CLOUD STACK                           │
├───────────────────┬────────────────────────────┬───────────────────────┤
│ Layer             │ Recommended Free Provider  │ Free Tier Limits      │
├───────────────────┼────────────────────────────┼───────────────────────┤
│ 1. Frontend (UI)  │ Vercel                     │ Unlimited Bandwidth   │
│ 2. Backend (API)  │ Render / Koyeb / Railway   │ 512MB RAM, Free Web   │
│ 3. Face AI Engine │ Hugging Face Spaces        │ 16GB RAM, 2 vCPU Free │
│ 4. Database       │ Aiven / TiDB / Supabase    │ 5GB Storage, Free SQL │
│ 5. S3 Storage     │ Cloudflare R2 / Supabase   │ 10GB Free Storage     │
└───────────────────┴────────────────────────────┴───────────────────────┘
```

---

### Step-by-Step Production Deployment

#### Step A: Deploy Free Database (Aiven or TiDB)
1. Go to [Aiven.io](https://aiven.io) or [TiDB Cloud](https://tidbcloud.com) and create a **Free MySQL Database**.
2. Note your connection details: `Host`, `Port` (3306), `User`, `Password`, `Database` (`habitproof`).

#### Step B: Set Up Free S3 Object Storage (Cloudflare R2)
1. Go to [Cloudflare Dashboard](https://dash.cloudflare.com) > **R2 Object Storage**.
2. Create a bucket named `habitproof-proofs`.
3. Create API Tokens with read/write access:
   - `STORAGE_ENDPOINT`: `https://<account-id>.r2.cloudflarestorage.com`
   - `STORAGE_ACCESS_KEY`: `<R2-Access-Key-Id>`
   - `STORAGE_SECRET_KEY`: `<R2-Secret-Access-Key>`
   - `STORAGE_BUCKET`: `habitproof-proofs`

#### Step C: Deploy ZepIris AI (Hugging Face Spaces)
Deploy ZepIris as detailed in [Part 3](#-part-3-free-tier-hosting-for-zepiris-ai-face-service) and copy the Space URL.

#### Step D: Deploy Backend on Render (Free Tier)
1. Push `habitproof-backend` to GitHub.
2. Go to [Render.com](https://render.com) > **New +** > **Web Service**.
3. Connect your GitHub repository.
4. Set Environment Variables:
   - `DB_HOST` = `<your-aiven-or-tidb-host>`
   - `DB_PORT` = `3306`
   - `DB_NAME` = `habitproof`
   - `DB_USER` = `<your-db-user>`
   - `DB_PASSWORD` = `<your-db-password>`
   - `JWT_SECRET` = `a-strong-random-64-character-hex-string`
   - `ZEPIRIS_URL` = `https://<your-username>-habitproof-zepiris.hf.space`
   - `STORAGE_ENDPOINT` = `https://<account-id>.r2.cloudflarestorage.com`
   - `STORAGE_ACCESS_KEY` = `<your-r2-access-key>`
   - `STORAGE_SECRET_KEY` = `<your-r2-secret-key>`
   - `STORAGE_BUCKET` = `habitproof-proofs`
5. Click **Deploy Web Service**. Your backend will be live at `https://habitproof-backend.onrender.com`.

#### Step E: Deploy Frontend on Vercel
1. Go to [Vercel.com](https://vercel.com) and import the `ui` folder.
2. Set Environment Variable:
   - `NEXT_PUBLIC_API_URL` = `https://habitproof-backend.onrender.com`
3. Click **Deploy**. Your mobile & desktop responsive app is live!

---

## 🧪 Part 5: Testing & Verification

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
