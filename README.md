# HabitProof Backend

HabitProof is an MVP habit accountability monolith built with Spring Boot 3 and Java 21, integrating with the external ZepIris face verification platform via Docker.

## Tech Stack
* **Java 21**
* **Spring Boot 3.3.0**
* **Spring Security & JWT**
* **MySQL 8** (Local or Dev)
* **Flyway** for Database Migrations
* **MinIO** for Local Object Storage (S3-compatible)
* **ZepIris API** for Face Enrollment & Verification

---

## Getting Started

### Prerequisites
1. **Java 21 JDK** installed
2. **Maven 3.9+** installed
3. **MySQL 8** service running locally
4. **Docker Desktop** installed and running

---

### Step 1: Set Up MySQL Database
Run the following SQL commands on your local MySQL server to initialize the database:
```sql
CREATE DATABASE habitproof;
-- The application connects using root/root by default. If using another user, update application.yml.
```

---

### Step 2: Set Up ZepIris & MinIO Services via Docker Compose
Clone the ZepIris repository and run the Docker Compose setup:
```bash
git clone <zepiris-public-repo-url> zepiris
cd zepiris
cp .env.example .env
docker compose up -d
```
Verify the services are running correctly:
```bash
# ZepIris API health check
curl http://localhost:8000/healthz

# MinIO Web Console check (Port 9002 is MinIO console/API mapping)
curl http://localhost:9002
```

---

### Step 3: Configure the Application
Open `src/main/resources/application.yml` and review configurations. You can customize the credentials, token expiry, match threshold, and file upload sizes:

* **JWT Secret Key**: `app.jwt.secret`
* **ZepIris Endpoint**: `app.zepiris.base-url` (defaults to `http://localhost:8000`)
* **Match Threshold**: `app.face.match-threshold` (defaults to `0.75`)
* **Storage Configuration**: Configure MinIO bucket and credentials.

---

### Step 4: Run the Backend Monolith
Build and run the application using Maven:
```bash
mvn clean install
mvn spring-boot:run
```

Once the application starts:
* **Base URL**: `http://localhost:8080`
* **Swagger/OpenAPI Documentation**: `http://localhost:8080/swagger-ui.html`
* **Actuator Health Endpoint**: `http://localhost:8080/actuator/health`

---

## API Contract Summary

### 1. Authentication (Public)
* `POST /api/v1/auth/signup` - Register a new account.
* `POST /api/v1/auth/login` - Authenticate and retrieve JWT token.

### 2. User & Face Enrollment (Secured)
* `GET /api/v1/users/me` - Fetch profile of the logged-in user.
* `POST /api/v1/face/enroll` - Enroll the user's face using a high-quality selfie (calls ZepIris).
* `GET /api/v1/face/status` - Retrieve enrollment status.

### 3. Habit Management (Secured)
* `POST /api/v1/habits` - Create a new habit.
* `GET /api/v1/habits` - List all active habits.
* `GET /api/v1/habits/{habitId}` - Retrieve detailed info for a habit.
* `PUT /api/v1/habits/{habitId}` - Update habit properties.
* `DELETE /api/v1/habits/{habitId}` - Soft delete a habit.

### 4. Check-ins & Streaks (Secured)
* `POST /api/v1/habits/{habitId}/check-ins` - Log today's check-in with selfie/proof (runs ZepIris comparison).
* `GET /api/v1/habits/{habitId}/check-ins` - List all past check-ins for the habit.
* `GET /api/v1/habits/{habitId}/timeline` - Fetch date-wise completion history and current streaks.
* `GET /api/v1/dashboard` - Get overall accountability metrics summary.

---

## Running Unit Tests
To run the automated test suite verifying the streak logic and validation rules:
```bash
mvn test
```
