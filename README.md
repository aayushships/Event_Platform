# Event Platform

A full-stack event ticketing platform built with **Spring Boot**, **React (TypeScript)**, **PostgreSQL**, **Keycloak**, and **RabbitMQ**. The backend focuses on safe concurrent ticket booking, reliable asynchronous email notifications, QR code generation, and transaction-safe event publishing.

---

## Key Engineering Highlights

* **Overselling Prevention (Pessimistic Locking):** Ticket purchases run inside a `@Transactional` boundary and acquire a database row lock (`findByIdWithLock`) on the ticket type before checking availability and creating a ticket.
* **Dual-Write Prevention (`AFTER_COMMIT`):** Instead of sending RabbitMQ messages directly inside the database transaction, `TicketTypeServiceImpl` publishes an in-memory `TicketPurchasedEvent` via Spring's `ApplicationEventPublisher`. `TicketEventPublisher` listens with `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` so the message is published to RabbitMQ only after PostgreSQL commits the transaction.
* **Asynchronous Email Notifications:** Decouples ticket confirmation emails from the HTTP booking request using RabbitMQ (`RabbitTemplate` + `TicketNotificationConsumer`) with **Mailpit** for local email inspection.
* **QR Code Generation:** Generates a QR code tied to each newly purchased ticket (`QrCodeServiceImpl`) with status `PURCHASED`.
* **Authentication & Authorization:** Integrates with **Keycloak** (OAuth2 / JWT) to secure API access across the frontend and backend.
* **Unit Testing:** Covers core booking behavior and sold-out boundary handling using JUnit 5 and Mockito.

---

## Ticket Purchase Flow

```text
React Frontend / Postman
  │
  ▼
TicketTypeServiceImpl.purchaseTicket()   [@Transactional]
  ├─ 1. Lock TicketType row in PostgreSQL (findByIdWithLock)
  ├─ 2. Check sold count + 1 <= totalAvailable
  │      └─ if exceeded → throw TicketSoldOutException (nothing saved/published)
  ├─ 3. Save Ticket with status PURCHASED
  ├─ 4. Generate QR code (QrCodeServiceImpl) & save updated Ticket
  └─ 5. Publish TicketPurchasedEvent via ApplicationEventPublisher [in-memory]
  │
  ▼  (PostgreSQL transaction COMMITS)
TicketEventPublisher  [@TransactionalEventListener(phase = AFTER_COMMIT)]
  └─ Sends event to RabbitMQ (RabbitTemplate)
       └─ TicketNotificationConsumer sends confirmation email → Mailpit
```

> If PostgreSQL fails or rolls back before committing, Spring discards the `TicketPurchasedEvent`—no message is sent to RabbitMQ and no confirmation email is triggered.

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java, Spring Boot, Spring Data JPA, Maven (`mvnw`) |
| **Database** | PostgreSQL |
| **Messaging & Email** | RabbitMQ, Mailpit (local SMTP testing) |
| **Auth** | Keycloak (OAuth2 / JWT) |
| **Frontend** | React, TypeScript, Vite, ESLint, Prettier |
| **Testing & API Tools** | JUnit 5, Mockito, Postman |
| **Infrastructure** | Docker Compose |

---

## Project Structure

```text
Event_Platform/
├── backend/              # Spring Boot REST API, messaging, & tests
│   ├── .mvn/
│   ├── src/
│   │   ├── main/         # Application code & resources
│   │   └── test/         # JUnit 5 / Mockito unit tests
│   ├── mvnw / mvnw.cmd
│   └── pom.xml
├── frontend/             # React + TypeScript + Vite client
│   ├── public/
│   ├── src/
│   ├── package.json
│   └── vite.config.ts
├── postman/              # Postman collection for API testing
├── docker-compose.yml    # Local services (DB, RabbitMQ, Mailpit, Keycloak)
└── README.md
```

---

## Getting Started

### Prerequisites

* **Java JDK** (`21`)
* **Node.js** (26.7.0) & **npm**
* **Docker & Docker Compose**

### 1. Clone the repository

```bash
git clone https://github.com/aayushships/Event_Platform
cd Event_Platform
```

### 2. Start local infrastructure

Bring up the supporting services (PostgreSQL, RabbitMQ, Mailpit, Keycloak):

```bash
docker compose up -d
```

Service dashboards:
* **Keycloak:** `http://localhost:9090`
* **RabbitMQ Management:** `http://localhost:15672`
* **Mailpit UI:** `http://localhost:8025`

### 3. Run the backend

```bash
cd backend
```

* **Windows (PowerShell / CMD):**
  ```powershell
  .\mvnw.cmd spring-boot:run
  ```
* **Mac / Linux / Git Bash:**
  ```bash
  ./mvnw spring-boot:run
  ```

The backend API will run at `http://localhost:8080`.

### 4. Run the frontend

Open a new terminal from the repo root:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` in your browser.

---

## Running Tests

Unit tests use Mockito and do not require Docker, PostgreSQL, or RabbitMQ to be running.

From the `backend/` directory:

```bash
# Run all tests (Windows: .\mvnw.cmd test)
./mvnw test

# Run only TicketTypeServiceImplTest (Windows: .\mvnw.cmd test -Dtest=TicketTypeServiceImplTest)
./mvnw test -Dtest=TicketTypeServiceImplTest
```

### Covered Scenarios (`TicketTypeServiceImplTest`)
* **Happy path:** Verifies that a ticket is saved with status `PURCHASED`, linked to the right user and ticket type, a QR code is generated in order, the updated ticket is saved, and `TicketPurchasedEvent` is published with all fields intact.
* **Sold out boundary:** Verifies that when `purchased count + 1 > totalAvailable`, `TicketSoldOutException` is thrown and nothing is saved, generated, or published.

---

## API Testing

Import the collection inside the **`postman/`** directory to test endpoints directly.

| Feature | Method | Endpoint |
| :--- | :--- | :--- |
| List published events | `GET` | `/api/v1/published-events` |
| Get published event details | `GET` | `/api/v1/published-events/{eventId}` |
| List events | `GET` | `/api/v1/events` |
| Create event | `POST` | `/api/v1/events` |
| Get event by ID | `GET` | `/api/v1/events/{eventId}` |
| Update event | `PUT` | `/api/v1/events/{eventId}` |
| Delete event | `DELETE` | `/api/v1/events/{eventId}` |
| Purchase ticket | `POST` | `/api/v1/events/{eventId}/ticket-types/{ticketTypeId}/tickets` |
| List user tickets | `GET` | `/api/v1/tickets` |
| Get ticket by ID | `GET` | `/api/v1/tickets/{ticketId}` |
| Get ticket QR code | `GET` | `/api/v1/tickets/{ticketId}/qr-codes` |
| Validate ticket | `POST` | `/api/v1/ticket-validations` |

-------
## Demo & Screenshots

### 1. Logging in via Keycloak
<img width="1365" height="673" alt="Keycloak login screen for the Event Platform" src="https://github.com/user-attachments/assets/81209694-4fc9-43de-8559-56cb9ae0e287" />

### 2. Purchasing a Ticket in the UI (with QR Code)
<img width="1356" height="681" alt="Purchased ticket view displaying generated QR code" src="https://github.com/user-attachments/assets/e071d538-b55b-40c2-a485-9f397ceba23c" />

### 3. Confirmation Email Arriving in Mailpit
<img width="1362" height="640" alt="Ticket confirmation email received in Mailpit" src="https://github.com/user-attachments/assets/43de03f3-b8dd-470b-a211-0ae2d11143d0" />
