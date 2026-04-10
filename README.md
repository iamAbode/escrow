# Escrow Service

## Project Overview
Escrow Service is a Spring Boot 3 (Java 21) backend for managing escrow-based e-commerce transactions.
It supports full escrow state transitions, disputes/refunds, and an AI-powered customer support module with OpenAI Responses API + deterministic fallback.

## Architecture Summary
- **API Layer**: REST controllers under `controller`
- **Service Layer**: business orchestration + state transition guards under `service` and `service/impl`
- **Persistence Layer**: JPA entities + repositories (`entity`, `repository`)
- **Workflow and Rules**:
  - strict escrow transitions
  - dispute and refund policies
  - support escalation policies
- **AI Support Module**:
  - `OpenAiResponsesSupportService` (OpenAI Responses API)
  - `RuleBasedSupportService` (DB-backed deterministic fallback)
  - conversation memory + context assembly + escalation ticket creation
- **DB Migration**: Flyway scripts in `src/main/resources/db/migration`

## Setup Instructions
### Prerequisites
- Java 21+
- Docker + Docker Compose (recommended)

### Local Run (without Docker)
1. No external database required (embedded H2 is used by default)
2. Configure environment variables (see below)
3. Run:
   ```bash
   ./mvnw spring-boot:run
   ```

## Docker Instructions
Run the app container (H2 embedded in app):
```bash
docker-compose up --build
```

Stop:
```bash
docker-compose down
```

## Environment Variables
- `OPENAI_API_KEY` (optional)
- `OPENAI_MODEL` (default: `gpt-4o-mini`)
- `APP_AI_PROVIDER` (`OPENAI` or `NONE`, default: `NONE`)

## OpenAI vs Fallback Behavior
- If `APP_AI_PROVIDER=OPENAI` **and** `OPENAI_API_KEY` is set:
  - support replies are generated via OpenAI Responses API.
- Otherwise:
  - system automatically uses rule-based support logic.
- In both modes:
  - support uses DB context first (order, transactions, disputes, history)
  - escalation policy can create human support tickets.

## How to Run Locally
```bash
cp .env.example .env
./mvnw clean spring-boot:run
```

Swagger UI:
- `http://localhost:8080/swagger-ui.html`

API docs:
- `http://localhost:8080/api-docs`

## Testing Instructions
Run all tests:
```bash
./mvnw test
```

Run integration tests only:
```bash
./mvnw -Dtest=EscrowFlowIntegrationTest test
```

## Sample curl Commands

### 1) Create order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "buyerId":"11111111-1111-1111-1111-111111111111",
    "sellerId":"22222222-2222-2222-2222-222222222222",
    "itemName":"MacBook Pro",
    "itemDescription":"16-inch",
    "amount":1500.00
  }'
```

### 2) Generate payment link
```bash
curl -X POST http://localhost:8080/api/payments/{orderId}/link
```

### 3) Fund escrow
```bash
curl -X POST http://localhost:8080/api/payments/{orderId}/fund \
  -H "Content-Type: application/json" \
  -d '{"externalReference":"PAY-123"}'
```

### 4) Ship order
```bash
curl -X POST http://localhost:8080/api/shipments/{orderId}/ship \
  -H "Content-Type: application/json" \
  -d '{"carrier":"DHL","trackingNumber":"TRK-001"}'
```

### 5) Confirm delivery
```bash
curl -X POST http://localhost:8080/api/delivery/{orderId}/confirm \
  -H "Content-Type: application/json" \
  -d '{"buyerConfirmed":true}'
```

### 6) Release funds
```bash
curl -X POST http://localhost:8080/api/delivery/{orderId}/release \
  -H "Content-Type: application/json" \
  -d '{"externalReference":"REL-123"}'
```

### 7) Raise dispute
```bash
curl -X POST http://localhost:8080/api/disputes/{orderId}/raise \
  -H "Content-Type: application/json" \
  -d '{"reason":"Item not as described"}'
```

### 8) Start support session
```bash
curl -X POST http://localhost:8080/api/support/sessions \
  -H "Content-Type: application/json" \
  -d '{
    "userId":"11111111-1111-1111-1111-111111111111",
    "orderId":"{orderId}"
  }'
```

### 9) Send support message
```bash
curl -X POST http://localhost:8080/api/support/sessions/{sessionId}/messages \
  -H "Content-Type: application/json" \
  -d '{"message":"where is my order"}'
```

