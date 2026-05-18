# Distributed Tic Tac Toe

**The solution is probably more complex than this app strictly requires, but I preferred to structure it in a scalable way since I wasn't entirely sure which aspects of the implementation were being evaluated.**

Three-component microservices assignment: two Spring Boot services + React UI.

## Services

| Service | Port | Description |
|---|---|---|
| api-gateway | 8080 | Single entry point for UI and external clients |
| game-engine-service | internal 8081 | Core game logic, board state, move validation |
| game-session-service | internal 8082 | Session management, automated move simulation |
| ui | 3000 | React frontend |

## Running

### Manual Run
#### Game Engine Service
```bash
cd game-engine-service
./gradlew :game-engine-application:bootRun
```

#### Game Session Service
```bash
cd game-session-service
./gradlew :game-session-application:bootRun
```

#### API Gateway
```bash
cd api-gateway
./gradlew bootRun
```

#### UI
```bash
cd ui
npm install
npm run dev
```

Open http://localhost:3000, click **Start Simulation**.

### Docker Compose
```bash
docker compose up --build
```

Open http://localhost:3000.

## Key API Endpoints

**API Gateway (port 8080)**
- `POST /api/sessions` - create a game session
- `GET /api/sessions/{sessionId}` - get session details with move history
- `POST /api/sessions/{sessionId}/simulate` - run automated simulation
- `GET /api/sessions/{sessionId}/events` - receive live session updates via SSE
- `GET /api/games/{gameId}` - get game state from the engine

**Game Engine (port 8081)**
- `POST /games` - create a game; optional query param `gameId` allows the caller to provide the id
- `GET /games/{gameId}` - get board state
- `POST /games/{gameId}/move` - make a move `{ cell, position }`

**Game Session (port 8082)**
- `POST /sessions` - create a session (also initialises game in engine)
- `GET /sessions` - list sessions
- `GET /sessions/{sessionId}` - get session details with move history
- `POST /sessions/{sessionId}/simulate` - start automated simulation
- `GET /sessions/{sessionId}/events` - receive live session updates via SSE

## Testing

```bash
cd game-engine-service
./gradlew test

cd ../game-session-service
./gradlew test

cd ../api-gateway
./gradlew test bootJar

cd ../ui
npm run build
```

## E2E Tests

The separate `e2e-tests` project starts the backend stack itself with `docker compose` and then runs the HTTP e2e flow against `http://localhost:18080`.

```bash
cd e2e-tests
../game-session-service/gradlew.bat test
```
