# ParseData

Multi-device data parsing, control, and forwarding system built on **Spring Boot 3.4.3** with **gRPC** communication. Supports real-time data collection and remote control of radar, photoelectric, camera, electronic investigation, and talent (decoy) devices.

## Supported Device Types

| Type | Description | Protocol |
|------|-------------|----------|
| `RADAR` | Radar detection & tracking | UDP (custom binary protocol) |
| `PHOTOELECTRIC` | Optical/IR photoelectric station | UDP-V1 / UDP-V2 (control word protocol) |
| `CAMERA` | Panoramic RTSP camera | RTSP + WebSocket |
| `ELECTRIC_INVESTIGATION` | Electronic investigation / UAV detection | HTTP REST |
| `TALENT` | Decoy / countermeasure device | HTTP REST |

## Tech Stack

- **Framework:** Spring Boot 3.4.3 (Java 17)
- **RPC:** gRPC + Protobuf (net.devh gRPC Spring Boot Starter 2.14.0)
- **Video:** JavaCV 1.5.9 (FFmpeg wrapper for RTSP)
- **Messaging:** Spring Kafka (data forwarding)
- **Object Storage:** MinIO 8.5.3
- **Persistence:** Spring Data JPA + MySQL
- **Real-time:** WebSocket (data streaming)
- **Utilities:** Hutool 5.8, Guava 32, FastJSON 2, Lombok
- **Docs:** Swagger 2 (Springfox 3.0)

## Architecture

```
┌─────────────────────────────────────────────────────┐
│                   gRPC Server (:9090)                │
│  Config | Photoelectric | Radar | Camera | UAV      │
│              | Talent Service                       │
├─────────────────────────────────────────────────────┤
│                   Device Manager                     │
│  ┌──────────┐  ┌──────────┐  ┌──────────────────┐  │
│  │  Radar   │  │  Photo-  │  │  Panoramic       │  │
│  │  Device  │  │ electric │  │  Camera Device   │  │
│  │          │  │  Device  │  │                  │  │
│  └────┬─────┘  └────┬─────┘  └────────┬─────────┘  │
│       │             │                  │            │
│  ┌────┴─────────────┴──────────────────┴─────────┐  │
│  │              Data Forward Strategy             │  │
│  │         (Default / Kafka / WebSocket)          │  │
│  └───────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────┘
```

### Key Components

- **DeviceManager** — Lifecycle management of all connected devices
- **DeviceFactory** — Creates device instances by type with proper service injection
- **DataForwardStrategy** — Pluggable strategy for forwarding parsed data (WebSocket, Kafka, etc.)
- **Device-level Locking** — `ReentrantLock` per device prevents race conditions on shared control words (see `共享资源竞争问题解决方案.md`)
- **UDP Receiver** — Listens on device-specific ports for incoming binary data

## Project Structure

```
ParseData/
├── src/main/
│   ├── java/org/datacenter/parsedata/
│   │   ├── config/           # Spring configs (gRPC, WebSocket, MinIO, ThreadPool)
│   │   ├── controller/       # REST controllers (Config, Photoelectric, Radar, etc.)
│   │   ├── device/           # Device abstractions & implementations
│   │   │   ├── radar/        #   Radar: parser, control, auto-track
│   │   │   ├── photoelectric/#   Photoelectric: control words, status words, messages
│   │   │   ├── camera/       #   Panoramic camera
│   │   │   ├── electricInvestigation/  # Electronic investigation
│   │   │   └── talent/       #   Decoy device
│   │   ├── entity/           # JPA entities
│   │   ├── factory/          # DeviceFactory
│   │   ├── grpc/             # Generated gRPC/Protobuf classes
│   │   ├── grpcImpl/         # gRPC service implementations
│   │   ├── manager/          # DeviceManager
│   │   ├── repository/       # Spring Data repositories
│   │   ├── service/          # Business services, events, strategies
│   │   ├── udp/              # UDP receiver & data model
│   │   └── util/             # CRC, byte utils, response DTO, error codes
│   ├── proto/                # Protobuf definitions (.proto)
│   └── resources/
│       ├── application.properties
│       └── static/           # Web UI (config.html, radar.html, etc.)
├── config.yml                # Device configuration (YAML)
├── external-application.properties  # Alternative config reference
└── pom.xml
```

## Prerequisites

- **JDK 17** or later
- **Maven 3.8+**
- **MySQL** (for data persistence)
- **MinIO** (for object storage — video frames, etc.)
- **Kafka** (optional — for data forwarding)

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/dwetdf/ParseData.git
cd ParseData
```

### 2. Configure

Edit `src/main/resources/application.properties` for database, MinIO, and server port settings:

```properties
# gRPC Server
grpc.server.port=9090

# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/parsedata
spring.datasource.username=root
spring.datasource.password=your_password

# MinIO
minio.endpoint=http://localhost:9000
minio.access-key=minioadmin
minio.secret-key=minioadmin
```

### 3. Configure devices

Edit `config.yml` to define your devices:

```yaml
device:
  devices:
    - deviceId: "PE02"
      deviceName: "光电2号"
      deviceType: "PHOTOELECTRIC"
      ipAddress: "200.99.99.2"
      port: 0x3000
      protocolType: "UDP-V1"
      mainStreamUrl: "ws://192.168.0.151:8081/ws/photoelectric-video-stream/PE02"
      visibleLightUrl: "rtsp://200.99.99.31:554/cm2_1"
```

### 4. Build

```bash
mvn clean compile
```

> **Note:** The `protobuf-maven-plugin` compiles `.proto` files into Java sources under `src/main/java`. Run `mvn clean compile` after any proto changes.

### 5. Run

```bash
mvn spring-boot:run
```

Or run `ParseDataApplication` directly in your IDE.

### 6. Verify

gRPC server starts on port `9090`. Use a gRPC client (e.g., BloomRPC, Postman) or the built-in REST endpoints:

```bash
# Get current device configuration
curl http://localhost:9090/api/config

# List photoelectric devices
curl -X POST http://localhost:9090/photoelectric/getPhotoelectricDevices -H "Content-Type: application/json" -d '{}'
```

## gRPC Services

| Service | Proto File | Description |
|---------|-----------|-------------|
| `ConfigService` | `config.proto` | Device CRUD — get, add, remove devices dynamically |
| `PhotoelectricService` | `photoelectric.proto` | Full photoelectric device control (19 RPCs): target params, servo, laser, guidance, tracking, polarity, etc. |
| `RadarService` | `radar.proto` | Radar control: standby, search, track, exit track, get targets |
| `CameraService` | `camera.proto` | List panoramic camera devices |
| `TalentService` | `talent.proto` | Decoy device control: capture, drive angle, position guidance, defense, interference, no-fly, power |
| `UavService` | `uav.proto` | UAV/electronic investigation: system config, defense config, auto attack |

### Config Service

| RPC | Description |
|-----|-------------|
| `GetConfig` | Get all registered devices |
| `AddDevice` | Add a single device |
| `AddDevices` | Add multiple devices at once |
| `RemoveDevice` | Remove a device by ID |

### Photoelectric Service (19 RPCs)

Key operations: `SetTargetParameters`, `SetCorrections`, `ControlServo`, `SetWorkMode`, `SetIRPower`, `SetLaserPower`, `SetLaserEnergy`, `LaunchOrStop`, `SetZeroPosition`, `SetTrackingMode`, `SetCaptureMode`, `SetRadarGuidanceMode`, `SetMixGuidanceMode`, `CancelGuidanceMode`, `Manipulate`, `SetChannel`, `SetTargetPolarity`, `SetIRPolarity`, `GetAngleData`, `InitNorth`

### Radar Service

| RPC | Description |
|-----|-------------|
| `GetRadarDevices` | List all radar devices |
| `GetTargets` | Get detected targets |
| `SetStandbyMode` | Switch to standby |
| `SetSearchMode` | Configure search parameters (frequencies, ranges, angles, GPS) |
| `EnterTrackMode` | Begin tracking a specific target |
| `ExitTrackMode` | Stop tracking |

## REST API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| `GET` | `/api/config` | Get device configuration |
| `PUT` | `/api/config` | Update full configuration |
| `POST` | `/api/config/devices` | Add multiple devices |
| `POST` | `/api/config/devices/{deviceId}` | Add single device |
| `DELETE` | `/api/config/devices/{deviceId}` | Remove a device |

The original API testing examples are preserved below for reference.

---

## API Testing Examples

<details>
<summary>Config Management (配置管理)</summary>

### Get Config
```
POST /config/getConfig
Body: {}
```

### Add Single Device
```
POST /config/addDevice
Body: {
    "device_id": "PE01",
    "device_name": "光电1号",
    "device_type": "PHOTOELECTRIC",
    "ip_address": "127.0.0.1",
    "port": 8192,
    "protocol_type": "RTSP",
    "main_stream_url": "rtsp://200.99.99.31:554/cm2_1"
}
```

### Add Multiple Devices
```
POST /config/addDevices
Body: { "devices": [ ... ] }
```

### Remove Device
```
POST /config/removeDevice
Body: { "device_id": "Radar01" }
```

</details>

<details>
<summary>Photoelectric Device (光电设备) — 19 APIs</summary>

All photoelectric APIs accept `device_id` and control-specific parameters. See `photoelectric.proto` for full message definitions.

Key endpoints: `getPhotoelectricDevices`, `setTargetParameters`, `setCorrections`, `setNavigationParameters`, `controlServo`, `setWorkMode`, `setIRPower`, `setLaserPower`, `setLaserEnergy`, `launchOrStop`, `setZeroPosition`, `setTrackingMode`, `setCaptureMode`, `setGuidanceMode`, `cancelGuidanceMode`, `manipulate`, `setChannel`, `setTargetPolarity`, `setIRPolarity`

</details>

<details>
<summary>Radar Device (雷达设备)</summary>

### Get Radar Devices
```
POST /radar/getRadarDevices
Body: {}
```

### Set Standby Mode
```
POST /radar/setStandbyMode
Body: { "device_id": "Radar01" }
```

### Set Search Mode
```
POST /radar/setSearchMode
Body: {
    "device_id": "RADAR01",
    "radar_count": 2,
    "radar_ids": [1, 2],
    "frequencies": [1000, 2000],
    "controls": [1, 1],
    "longitudes": [116.123456, 116.234567],
    "latitudes": [39.123456, 39.234567],
    "altitudes": [100.0, 200.0],
    "modes": [1, 2]
}
```

</details>

## Key Features

### Thread-Safe Device Control
Each device has its own `ReentrantLock` via `ConcurrentHashMap`, preventing race conditions when multiple gRPC calls modify shared control words simultaneously. Timeout-based lock acquisition prevents deadlocks.

### Hot Configuration Reload
Devices can be added/removed at runtime via gRPC `ConfigService`. The `ConfigurationChangeListener` automatically initializes new devices and cleans up removed ones, restarting UDP receivers and simulators as needed.

### Data Forwarding
Pluggable `DataForwardStrategy` — default implementation forwards parsed device data via WebSocket. Kafka integration available for distributed deployments.

### Video Streaming
- RTSP streams processed via JavaCV/FFmpeg
- WebSocket-based real-time video frame distribution
- Frames stored in MinIO for historical access

### Multiple Protocol Support
- **UDP-V1** — Original photoelectric control word protocol (86-byte messages)
- **UDP-V2** — Extended photoelectric protocol with additional control fields
- **Radar Protocol 1 & 2** — Custom binary UDP protocols for radar devices
- **HTTP REST** — Used by electronic investigation and talent devices

## Related Documentation

- [共享资源竞争问题解决方案 (Shared Resource Race Condition Solution)](共享资源竞争问题解决方案.md)

## License

This project is proprietary. All rights reserved.
