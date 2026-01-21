# 🛒 E-Commerce Microservices Backend (Capstone Project)

![Java](https://img.shields.io/badge/Java-17-orange) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-green) ![Docker](https://img.shields.io/badge/Docker-Enabled-blue) ![Kafka](https://img.shields.io/badge/Kafka-Event_Driven-red)

## 📄 Project Overview
This project serves as the backend infrastructure for a scalable, distributed e-commerce platform. Developed as a **Capstone Project**, it addresses the challenges of monolithic architectures by decomposing business logic into loosely coupled, independently deployable microservices.

The system is designed to handle high-concurrency scenarios (e.g., flash sales) using **Event-Driven Architecture** to ensure data consistency across inventory, orders, and payments without tight coupling.

---

## 🎯 Capstone Objectives
* **Decoupling:** Migrate from monolithic dependencies to a distributed Service-Oriented Architecture (SOA).
* **Resilience:** Implement fault tolerance using Circuit Breakers and decentralized data management.
* **Scalability:** Enable individual scaling of services (e.g., scaling *Product Service* during browsing spikes vs. *Order Service* during checkout).
* **Data Integrity:** Ensure eventual consistency across distributed databases using Apache Kafka.

---

## 🏗️ System Architecture

The application follows the **Microservices Pattern**, utilizing an API Gateway for routing and a Discovery Server for dynamic load balancing.

### Core Services
| Service | Technology | Responsibility | Port |
| :--- | :--- | :--- | :--- |
| **API Gateway** | Spring Cloud Gateway | Central entry point, routing, SSL termination, and rate limiting. | `8080` |
| **Discovery Server** | Netflix Eureka | Service registry and dynamic lookup. | `8761` |
| **Product Service** | Spring Boot / MySQL | Manages catalog, product details, and real-time inventory locking. | `8081` |
| **Order Service** | Spring Boot / MySQL | Handles order lifecycle, cart persistence, and order state machine. | `8082` |
| **Payment Service** | Spring Boot / Stripe | Secure payment processing and transaction logging. | `8083` |

### Infrastructure Components
* **Apache Kafka:** Asynchronous messaging bus for decoupled communication (e.g., *OrderPlacedEvent* → *InventoryDeduction*).
* **MySQL:** Per-service dedicated databases to ensure loose coupling.
* **Flyway:** Database migration tool for version-controlled schema evolution.
* **Docker:** Containerization of all services and databases for consistent deployment.

---

## 🚀 Key Features implemented

### 1. Event-Driven Order Processing
Instead of blocking HTTP calls, the system uses Kafka to process orders asynchronously.
* **User places order** → `Order Service` publishes event.
* `Inventory Service` consumes event → Reserves stock.
* `Notification Service` (Optional) consumes event → Sends email.

### 2. Distributed Transactions (SAGA Pattern)
Handling failures in a distributed system (e.g., Payment succeeds but Inventory fails). The system listens for failure events to trigger compensating transactions (e.g., refunding the payment).

### 3. Secure Payments
Integration with **Stripe** to handle PCI-compliant checkout sessions via Webhooks, ensuring sensitive card data never touches our servers.

### 4. Database Migrations
Schema changes are managed via **Flyway** scripts (e.g., `V1__init.sql`, `V2__indexes.sql`), ensuring production databases are always in sync with the code.

---

## 🛠️ Tech Stack

* **Language:** Java 17
* **Framework:** Spring Boot 3.x, Spring Cloud
* **Databases:** MySQL
* **Messaging:** Apache Kafka, Zookeeper
* **Containerization:** Docker, Docker Compose
* **Build Tool:** Maven

---

## 💻 Getting Started

### Prerequisites
* Java 17+
* Docker Desktop running
* Maven

### Quick Start (Docker)
The entire ecosystem (Databases, Kafka, Zookeeper, and all Microservices) can be launched with a single command.

1.  **Clone the repository:**
    ```bash
    git clone [https://github.com/Pravin-GH/ecommerce-backend.git](https://github.com/Pravin-GH/ecommerce-backend.git)
    cd ecommerce-backend
    ```

2.  **Start Infrastructure:**
    ```bash
    docker-compose up -d
    ```

3.  **Verify:**
    * Eureka Dashboard: `http://localhost:8761`
    * API Gateway: `http://localhost:8080`

### Manual Run (Dev Mode)
If you wish to run services individually in your IDE:
1.  Start **MySQL** and **Kafka** via Docker.
2.  Run `DiscoveryService` Main class.
3.  Run `ApiGateway` Main class.
4.  Run `ProductService`, `OrderService`, etc.

---

## 📈 Future Enhancements
* **Observability:** Implementing Distributed Tracing with Zipkin/Sleuth.
* **Security:** Adding Keycloak/OAuth2 for centralized authentication.
* **Caching:** Implementing Redis for Product Catalog caching.