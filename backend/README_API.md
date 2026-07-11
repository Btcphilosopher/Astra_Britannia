# Astra Britannia plc — Developer REST API & Architecture Documentation

Welcome to the official developer and engineering portal for Astra Britannia's Anglo-Futurist space microservice cluster.

## 1. System Components
- **Client App**: Jetpack Compose (Kotlin) Mobile Platform.
- **Backend API Gateway**: Spring Boot 3.x microservice exposing REST and WebSocket telemetry protocols.
- **Data Engine**: PostgreSQL 15 for secure structured persistence of aerospace telemetry.
- **Cache Registry**: Redis for live satellite position caching.
- **Messaging Pipeline**: RabbitMQ for processing asynchronous launch countdown status.

---

## 2. API Endpoints Specification

### A. Mission Command & Operations
* **`GET /api/v1/missions`**
  - Returns complete launch manifestations.
  - *Response*:
    ```json
    [
      {
        "id": "AB-002",
        "name": "Sovereign-IV Deployment",
        "rocket": "Vanguard-6",
        "payload": "Maritime Sentinel Satellites",
        "destination": "Sun-Synchronous Orbit",
        "status": "ACTIVE"
      }
    ]
    ```

* **`GET /api/v1/telemetry/live/{mission_id}`**
  - Connects a live secure WebSockets telemetry feed emitting real-time speed, altimeter, and core status.

---

### B. Commercial Launch Estimates & Bids
* **`POST /api/v1/commercial/quote`**
  - Submit a binding payload transport quote.
  - *Request Body*:
    ```json
    {
      "companyName": "British Defense Group",
      "contactName": "Capt. Henry Vane",
      "contactEmail": "h.vane@gov.uk",
      "payloadWeightKg": 8200,
      "orbitType": "SSO",
      "details": "Special sensor arrays"
    }
    ```

---

### C. Careers Platform
* **`POST /api/v1/careers/apply`**
  - File direct applications to Belfast and Glasgow operations centers.

---

### D. Visitor Ticket Registry
* **`POST /api/v1/visitor/book`**
  - Book factory tours or VIP launch viewing spots.
