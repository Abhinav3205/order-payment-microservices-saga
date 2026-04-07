# 🏗️ Architecture: Distributed Transactions with Saga Pattern

This document provides a deep dive into the **Choreography-based Saga Architecture** implemented in the `order-payment-microservices-saga` project.

---

## 🔁 Event-Driven Choreography

In a microservices world, maintaining data consistency without distributed transactions (e.g., 2PC) is a challenge. We use the **Saga Pattern** to ensure eventual consistency through local transactions and event publishing.

### Happy Path Flow: SUCCESS
1. **Order Service**: Creates an order in state `PENDING`.
2. **Order Service**: Publishes `OrderCreatedEvent` to Kafka topic `order-created`.
3. **Payment Service**: Consumes `OrderCreatedEvent`, creates a `Payment` record, and returns a Razorpay Order ID to the client.
4. **User**: Completes the payment on the frontend/payment link.
5. **Razorpay**: Sends a `payment.captured` webhook to the `Payment Service`.
6. **Payment Service**: Verifies signature, updates `Payment` status to `SUCCESS`.
7. **Payment Service**: Publishes `PaymentSuccessEvent` to Kafka topic `payment-success`.
8. **Order Service**: Consumes `PaymentSuccessEvent`, updates `Order` status to `CONFIRMED`.

---

## 🚫 Compensation Flow: FAILURE
If something goes wrong (e.g., payment fails or is authorized but not captured), we need to **Compensate**.

1. **User/Razorpay**: Triggers a `payment.failed` event.
2. **Payment Service**: Updates `Payment` status to `FAILED`.
3. **Payment Service**: Publishes `PaymentFailedEvent` to Kafka topic `payment-failed`.
4. **Order Service**: Consumes `PaymentFailedEvent`, updates `Order` status from `PENDING` -> `CANCELLED`.

---

## 🛡️ Key Technical Considerations

### 1. Webhook Signature Verification
To prevent spoofing, we use Razorpay's `Utils.verifyWebhookSignature`. This ensures that only events signed by your Razorpay secret are processed.

```java
Utils.verifyWebhookSignature(payload, signature, webhookSecret);
```

### 2. Idempotency & Message Retries
Kafka consumers are designed to be idempotent.
- `paymentRepository.findByRazorpayOrderId(razorpayOrderId)` is used to check if a payment has already been processed.
- `orderRepository.findByOrderId(orderId)` checks if an order is already `CONFIRMED` or `CANCELLED` before applying state transitions.

### 3. Distributed Tracing
Each event carries a `orderId` and (optionally) a `correlationId` to trace the entire business flow across service boundaries.

---

## 📊 State Transitions

### Order Service
| Current State | Event | Next State |
|---------------|-------|------------|
| `(initial)`   | Create Order | `PENDING` |
| `PENDING`     | Payment Success | `CONFIRMED`|
| `PENDING`     | Payment Failed | `CANCELLED` |

### Payment Service
| Current State | Event | Next State |
|---------------|-------|------------|
| `(initial)`   | Order Created | `CREATED` |
| `CREATED`     | Razorpay Success| `SUCCESS` |
| `CREATED`     | Razorpay Failed | `FAILED` |

---

## 🚀 Further Improvements
- **Outbox Pattern**: To ensure atomicity between the local database transaction and publishing the Kafka event.
- **Dead Letter Queues (DLQ)**: For handling unprocessable messages.
- **Circuit Breaker**: To handle Razorpay service downtime gracefully.
