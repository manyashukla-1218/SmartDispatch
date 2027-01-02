# SmartDispatch

![SmartDispatch](docs/cover.png)

AI-assisted dispatch backend for EV deliveries. It assigns the nearest rider with enough battery to an order, tracks the delivery, and answers order questions in natural language.

## Features
- **Smart assignment:** nearest available rider (Haversine distance) with at least 20% battery
- **Concurrency safe:** transactions and row locks stop a rider from getting two orders
- **Order tracking:** validated lifecycle from creation to delivery
- **AI assistant:** order status, pending orders and rider availability through LLM tool calling
- **Clean APIs:** input validation and standard error responses

- **Secure:** JWT login with Admin and Dispatcher roles
- **CI:** GitHub Actions runs tests and builds the Docker image

- **Auto-retry:** waiting orders are assigned as soon as a rider is free
- **Versioned schema:** Flyway migrations

## Tech Stack
Java 17 · Spring Boot 3 · Spring Data JPA · PostgreSQL · Spring AI · Groq · JUnit 5 · Docker

## Architecture
```mermaid
flowchart LR
    C[Client] --> API[REST API]
    API --> S[Dispatch Service]
    S --> DB[(PostgreSQL)]
    C --> A[Assistant API]
    A --> LLM[Groq LLM]
    LLM -->|read-only tool call| T[Order Tools]
    T --> DB
```

## Order Lifecycle
```mermaid
stateDiagram-v2
    [*] --> CREATED
    CREATED --> ASSIGNED
    CREATED --> CANCELLED
    ASSIGNED --> PICKED_UP
    ASSIGNED --> CANCELLED
    PICKED_UP --> DELIVERED
```

## Quick Start
You need Docker and a free [Groq API key](https://console.groq.com) (only for the assistant). Commands are for PowerShell.

```powershell
docker compose up -d
$env:GROQ_API_KEY="your_key"
docker run --rm -it -p 8081:8080 -v "${PWD}:/app" -v m2:/root/.m2 -w /app --network smartdispatch_default -e DB_URL=jdbc:postgresql://db:5432/smartdispatch -e GROQ_API_KEY=$env:GROQ_API_KEY -e JWT_SECRET="replace-with-32-or-more-characters" -e ADMIN_PASSWORD="choose-a-password" maven:3.9-eclipse-temurin-17 mvn spring-boot:run
```

The API runs at `http://localhost:8081`.

## API
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/riders` | Add a rider |
| GET | `/api/riders` | List riders |
| POST | `/api/orders` | Create an order |
| GET | `/api/orders/{id}` | Get an order |
| POST | `/api/orders/{id}/assign` | Assign the nearest rider |
| PATCH | `/api/orders/{id}/status` | Update order status |
| POST | `/api/assistant` | Ask the assistant |

Sample requests are in [`requests.http`](requests.http) (change the port to 8081 for the Docker setup).

## How Double Assignment Is Prevented
The order and the available riders are locked (`SELECT ... FOR UPDATE`) inside one transaction. A second request waits for the first to commit, so it sees that rider as busy.

