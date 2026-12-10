# ChatColegio — Sistema de Mensajería Escolar Distribuida

![CI](https://github.com/JamesRedzafiro/ChatColegio-Demo/actions/workflows/ci.yml/badge.svg)
![Java 21](https://img.shields.io/badge/Java-21-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-brightgreen) ![WebSocket](https://img.shields.io/badge/WebSocket-STOMP-blue) ![RabbitMQ](https://img.shields.io/badge/RabbitMQ-AMQP-FF6600)

Sistema de mensajería escolar en tiempo real desarrollado en **Java 21** y **Spring Boot**, con comunicación bidireccional vía **WebSocket (STOMP + SockJS)**, desacoplamiento asíncrono mediante **RabbitMQ (AMQP)** con Dead-Letter Queue e idempotencia (`client_message_id`), persistencia validada por **Flyway** (`ddl-auto=validate`) y cliente web interactivo en **Thymeleaf**.

## Arquitectura Distribuida

```mermaid
sequenceDiagram
    participant C1 as "Navegador Docente (STOMP)"
    participant WS as "ChatWebSocketController"
    participant MQ as "RabbitMQ (chat.exchange)"
    participant L as "RabbitMqChatDispatcher (@RabbitListener)"
    participant DB as "PostgreSQL (Flyway V1/V2)"
    participant C2 as "Navegador Estudiante (STOMP)"

    C1->>WS: "SEND /app/chat.send (clientMessageId)"
    WS->>MQ: "Publica evento JSON (chat.message.created)"
    MQ->>L: "Consume de chat.messages.queue"
    L->>DB: "Persiste idempotentemente + actualiza hilo"
    L->>C1: "BROADCAST /topic/conversations/{id}"
    L->>C2: "BROADCAST /topic/conversations/{id}"
```

## Arranque en 1 comando

```bash
# Opción A: Demo rápida local (H2 modo PostgreSQL + Flyway + STOMP en vivo)
./mvnw spring-boot:run          # Windows: .\mvnw.cmd spring-boot:run

# Opción B: Stack distribuido completo (PostgreSQL 16 + RabbitMQ 3 + App)
docker compose up --build
```

Abre `http://localhost:8080` en **dos pestañas** del navegador, elige *Prof. James Piñas* en una y *Ana Torres* en otra, y prueba el envío instantáneo.

- **Consola RabbitMQ (en modo Docker):** `http://localhost:15672` (`guest` / `guest`)
- **Credenciales API (`/auth/login`):** `prof.james@colegio.edu.pe` / `demo123` (o `ana.torres@colegio.edu.pe` / `demo123`)
- **Tests automatizados:** `./mvnw clean test`
