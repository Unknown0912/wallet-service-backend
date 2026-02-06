# Wallet Service Backend

A Spring Boot + MySQL backend implementing a simple wallet system with:
- Spend (user → system)
- Bonus (system → user)
- Topup (external → user, modeled as system → user)
- Balance query
- Idempotency via `idempotencyKey`
- Dockerized app + database + automatic schema + seed initialization
- 
## Live Demo (Railway)
Base URL:
- https://wallet-service-backend-production-4b30.up.railway.app

Quick checks:
- `GET /wallets/ping`
- `GET /wallets/balance?userId=2&asset=Gold%20Coins`

---

## Tech Stack
- Java 17
- Spring Boot (Web + Validation + Data JPA)
- MySQL 8
- Docker + Docker Compose

---------
##apis
GET /wallets/balance?userId={id}&asset={assetName}
POST /wallets/spend
Example body : {
  "userId": 2,
  "asset": "Gold Coins",
  "amount": 10,
  "idempotencyKey": "spend-001"
}
curl -X POST http://localhost:8080/wallets/spend \
  -H "Content-Type: application/json" \
  -d '{"userId":2,"asset":"Gold Coins","amount":10,"idempotencyKey":"spend-001"}'

POST /wallets/bonus
 Example body : {
  "userId": 2,
  "asset": "Gold Coins",
  "amount": 25,
  "idempotencyKey": "bonus-001"
}
curl -X POST http://localhost:8080/wallets/bonus \
  -H "Content-Type: application/json" \
  -d '{"userId":2,"asset":"Gold Coins","amount":25,"idempotencyKey":"bonus-001"}'


POST /wallets/topup
 Example body : {
  "userId": 2,
  "asset": "Gold Coins",
  "amount": 50,
  "idempotencyKey": "topup-001"
}
curl -X POST http://localhost:8080/wallets/topup \
  -H "Content-Type: application/json" \
  -d '{"userId":2,"asset":"Gold Coins","amount":50,"idempotencyKey":"topup-001"}'

--------------------
## Project Structure
src/main/java/com/dinoventures/WalletService
├── WalletServiceApplication.java
├── controller/
├── service/
├── repository/
├── model/
├── dto/
├── enums/
└── exception/

docker/
db/
init/
schema.sql
seed.sql

Dockerfile
docker-compose.yml

## Quickstart (Docker)
bash
docker compose up --build
App: http://localhost:8080

Ping: http://localhost:8080/wallets/ping

### 2) Docker reset instructions
md
### Reset DB (re-run schema + seed)
bash
docker compose down -v
docker compose up --build
## Quickstart (local)
1) Create DB: `CREATE DATABASE wallet_service;`
2) Run `docker/db/init/00_schema.sql` then `01_seed.sql`
3) Start: `.\mvnw.cmd spring-boot:run
