# Real-Time Collaborative Code Editor

A full-stack collaborative coding platform where multiple users can edit code together in real time, run it in a sandboxed environment, and manage shared workspaces — similar to a self-hosted CodeSandbox or Replit.

## Tech Stack

| Layer | Technologies |
|---|---|
| Frontend | React 18, TypeScript, Vite, Monaco Editor, Redux Toolkit, STOMP/SockJS |
| Backend | Java 21, Spring Boot 3.2.5, Spring WebSocket (STOMP), Spring Security + OAuth2 |
| Database | PostgreSQL 16, Redis 7 (pub/sub & session cache) |
| Storage | MinIO (file/snapshot object storage) |
| Infra | Docker Compose, Nginx, Kubernetes, Prometheus + Grafana |
| CI/CD | GitHub Actions |

## Features

- **Real-time collaborative editing** — multiple cursors, live code sync via WebSocket (STOMP over SockJS)
- **Code execution sandbox** — run code directly in the browser with output streamed back
- **Room management** — create/join rooms, manage files with a tree view
- **Snapshots** — save and restore code state at any point
- **Presence bar** — see who is currently in the room
- **GitHub OAuth login** — authenticate with your GitHub account
- **Multi-language support** — Monaco Editor with language selector
- **Monitoring** — Prometheus metrics + Grafana dashboards

## Project Structure

```
.
├── backend/          # Spring Boot application
│   ├── src/
│   └── Dockerfile
├── frontend/         # React + Vite application
│   ├── src/
│   │   ├── components/
│   │   │   ├── auth/     # Login, OAuth callback, protected routes
│   │   │   ├── editor/   # Monaco editor, language selector, run button, output panel
│   │   │   ├── layout/   # Navbar
│   │   │   └── room/     # Room list, room page, file tree, presence, snapshots
│   │   ├── hooks/
│   │   ├── services/
│   │   ├── store/
│   │   └── types/
│   └── Dockerfile
├── infra/
│   ├── docker/       # Nginx config, DB init SQL
│   ├── k8s/          # Kubernetes manifests
│   └── monitoring/   # Prometheus + Grafana config
├── scripts/          # Dev start/stop helpers
└── docker-compose.yml
```

## Getting Started

### Prerequisites

- Docker & Docker Compose
- Node.js 20+ (for local frontend dev)
- Java 21 + Maven (for local backend dev)

### Run with Docker Compose

1. Clone the repository:
   ```bash
   git clone https://github.com/likhithnagaraj79/Real-Time-Collaborative-Code-Editor.git
   cd Real-Time-Collaborative-Code-Editor
   ```

2. Set required environment variables (copy and edit):
   ```bash
   export GITHUB_CLIENT_ID=your_github_oauth_app_client_id
   export GITHUB_CLIENT_SECRET=your_github_oauth_app_client_secret
   export JWT_SECRET=your-256-bit-secret-key
   ```

3. Start all services:
   ```bash
   docker-compose up --build
   ```

| Service | URL |
|---|---|
| Frontend | http://localhost:3000 |
| Backend API | http://localhost:8080 |
| MinIO Console | http://localhost:9001 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3001 (admin/admin) |

### Local Development

**Backend:**
```bash
cd backend
mvn spring-boot:run
```

**Frontend:**
```bash
cd frontend
npm install
npm run dev
```

Or use the helper scripts:
```bash
./scripts/dev-start.sh   # start infra (postgres, redis, minio)
./scripts/dev-stop.sh    # stop infra
```

## GitHub OAuth Setup

1. Go to GitHub → Settings → Developer settings → OAuth Apps → New OAuth App
2. Set **Authorization callback URL** to `http://localhost:8080/login/oauth2/code/github`
3. Copy the Client ID and Client Secret into the env vars above

## CI/CD

GitHub Actions runs on every push to `main` / `develop`:
- **Backend tests** — Maven test suite against a real PostgreSQL instance
- **Frontend tests** — Vitest + TypeScript type check + Vite build
- **Docker build & push** — builds and pushes images to Docker Hub (on `main` only)

Requires `DOCKER_USERNAME` and `DOCKER_PASSWORD` secrets in the GitHub repository settings.

## Environment Variables

| Variable | Description | Default |
|---|---|---|
| `GITHUB_CLIENT_ID` | GitHub OAuth App client ID | — |
| `GITHUB_CLIENT_SECRET` | GitHub OAuth App client secret | — |
| `JWT_SECRET` | JWT signing secret (min 256 bits) | dev default |
| `DB_USERNAME` | PostgreSQL username | `collabcode` |
| `DB_PASSWORD` | PostgreSQL password | `collabcode` |
| `REDIS_HOST` | Redis hostname | `redis` |
| `MINIO_ENDPOINT` | MinIO endpoint URL | `http://minio:9000` |

## License

MIT
