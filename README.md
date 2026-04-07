# 🚀 order-payment-microservices-saga

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/technologies/javase/jdk21-archive-downloads.html)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Kafka](https://img.shields.io/badge/Apache%20Kafka-latest-black.svg)](https://kafka.apache.org/)
[![Razorpay](https://img.shields.io/badge/Razorpay-Gateway-blue.svg)](https://razorpay.com/)

A high-performance, event-driven microservices architecture implementing the **Choreography-based Saga Pattern** for distributed transactions. This project demonstrates how to coordinate complex business processes (Order creation and Payment processing) across multiple services using **Apache Kafka** and **Razorpay**.

---

## 🏗️ Architecture Overview

The project follows a **Choreography-based Saga** pattern. Each microservice "listens" for events and performs its local transaction, then publishes new events for follow-up services to consume.

### Distributed Transaction Flow (Saga)

```mermaid
sequenceDiagram
    participant C as Client
    participant O as Order Service
    participant K as Kafka
    participant P as Payment Service
    participant R as Razorpay Gateway

    C->>O: POST /orders/create
    activate O
    Note over O: Order Status: PENDING
    O->>K: OrderCreatedEvent
    O-->>C: Order Info (PENDING)
    deactivate O

    K->>P: Consume OrderCreatedEvent
    activate P
    P->>P: Create Payment Record
    P->>R: Initiate Order/Payment
    P-->>K: Publish Payment Details (Optional)
    deactivate P

    Note over R: User completes payment

    R->>P: Webhook: payment.captured
    activate P
    P->>P: Update Payment Status (SUCCESS)
    P->>K: PaymentSuccessEvent
    deactivate P

    K->>O: Consume PaymentSuccessEvent
    activate O
    Note over O: Order Status: CONFIRMED
    deactivate O
```

---

## 🛠️ Tech Stack

- **Backend**: Java 21, Spring Boot 4.0.5
- **Messaging**: Apache Kafka (Event streaming)
- **Database**: H2 (In-memory, for easy testing)
- **Payment Gateway**: Razorpay Integration (using Java SDK & Webhooks)
- **Build Tool**: Maven
- **Containerization**: Docker Compose (for Kafka infrastructure)

---

## 📂 Project Structure

```bash
.
├── orderService/         # Service for managing order lifecycle
│   ├── orderService/     # Standard Maven project
│   └── docker-compose.yml # Kafka & Infrastructure setup
├── paymentService/       # Service for handling payment processing
│   └── paymentService/   # Standard Maven project
└── ARCHITECTURE.md       # Deep dive into the Saga implementation
```

---

## 🚀 Getting Started

### 1. Prerequisites
- JDK 21+
- Maven 3.9+
- Docker & Docker Compose
- Razorpay Account (for `key` and `secret`)

### 2. Infrastructure Setup
Spin up Kafka using Docker Compose:
```bash
cd orderService
docker-compose up -d
```

### 3. Build & Run
Build both services:
```bash
# Order Service
cd orderService/orderService
mvn clean install
mvn spring-boot:run

# Payment Service
cd paymentService/paymentService
mvn clean install
mvn spring-boot:run
```

### 4. Razorpay Webhook Configuration
- Set up a webhook in the Razorpay dashboard pointing to: `http://<your-public-url>/api/v1/payments/webhook`.
- Secret should match `razorpay.webhook-secret` in `paymentService/src/main/resources/application.yml`.

---

## 📡 API Documentation

### Order Service (`:8081`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/api/v1/orders/create` | Create a new order (PENDING state) |
| GET    | `/api/v1/orders/{orderId}` | Fetch order details and status |

### Payment Service (`:8082`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/api/v1/payments/webhook`| Razorpay Webhook endpoint |

---

## 💡 Key Highlights

- **Idempotency**: Both Order and Payment services handle duplicate Kafka messages gracefully.
- **State Machine**: Clear state transitions for Orders (`PENDING` -> `CONFIRMED` / `CANCELLED`).
- **Real-world Integration**: Uses actual Razorpay signatures for secure webhook verification.
- **Microservices Design**: Decoupled services with single responsibility.

---

## 📝 License
This project is for educational and showcase purposes.
