# SmartDispatch

AI-assisted dispatch backend for EV deliveries. It assigns the nearest rider with enough battery to an order, tracks the delivery, and answers order-status questions in natural language.

## Features
- Rider and order management through REST APIs
- Nearest-rider assignment (Haversine distance, minimum 20% battery)
- Concurrency-safe assignment using transactions and row locks
- Order lifecycle with validated state transitions
- LLM assistant with tool calling for order status, pending orders and rider availability (Spring AI + Groq)
- Input validation and RFC 7807 error responses

## Tech Stack
Java 17, Spring Boot 3, Spring Data JPA, PostgreSQL, Spring AI, Groq, JUnit 5, H2 (tests), Docker Compose

## Architecture
```mermaid
flowchart LR
    C[Client] --> API[REST Controllers]
    API --> S[DispatchService]
    S --> DB[(PostgreSQL)]
    C --> A[Assistant API]
    A --> LLM[Groq LLM]
    LLM -->|tool call| T[OrderTools]
    T --> DB
```

## Order Lifecycle
```mermaid
stateDiagram-v2
    [*] --> CREATED
    CREATED --> ASSIGNED: assign
    CREATED --> CANCELLED
    ASSIGNED --> PICKED_UP
    ASSIGNED --> CANCELLED
    PICKED_UP --> DELIVERED
```

## Getting Started
Requirements: JDK 17+, Maven 3.9+, Docker. A free Groq API key is needed only for the assistant.

```bash
docker compose up -d
mvn spring-boot:run
```

For the assistant, create a key at console.groq.com and set it as the `GROQ_API_KEY` environment variable. Never commit the key.

To use a hosted database instead of Docker, set `DB_URL` (JDBC format), `DB_USER` and `DB_PASSWORD`.

## API
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/riders` | Add a rider |
| GET | `/api/riders` | List riders |
| POST | `/api/orders` | Create an order |
| GET | `/api/orders/{id}` | Get an order |
| POST | `/api/orders/{id}/assign` | Assign the nearest rider |
| PATCH | `/api/orders/{id}/status` | Change order status |
| POST | `/api/assistant` | Ask about an order |

Sample requests are in [`requests.http`](requests.http).

## Design Decisions
**Preventing double assignment.** The order row and the candidate rider rows are locked (`SELECT ... FOR UPDATE`) inside one transaction. A second request waits for the first to commit, so it sees the rider as busy.

**Trade-off.** Locking all available riders serialises assignments. This is simple and correct at small scale; `FOR UPDATE SKIP LOCKED` on a geo-filtered subset would improve throughput.

**Safe AI access.** The model can only call read-only tools, so it cannot change any data.

## Testing
```bash
mvn test
```
`DispatchConcurrencyTest` fires 10 parallel assignments at 3 riders and checks that no rider gets two orders.

## Roadmap
- [ ] Authentication and roles
- [ ] Geo-indexed rider search
- [ ] Flyway migrations
- [ ] Swagger/OpenAPI docs
- [ ] Dockerfile and CI pipeline
