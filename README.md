# Centralized Configuration Service with Spring Cloud Config

## Overview

This project demonstrates centralized configuration management using Spring Cloud Config.

The system consists of:

1. **Config Server** – Serves configuration from a Git-backed repository.
2. **Inventory Service** – Consumes configuration from the Config Server.
3. **Config Repository** – A local Git repository that stores environment-specific configuration files.

The Inventory Service can refresh configuration dynamically without restarting the application.

---

# Architecture

```text
+-------------------+
|   config-repo     |
|  (Git Repository) |
+---------+---------+
          |
          |
          v
+-------------------+
|   Config Server   |
|     Port 8888     |
+---------+---------+
          |
          |
          v
+-------------------+
| Inventory Service |
|     Port 8081     |
+-------------------+
```

Flow:

1. Config files are stored in `config-repo`.
2. Config Server reads configuration from the Git repository.
3. Inventory Service fetches configuration from Config Server during startup.
4. Configuration changes can be refreshed using `/actuator/refresh`.

---

# Folder Structure

```text
centralized-config-service/
│
├── config-server/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── inventory-service/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── config-repo/
│   ├── inventory-service-dev.yml
│   ├── inventory-service-prod.yml
│   └── .git
│
├── docker-compose.yml
├── .env.example
└── README.md
```

---

# Technologies Used

- Java 17
- Spring Boot 3
- Spring Cloud Config
- Spring Boot Actuator
- Maven
- Docker
- Docker Compose
- Git

---

# Configuration Repository

### Development Configuration

File:

```text
config-repo/inventory-service-dev.yml
```

```yaml
inventory:
  maxStock: 100
  replenishThreshold: 10

server:
  port: 8081
```

### Production Configuration

File:

```text
config-repo/inventory-service-prod.yml
```

```yaml
inventory:
  maxStock: 10000
  replenishThreshold: 100

server:
  port: 8082
```

---

# Running Locally

## 1. Start Config Server

```bash
cd config-server
./mvnw spring-boot:run
```

Config Server will start on:

```text
http://localhost:8888
```

---

## 2. Start Inventory Service

Open a new terminal:

```bash
cd inventory-service
./mvnw spring-boot:run
```

Inventory Service will start on:

```text
http://localhost:8081
```

---

## 3. Verify Config Server

```bash
curl http://localhost:8888/inventory-service/dev
```

Expected response contains:

```json
{
  "inventory.maxStock": 100,
  "inventory.replenishThreshold": 10
}
```

---

## 4. Verify Inventory Service

```bash
curl http://localhost:8081/api/inventory/config
```

Expected:

```json
{
  "profile": "dev",
  "maxStock": 100,
  "replenishThreshold": 10
}
```

---

# Running with Docker

## Build and Start Containers

From project root:

```bash
docker compose up --build
```

---

## Verify Containers

```bash
docker compose ps
```

Both services should be healthy.

---

## Verify Config Server

```bash
curl http://localhost:8888/inventory-service/dev
```

---

## Verify Inventory Service

```bash
curl http://localhost:8081/api/inventory/config
```

---

## Stop Containers

```bash
docker compose down
```

---

# API Endpoints

## Config Server

### Get Configuration

```http
GET /inventory-service/dev
```

Example:

```bash
curl http://localhost:8888/inventory-service/dev
```

---

## Inventory Service

### Get Active Configuration

```http
GET /api/inventory/config
```

Example Response:

```json
{
  "profile": "dev",
  "maxStock": 100,
  "replenishThreshold": 10
}
```

---

### Health Endpoint

```http
GET /api/inventory/health
```

Example Response:

```json
{
  "status": "UP",
  "configServer": "connected"
}
```

---

### Refresh Configuration

```http
POST /actuator/refresh
```

Example:

```bash
curl -X POST http://localhost:8081/actuator/refresh
```

---

# Dynamic Refresh Demonstration

## Step 1

Check current configuration:

```bash
curl http://localhost:8081/api/inventory/config
```

Response:

```json
{
  "profile": "dev",
  "maxStock": 100,
  "replenishThreshold": 10
}
```

---

## Step 2

Modify:

```text
config-repo/inventory-service-dev.yml
```

Change:

```yaml
inventory:
  maxStock: 100
```

to:

```yaml
inventory:
  maxStock: 250
```

---

## Step 3

Commit the change

```bash
cd config-repo

git add .
git commit -m "Testing refresh"
```

---

## Step 4

Trigger refresh

```bash
curl -X POST http://localhost:8081/actuator/refresh
```

Example response:

```json
[
  "inventory.maxStock"
]
```

---

## Step 5

Verify updated configuration

```bash
curl http://localhost:8081/api/inventory/config
```

Response:

```json
{
  "profile": "dev",
  "maxStock": 250,
  "replenishThreshold": 10
}
```

No application restart is required.

---

# Environment Variables

Create a `.env` file using `.env.example`.

Example:

```bash
SPRING_PROFILES_ACTIVE=dev
CONFIG_REPO_URI=file:///etc/config-repo
```

---