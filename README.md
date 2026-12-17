# Spring Boot Locator

A real-time driver location simulator and route-streaming backend built with Java, Spring Boot, and WebSockets (STOMP over SockJS). It fetches driving routes from the public OSRM API, interpolates GPS waypoints for smooth movement, computes bearings between points, and broadcasts live location updates to connected clients.

## Features

* **OSRM Route Fetching:** Retrieves real driving polylines as GeoJSON from `https://router.project-osrm.org` and maps `[lng, lat]` coordinates into typed `GPSPoint` records.
* **Path Interpolation & Bearing:** Smooths raw route segments with linear interpolation (`interpolatePath`) and calculates forward compass bearings (`calculateBearing`) for vehicle rotation on a map.
* **Real-Time WebSocket Streaming:** Publishes `DriverLocationPayload` updates every `300ms` over STOMP (`/topic/driver/{driverId}/location`).
* **Per-Driver Simulation Lifecycle:** Tracks active simulations in a `ConcurrentHashMap` so starting a new route for the same `driverId` cleanly cancels the previous scheduled task.
* **Built-in Web Client:** Serves a static `index.html` client for quick end-to-end testing in the browser.
* **Unit Test Suite:** Includes JUnit 5 + Mockito tests covering `RouteService`, `DriverSimulationService`, and `DriverSimulationController`.

## Project Structure

```text
spring-boot-locator/
├── .mvn/wrapper/
├── src/
│   ├── main/
│   │   ├── java/com/cody/spring/ws/api/
│   │   │   ├── SpringBootLocatorApplication.java
│   │   │   ├── config/
│   │   │   │   └── WebSocketConfig.java
│   │   │   ├── controller/
│   │   │   │   └── DriverSimulationController.java
│   │   │   ├── dto/
│   │   │   │   └── DTOs.java              # GPSPoint, DriverLocationPayload, RouteRequest
│   │   │   └── service/
│   │   │       ├── DriverSimulationService.java
│   │   │       └── RouteService.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           └── index.html
│   └── test/
│       └── java/com/cody/spring/ws/api/
│           ├── SpringBootLocatorApplicationTests.java
│           ├── controller/
│           │   └── DriverSimulationControllerTest.java
│           └── service/
│               ├── DriverSimulationServiceTest.java
│               └── RouteServiceTest.java
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## WebSocket API (STOMP / SockJS)

| Purpose | Destination | Payload |
| :--- | :--- | :--- |
| **Connect (SockJS)** | `/ws-endpoint` | — |
| **Start Navigation** | `/app/driver/{driverId}/navigate` | `RouteRequest` |
| **Subscribe to Updates** | `/topic/driver/{driverId}/location` | `DriverLocationPayload` |

### Payloads

**`RouteRequest`** (Client $\rightarrow$ Server)

```json
{
  "startLat": -26.2041,
  "startLng": 28.0473,
  "endLat": -26.1076,
  "endLng": 28.0567
}
```

**`DriverLocationPayload`** (Server $\rightarrow$ Client)

```json
{
  "driverId": "drv-123",
  "latitude": -26.2041,
  "longitude": 28.0473,
  "bearing": 12.34,
  "stepIndex": 1,
  "totalSteps": 45,
  "isFinished": false
}
```

## Prerequisites

* **Java Development Kit (JDK)** matching the version configured in `pom.xml`.
* Internet access at runtime to query the public OSRM routing endpoint (`router.project-osrm.org`).
* No global Maven installation is required—use the included Maven Wrapper.

## Getting Started

### 1. Clone the repository

```bash
git clone <your-repository-url>
cd spring-boot-locator
```

### 2. Build the project

**macOS / Linux:**

```bash
./mvnw clean package
```

**Windows (Command Prompt / PowerShell):**

```cmd
mvnw.cmd clean package
```

### 3. Run the application

**macOS / Linux:**

```bash
./mvnw spring-boot:run
```

**Windows:**

```cmd
mvnw.cmd spring-boot:run
```

Or run the packaged JAR directly:

```bash
java -jar target/spring-boot-locator-*.jar
```

Open your browser to `http://localhost:8080` (or your configured `server.port` in `application.properties`).

## Running Tests

**macOS / Linux:**

```bash
./mvnw test
```

**Windows:**

```cmd
mvnw.cmd test
```

The unit tests cover:

* **`RouteServiceTest`**: OSRM GeoJSON parsing, malformed response handling, linear path interpolation boundaries, and bearing calculation.
* **`DriverSimulationServiceTest`**: Immediate completion on single-point routes, empty-route no-op behavior, and safe `stopSimulation` handling.
* **`DriverSimulationControllerTest`**: Delegation of `@MessageMapping` navigation requests to `DriverSimulationService`.

## Repository Hygiene

Before committing changes, ensure your `.gitignore` excludes build artifacts (`target/`) and local IDE metadata (`.project`, `.classpath`, `.settings/`).

## License

This project is open for educational and portfolio use. Add a `LICENSE` file if you plan to distribute it under a specific license (e.g., MIT).