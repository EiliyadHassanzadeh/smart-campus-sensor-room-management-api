# Smart Campus Sensor & Room Management API

This project is a coursework-ready Java JAX-RS REST API built with Jersey and Maven. It follows the brief requirements closely:

- JAX-RS only
- no Spring Boot
- no database
- in-memory storage using Java collections
- versioned API root at `/api/v1`
- room management
- sensor management
- nested sensor readings
- custom exception handling
- request/response logging filters

## Project Structure

```text
pom.xml
src/main/java/uk/ac/westminster/smartcampus/config/SmartCampusApplication.java
src/main/java/uk/ac/westminster/smartcampus/config/Main.java
src/main/java/uk/ac/westminster/smartcampus/model/Room.java
src/main/java/uk/ac/westminster/smartcampus/model/Sensor.java
src/main/java/uk/ac/westminster/smartcampus/model/SensorReading.java
src/main/java/uk/ac/westminster/smartcampus/repository/InMemoryStore.java
src/main/java/uk/ac/westminster/smartcampus/resource/DiscoveryResource.java
src/main/java/uk/ac/westminster/smartcampus/resource/RoomResource.java
src/main/java/uk/ac/westminster/smartcampus/resource/SensorResource.java
src/main/java/uk/ac/westminster/smartcampus/resource/SensorReadingResource.java
src/main/java/uk/ac/westminster/smartcampus/exception/...
src/main/java/uk/ac/westminster/smartcampus/filter/ApiLoggingFilter.java
src/main/java/uk/ac/westminster/smartcampus/dto/...
```

## Run Instructions

### NetBeans

1. Open NetBeans.
2. Choose `File -> Open Project`.
3. Select this folder: `/Users/eiliyad/Desktop/2026-04-21-files-mentioned-by-the-user-5cosc022w`
4. Let NetBeans load the Maven project.
5. If asked for a JDK, choose JDK 17 or newer.
6. Open `src/main/java/uk/ac/westminster/smartcampus/config/Main.java`.
7. Run the `Main` class.
8. Test the API at `http://localhost:8080/api/v1`

### Terminal

```bash
cd /Users/eiliyad/Desktop/2026-04-21-files-mentioned-by-the-user-5cosc022w
"/Applications/Apache NetBeans.app/Contents/Resources/netbeans/java/maven/bin/mvn" exec:java -Dexec.mainClass=uk.ac.westminster.smartcampus.config.Main
```

## Main Endpoints

- `GET /api/v1`
- `GET /api/v1/rooms`
- `POST /api/v1/rooms`
- `GET /api/v1/rooms/{roomId}`
- `DELETE /api/v1/rooms/{roomId}`
- `GET /api/v1/sensors`
- `GET /api/v1/sensors?type=CO2`
- `POST /api/v1/sensors`
- `GET /api/v1/sensors/{sensorId}`
- `GET /api/v1/sensors/{sensorId}/readings`
- `POST /api/v1/sensors/{sensorId}/readings`

## Sample curl Commands

```bash
curl -i http://localhost:8080/api/v1
```

```bash
curl -i http://localhost:8080/api/v1/rooms
```

```bash
curl -i -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"BUS-105","name":"Business Seminar Room","capacity":55}'
```

```bash
curl -i http://localhost:8080/api/v1/rooms/BUS-105
```

```bash
curl -i -X DELETE http://localhost:8080/api/v1/rooms/BUS-105
```

```bash
curl -i -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

```bash
curl -i -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"TEMP-999","type":"Temperature","status":"ACTIVE","currentValue":22.1,"roomId":"LIB-301"}'
```

```bash
curl -i -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"TEMP-998","type":"Temperature","status":"ACTIVE","currentValue":22.1,"roomId":"MISSING-ROOM"}'
```

```bash
curl -i "http://localhost:8080/api/v1/sensors?type=CO2"
```

```bash
curl -i http://localhost:8080/api/v1/sensors/TEMP-001/readings
```

```bash
curl -i -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":23.7}'
```

```bash
curl -i -X POST http://localhost:8080/api/v1/sensors/OCC-101/readings \
  -H "Content-Type: application/json" \
  -d '{"value":20}'
```


## Coursework Report Answers

### Part 1

**1.1 JAX-RS lifecycle and shared in-memory data**

JAX-RS resources are request-scoped by default, which means a new resource instance is usually created for each HTTP request. Because of this, storing shared application data inside individual resource instance fields would be unsafe and unreliable, as the data would not be consistently shared across requests. In this project, shared state is stored centrally in `InMemoryStore`, which is implemented as a singleton-style shared object for the running application.

This design allows the data to persist while the API is running and makes it available to all requests. To reduce concurrency problems, the main collections use `ConcurrentHashMap`, and updates to shared lists are synchronized where necessary. I chose this approach because it keeps the API simple while still making the shared data safer to use.


**1.2 Discovery endpoint and HATEOAS**

The discovery endpoint at `GET /api/v1` returns JSON metadata including the API name, version, contact details, and resource collection links. This helps clients understand the API entry point without needing to guess routes manually.

I used this discovery endpoint so a client can quickly see the main API links without relying only on external documentation. This makes the API more self-describing and easier for client developers to use compared with relying only on separate documentation.

### Part 2

**2.1 Returning IDs versus full objects**

Returning only IDs can reduce response size and save bandwidth, especially when collections are large. It can also make responses simpler if the client only needs references. However, returning full objects is often more convenient for the client because it avoids extra requests to fetch details.

For this coursework, I returned full room objects because they were easier to test, easier to demonstrate, and more useful during normal API use. The trade-off is slightly larger payload size, but the benefit is better usability and less client-side work.

**2.2 DELETE idempotency**

DELETE is considered idempotent because repeating the same request should not keep changing the server state after the first successful change. In this project, if a room is deleted successfully once, repeating the same DELETE would not delete it again because it no longer exists.

For example, if I delete `BUS-105` once, the room is removed successfully. Repeating the request later would return a not found response, but the server state would remain the same. This means the operation is still idempotent.

### Part 3

**3.1 `@Consumes(MediaType.APPLICATION_JSON)` and media type mismatch**

The POST methods use `@Consumes(MediaType.APPLICATION_JSON)` so that the API only accepts JSON request bodies for those operations. This makes the contract clear and ensures the server expects a consistent request format.

If a client sends a different content type, such as `text/plain` or `application/xml`, JAX-RS will reject it because it does not match the declared `@Consumes` media type. In practice, this usually results in `415 Unsupported Media Type`. I think this is useful because it makes the API rules clearer and stops unsupported formats from being processed.

**3.2 Query parameters versus path parameters for filtering**

Query parameters are better for filtering collections because they describe optional search criteria rather than identifying one fixed resource. In this API, `GET /api/v1/sensors?type=CO2` means the client wants the sensors collection filtered by type.

A path parameter is more suitable for identifying a specific resource, for example `/api/v1/rooms/LIB-301`. I used query parameters here because they make more sense for filtering a collection than using another path segment.

### Part 4

**4.1 Why a sub-resource locator was used**

A sub-resource locator was used for `/api/v1/sensors/{sensorId}/readings` so that reading-related operations are delegated to a separate `SensorReadingResource` class. This improves separation of concerns because the main sensor resource handles sensor operations, while the reading resource handles nested reading history and creation.

This made the code easier for me to organise and easier to explain in the coursework. In larger APIs, this approach helps prevent one resource class from becoming too large or difficult to manage.

**4.2 Historical readings and parent sensor consistency**

The readings endpoint supports both retrieving the reading history and creating new readings for a specific sensor. When a new reading is posted successfully, the parent sensor’s `currentValue` is updated to match the latest reading value.

I wanted the sensor history and the current sensor value to stay consistent with each other. It also makes the API more realistic because the sensor’s current value always reflects the most recent reading.

### Part 5

**5.1 Why `422 Unprocessable Entity` is more accurate than `404 Not Found`**

When a client sends valid JSON to create a sensor but includes a `roomId` that does not exist, the route itself is valid and the request body is structurally valid. The problem is that the linked resource reference inside the JSON is invalid.

For that reason, I think `422 Unprocessable Entity` is a better choice than `404 Not Found` in this case. A `404` usually means the requested endpoint itself does not exist, whereas here the endpoint exists but the submitted data cannot be processed correctly.

**5.2 Cybersecurity risk of exposing Java stack traces**

Exposing raw Java stack traces to API clients is a security risk because it reveals internal technical details about the system. This may include class names, package names, framework details, file structure, and exception behaviour.

An attacker could use that information to learn more about the application and look for weaknesses. In this project, custom exception mappers and a global exception mapper return controlled JSON error responses instead of leaking internal server details.

**5.3 Why filters are better than manual logging**

Filters are better than manual logging because logging is a cross-cutting concern that applies to many endpoints. If logging were written manually in every resource method, the code would become repetitive and harder to maintain.

I used `ContainerRequestFilter` and `ContainerResponseFilter` so the logging stays in one place instead of being repeated in every resource method. In this API, the filter logs the HTTP method, URI, and final status code for every request and response automatically.
