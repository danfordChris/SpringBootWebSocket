# WebSocket Chat — Spring Boot

A minimal, fully-functional real-time chat application built with:
- **Spring Boot 3** + **Spring WebSocket**
- **STOMP** messaging protocol over SockJS
- Vanilla JS frontend served as a static resource

---

## Project Structure

```
websocket-chat/
├── pom.xml
└── src/main/
    ├── java/com/chat/
    │   ├── ChatApplication.java          ← Entry point
    │   ├── config/
    │   │   ├── WebSocketConfig.java      ← STOMP + SockJS setup
    │   │   └── WebSocketEventListener.java ← Join/leave lifecycle
    │   ├── controller/
    │   │   └── ChatController.java       ← @MessageMapping handlers
    │   └── model/
    │       └── ChatMessage.java          ← Message payload model
    └── resources/
        ├── application.properties
        └── static/
            └── index.html                ← Chat UI
```

---

## Message Flow

```
Client A                    Server                      Client B, C…
   │                           │                              │
   │── SEND /app/chat.send ───►│                              │
   │                           │── BROADCAST /topic/public ──►│
   │◄──────────────────────────│                              │
```

### WebSocket Endpoints

| Endpoint           | Description                          |
|--------------------|--------------------------------------|
| `/ws`              | SockJS WebSocket handshake endpoint  |
| `/ws-native`       | Plain WebSocket (no SockJS fallback) |

### STOMP Destinations

| Client sends to          | Handler method      | Broadcast to     |
|--------------------------|---------------------|------------------|
| `/app/chat.send`         | `sendMessage()`     | `/topic/public`  |
| `/app/chat.addUser`      | `addUser()`         | `/topic/public`  |

---

## Requirements

- Java 17+
- Maven 3.8+

---

## Run

```bash
# Clone / extract the project, then:
cd websocket-chat
mvn spring-boot:run
```

Open **http://localhost:8080** in two browser tabs and start chatting!

---

## Build JAR

```bash
mvn clean package
java -jar target/websocket-chat-1.0.0.jar
```

---

## How It Works

1. Client connects to `/ws` via SockJS.
2. STOMP `CONNECT` frame is sent; Spring acknowledges it.
3. Client subscribes to `/topic/public` to receive all room messages.
4. Client sends `SEND /app/chat.addUser` → `addUser()` stores the username in the session and broadcasts a JOIN event.
5. Any `SEND /app/chat.send` → `sendMessage()` broadcasts the message to all subscribers.
6. On disconnect, `WebSocketEventListener` reads the username from session attributes and broadcasts a LEAVE event.
