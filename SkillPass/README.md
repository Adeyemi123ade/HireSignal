# HireSignal

HireSignal is a modern AI-powered trust intelligence hiring platform built to verify professional competency and improve recruiter confidence in hiring decisions.

## Project Structure

The project is organized into a monorepo-style structure:

- `server/`: The backend service built with Java 21, Spring Boot 3.3+, and Maven.
- `frontend/`: The client application built with Next.js 15, TypeScript, and Tailwind CSS.
- `docs/`: Project documentation, specifications, and design assets.
- `docker-compose.yml`: Root orchestration for local development including databases (PostgreSQL, Redis) and services.

## Getting Started

### Prerequisites

- Docker and Docker Compose
- Java 21 (for local server development)
- Node.js 18+ (for local frontend development)

### Environment Setup

1. Copy `.env.example` to `.env`:
   ```bash
   cp .env.example .env
   ```
2. Fill in the required environment variables in `.env`.

### Running with Docker

To start the entire stack (PostgreSQL, Redis, Server, and Frontend):
```bash
docker-compose up --build
```

To run only the infrastructure (databases):
```bash
docker-compose up postgres redis
```

### Manual Development

#### Server
```bash
cd server
./mvnw spring-boot:run
```

#### Frontend
```bash
cd frontend
npm install
npm run dev
```

## Documentation

Detailed specifications and design guides can be found in the `docs/` directory.
