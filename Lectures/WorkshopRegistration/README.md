# Workshop Registration

Standalone Spring Boot solution for the Lecture 27 exercise. The project uses Java 25 and Maven.

## Run in IntelliJ

1. Open this folder as a Maven project and select JDK 25.
2. Run `WorkshopApplication`.
3. Open `workshop-requests.http` and run the requests in order. The app uses port 8082.
4. To reset the demo, restart the app. The default H2 database is in memory and starts with two empty workshops.

Follow the Java packages in this order: `entity`, `repository`, `service`, then `controller`. The registration service locks the workshop row inside a transaction so only one request can take the last place.

## MySQL profile

Create a separate practice schema. Activate the `mysql` Spring profile and set `WORKSHOP_DB_URL`, `WORKSHOP_DB_USER`, and `WORKSHOP_DB_PASSWORD` in the IntelliJ run configuration. Spring runs the same table schema and MySQL seed script on startup. Existing registrations persist in MySQL across restarts.

## Tests

Run `./mvnw.cmd test` on Windows or `./mvnw test` on macOS/Linux. The tests cover the API contract and concurrent requests for the last place.
