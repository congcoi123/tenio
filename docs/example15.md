# Example 15 · Spring Boot leaderboard

One Java 21 application serves a Spring MVC API on port 8080 and TenIO TCP on port 8032. Both listeners bind to localhost. A Spring Data JPA repository stores score submissions in a file-backed H2 database at `./data/leaderboard.mv.db`.

## Build and run

Use Java 21. When building TenIO from source, follow the [local installation steps](../README.md#framework-integration-examples). Build from [`integrations/example15`](../integrations/example15). Stop any other examples using port 8032 first.

```sh
mvn clean package
java -jar target/tenio-example15-1.2.1.jar
```

In IntelliJ, import `integrations/example15/pom.xml` and create an **Application** run configuration for `com.tenio.examples.example15.LeaderboardApplication` with JDK 21. In **Run → Edit Configurations**, set **Working directory** to the absolute path of `tenio-examples/integrations/example15`. Leave **Program arguments** empty to use the shipped defaults.

The `tenio.config=configuration.example15.xml` setting in `src/main/resources/example15.properties` resolves relative to the Java process's working directory. To launch from the repository root, set **Program arguments** to `--tenio.config=integrations/example15/configuration.example15.xml`.

## Try both interfaces

| HTTP endpoint | Behavior |
| --- | --- |
| `POST /api/scores` | Adds a score and returns HTTP 201 with a `Location` header |
| `GET /api/scores/{id}` | Reads an entry by ID or returns HTTP 404 |
| `GET /api/leaderboard` | Returns up to 10 scores, highest first, with ties ordered by entry ID |

Submit one score over HTTP and one over TenIO in a second terminal opened in the example directory. The Maven command runs the included SDK client, which logs in, sends command 1, prints the saved ID, and disconnects.

```sh
curl -i -H 'Content-Type: application/json' --data '{"playerName":"Alice","points":25}' http://127.0.0.1:8080/api/scores
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=com.tenio.examples.example15.ScoreClient "-Dexec.args=Bob 42"
curl http://127.0.0.1:8080/api/leaderboard
```

Use the printed SDK ID in `GET /api/scores/{id}` to read that exact entry over HTTP. Restart the server and query the leaderboard again to see the scores persisted by H2.

## How TenIO accesses data

The handlers import `@EventHandler`, `@ClientCommand` and `@Component` from `com.tenio.spring.boot.annotation`. Each annotation registers the class with both Spring and TenIO. The starter reports a startup error if a class uses a Core registration annotation and has no Spring bean.

Spring creates the TenIO handlers and injects `ScoreService` through the command constructor. The same service is injected into the HTTP controller. Spring owns the repository, connection pool and transaction boundaries. The command replies with the generated ID after the service returns and the transaction commits.

| Layer | Responsibility |
| --- | --- |
| Spring MVC controller | Accepts JSON and maps service results to HTTP responses |
| TenIO login and command handler | Identifies the local player, applies per-player request limits and submits points using the logged-in name |
| Transactional service | Validates submissions, writes score entries and returns DTOs |
| Spring Data JPA repository | Persists score entries and queries the top ten in H2 |

Keep JPA behind application services when embedding TenIO in Spring. This also keeps transactions on the thread that calls the service. Here, `ExecutionMode.SESSION` serializes relevant commands for each connection and keeps JDBC calls off TenIO's inline processor. In a standalone TenIO application, the same boundary works with a JDBC-backed service supplied by the application's dependency injection.

Names and scores are client supplied for local demonstration. In a game, derive player identity from authentication and award points from server-validated match results.
