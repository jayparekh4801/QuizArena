# QuizArena 🎯
### Real-time Multiplayer Quiz Platform

A backend system for real-time multiplayer quiz games. Players join rooms, answer questions simultaneously, and watch the leaderboard update live after each question — all powered by event-driven architecture and WebSocket-based real-time communication.

---

## Architecture Overview

```
                        ┌─────────────────────┐
                        │                     │
         REST/GraphQL   │    API Service       │   WebSocket
         ─────────────► │   (Spring Boot)      │ ◄──────────── Players
                        │                     │
                        └────────┬────────────┘
                                 │
                        Kafka Events
                                 │
                    ┌────────────▼────────────┐
                    │                         │
                    │    Game Service          │
                    │   (Spring Boot)          │
                    │                         │
                    └────────────┬────────────┘
                                 │
                    ┌────────────▼────────────┐
                    │                         │
                    │   Leaderboard Service    │
                    │  (Spring Boot + Redis)   │
                    │                         │
                    └─────────────────────────┘
```

---

## Services

### 1. API Service
Entry point for all client interactions. Handles room creation, player registration, and exposes a GraphQL API for querying game and player data.

**Responsibilities:**
- GraphQL API for rooms, players, and game history
- WebSocket server for real-time game communication
- Publishes game events to Kafka

**Key Endpoints:**
```graphql
# Create a new quiz room
mutation {
  createRoom(hostId: "user123", quizId: "quiz456") {
    roomId
    joinCode
    status
  }
}

# Query room details and players
query {
  room(roomId: "room789") {
    roomId
    players { id username score }
    status
    currentQuestion { text options timeLimit }
  }
}

# Query leaderboard for a room
query {
  leaderboard(roomId: "room789") {
    rank
    username
    score
  }
}
```

**WebSocket Events:**
```
# Client → Server
PLAYER_JOIN     { roomId, playerId }
SUBMIT_ANSWER   { roomId, playerId, questionId, answer }

# Server → Client
GAME_STARTED    { firstQuestion, timeLimit }
QUESTION_END    { correctAnswer, scores }
LEADERBOARD     { rankings }
GAME_OVER       { finalRankings, winner }
```

---

### 2. Game Service
Core game engine. Manages room lifecycle, question flow, answer validation, and score calculation. Listens to Kafka for player events and coordinates game state.

**Responsibilities:**
- Room and game state management
- Question sequencing and countdown timers
- Answer validation and score calculation
- Publishes score update events to Kafka

**Game Flow:**
```
Room Created → Players Join → Host Starts Game
     → Question Broadcast → Players Answer
     → Timer Expires → Answers Evaluated
     → Scores Updated → Next Question
     → Repeat → Game Over → Final Rankings
```

---

### 3. Leaderboard Service
Dedicated service for real-time leaderboard management. Uses Redis sorted sets for O(log N) rank updates and instant leaderboard reads after every question.

**Responsibilities:**
- Consumes score events from Kafka
- Updates Redis sorted sets with player scores
- Serves live leaderboard rankings to API Service
- Persists final game results to PostgreSQL

**Redis Structure:**
```
Key:   leaderboard:{roomId}
Type:  Sorted Set
Value: { member: playerId, score: totalPoints }
```

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Core language |
| Spring Boot 3 | Service framework |
| WebSockets (STOMP) | Real-time player communication |
| Apache Kafka | Event streaming between services |
| GraphQL (Netflix DGS) | Flexible client-facing API |
| Redis | Live leaderboard with sorted sets |
| PostgreSQL | Persistent storage for game history |
| Docker + Docker Compose | Local development orchestration |

---

## Kafka Topics

| Topic | Producer | Consumer | Payload |
|---|---|---|---|
| `player.joined` | API Service | Game Service | playerId, roomId |
| `answer.submitted` | API Service | Game Service | playerId, questionId, answer |
| `score.updated` | Game Service | Leaderboard Service | playerId, roomId, score |
| `game.over` | Game Service | Leaderboard Service | roomId, finalRankings |

---

## Database Schema

### PostgreSQL
```sql
-- Players
CREATE TABLE players (
  id UUID PRIMARY KEY,
  username VARCHAR(50) UNIQUE NOT NULL,
  created_at TIMESTAMP DEFAULT NOW()
);

-- Rooms
CREATE TABLE rooms (
  id UUID PRIMARY KEY,
  join_code VARCHAR(6) UNIQUE NOT NULL,
  host_id UUID REFERENCES players(id),
  status VARCHAR(20) DEFAULT 'WAITING',
  created_at TIMESTAMP DEFAULT NOW()
);

-- Game Results
CREATE TABLE game_results (
  id UUID PRIMARY KEY,
  room_id UUID REFERENCES rooms(id),
  player_id UUID REFERENCES players(id),
  final_score INT,
  final_rank INT,
  completed_at TIMESTAMP DEFAULT NOW()
);
```

---

## Getting Started

### Prerequisites
- Java 17+
- Docker + Docker Compose
- Maven

### Run Locally

```bash
# Clone the repo
git clone https://github.com/jayparekh4801/quizarena.git
cd quizarena

# Start infrastructure (Kafka, Redis, PostgreSQL)
docker-compose up -d

# Start services
cd api-service && mvn spring-boot:run &
cd game-service && mvn spring-boot:run &
cd leaderboard-service && mvn spring-boot:run &
```

### Docker Compose Services
```yaml
services:
  postgres:     port 5432
  redis:        port 6379
  zookeeper:    port 2181
  kafka:        port 9092
```

---

## Project Structure

```
quizarena/
├── api-service/
│   ├── src/main/java/
│   │   ├── controllers/      # GraphQL resolvers, WebSocket handlers
│   │   ├── kafka/            # Kafka producers
│   │   └── config/           # WebSocket, GraphQL config
│   └── pom.xml
├── game-service/
│   ├── src/main/java/
│   │   ├── engine/           # Game state machine
│   │   ├── kafka/            # Kafka consumers & producers
│   │   └── scoring/          # Score calculation logic
│   └── pom.xml
├── leaderboard-service/
│   ├── src/main/java/
│   │   ├── kafka/            # Score event consumers
│   │   ├── redis/            # Sorted set operations
│   │   └── repository/       # PostgreSQL persistence
│   └── pom.xml
├── docker-compose.yml
└── README.md
```

---

## Key Design Decisions

**Why Kafka over REST for inter-service communication?**
Game events (answers, score updates) are high-frequency and need to be processed reliably even under load. Kafka decouples services and guarantees event delivery without blocking the game flow.

**Why Redis sorted sets for leaderboard?**
Redis sorted sets provide O(log N) inserts and O(1) rank lookups. After every question, thousands of scores can be updated and the full leaderboard served instantly — a database query would be too slow for real-time gameplay.

**Why GraphQL over REST for the client API?**
Clients need flexible queries — a spectator needs different data than a player, and a host needs different data than both. GraphQL lets each client request exactly what it needs without over-fetching.

---

## Author
Jaykumar Parekh — [LinkedIn](https://linkedin.com/in/jaykumar-parekh-a2a5b81a4/) | [GitHub](https://github.com/jayparekh4801)