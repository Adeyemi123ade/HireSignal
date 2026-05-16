# HireSignal Backend

HireSignal is a next-generation, trust-focused assessment engine and talent discovery platform. It leverages AI to evaluate candidate competency while ensuring high integrity through advanced anti-cheat monitoring and identity verification.

## 🚀 Key Modules

- **Auth System**: Multi-role (Candidate, Recruiter, Admin) JWT-based authentication with OAuth2 support.
- **Candidate Onboarding**: Identity verification, profile completion, and portfolio management.
- **Assessment Engine**: AI-ready questions, anti-cheat monitoring, and video response support.
- **Intelligence Layer**: Composite trust scoring and AI-driven competency reporting.
- **Talent Passport**: Shareable public profiles with verified certificates.
- **Recruiter System**: Job management, hiring pipelines, and talent discovery engine.
- **Admin System**: Platform moderation, fraud monitoring, and activity auditing.

## 🛠 Tech Stack

- **Framework**: Spring Boot 3.2+ (Java 17)
- **Database**: PostgreSQL with PostGIS and JSONB support
- **Migration**: Flyway
- **Security**: Spring Security + JWT
- **AI Integration**: Structured LLM orchestration (shell)
- **File Storage**: Cloudinary (Video & Images)
- **API Docs**: Swagger / OpenAPI 3.0

## 🚦 Getting Started

### Prerequisites
- JDK 17
- Docker & Docker Compose
- Maven

### Environment Setup
Create a `.env` file or set environment variables:
```env
DB_URL=jdbc:postgresql://localhost:5432/hiresignal
DB_USERNAME=postgres
DB_PASSWORD=password
JWT_SECRET=your_super_secret_key
CLOUDINARY_URL=your_cloudinary_url
```

### Running Locally
```bash
mvn spring-boot:run
```

### Running with Docker
```bash
docker-compose up --build
```

## 🧪 Testing

The project uses JUnit 5 and Testcontainers for integration testing.

```bash
mvn test
```

## 📖 API Documentation

Once the application is running, access the Swagger UI at:
`http://localhost:8080/swagger-ui.html`

## 🛡 Security & Integrity

HireSignal implements several layers of trust:
1. **Identity Verification**: Government ID and Face matching.
2. **Session Integrity**: Real-time tracking of browser behavior (tab switches, devtools) during assessments.
3. **Fraud Signals**: Automated red-flagging of suspicious behavior.
4. **Audit Logs**: Every administrative action is recorded.

---
© 2026 HireSignal. Trust-First Talent Acquisition.
