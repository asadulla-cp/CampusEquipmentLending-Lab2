# Campus Equipment Lending · Lab 02

A Spring Boot directory for campus lending desks and their equipment. Each listing represents one physical unit. A desk may own many units, and every unit must have a desk.

## Run from VS Code

Open the directory containing `pom.xml` in VS Code, then open **Terminal → New Terminal**. Use a JDK with both `java` and `javac`. Java 17 and 21 are suitable. The project targets Java 17 and uses Spring Boot 4.2.1. The Maven wrapper downloads Maven and project dependencies on first use.

```bash
java -version
javac -version
chmod +x mvnw
./mvnw clean verify
./mvnw spring-boot:run
```

On Windows use `.\mvnw.cmd` in place of `./mvnw` and skip `chmod`. To run the packaged application after verification, use `java -jar target/campus-equipment-lending-0.0.1-SNAPSHOT.jar`. Start one instance at a time.

Open [the profiles endpoint](http://localhost:8080/api/profiles). A fresh database returns `[]`. There is no home page. Stop the server with Ctrl+C.

## Database

By default, H2 writes to `./data/campus.mv.db` under the working directory. Hibernate updates the schema on startup. The application creates tables automatically. Restart from the same directory to use the same file. The test configuration in `src/test/resources/application.properties` uses a separate in-memory H2 database with a fresh schema.

## API

All routes start at `http://localhost:8080`. Send JSON with `Content-Type: application/json`. Replace the braces in paths with generated IDs.

| Action | Desk | Equipment | Success |
| --- | --- | --- | --- |
| Create | POST `/api/profiles` | POST `/api/listings` | 201 |
| List | GET `/api/profiles` | GET `/api/listings` | 200 |
| Read | GET `/api/profiles/{id}` | GET `/api/listings/{id}` | 200 |
| Replace | PUT `/api/profiles/{id}` | PUT `/api/listings/{id}` | 200 |
| Update selected fields | PATCH `/api/profiles/{id}` | PATCH `/api/listings/{id}` | 200 |
| Exact tag search | GET `/api/profiles/search?tag=MeDiA` | GET `/api/listings/search?tag=CaMeRa` | 200 |
| List a desk's units | — | GET `/api/listings/by-owner/{ownerId}` | 200 |

### Request and response decisions

* Each entity has separate `CreateRequest`, `ReplaceRequest`, `PatchRequest` and `Response` Java records in the `dto` package. Controllers validate input and delegate to transactional services. Services load owners, enforce uniqueness and map entities to responses.
* A desk takes `name`, `email`, `summary` and `tags`. An item takes `name`, `description`, `tags` and `ownerId`. Responses add the generated `id`. An item returns the owner's ID without embedding its JPA entity. The database enforces a non-null foreign key.
* POST and PUT require all editable fields. PUT preserves the generated ID. PATCH accepts a subset. Omitted fields and explicit JSON `null` leave stored values unchanged. An empty PATCH is a no-op. A supplied tag array replaces the whole set. A supplied `ownerId` must identify an existing profile.
* Supply a valid contact email of up to 254 characters for a desk. Both resources require at least one nonblank tag. Tags are trimmed, lowercased, deduplicated and returned in sorted order. JPQL searches bind the tag parameter and compare the complete tag ignoring case.
* Contact emails are stored in lowercase with a unique database constraint. Reusing the current desk's email is valid. Using another desk's email returns 409.
* Invalid field values and incomplete PUT requests return 400. A missing record or owner returns 404. An existing desk with no listings and searches with no matches return 200 with `[]`.

## Try the lab example

**Postman** — Import `Lab02.postman_collection.json` and run all 22 requests in order on localhost. The collection stores `deskId` and `itemId` from the create responses. Its last seven requests check expected errors. Each run creates a new desk with a timestamped email and adds a camera to it. Use the generated IDs for restart checks.

**Terminal** — Alternatively, run these examples in a second terminal. Replace the two example IDs with the IDs actually returned. If the example desk already exists, reuse its ID or change the email.

```bash
api=http://localhost:8080/api
curl -i -X POST "$api/profiles" -H 'Content-Type: application/json' \
  -d '{"name":"Media Lab Lending Desk","email":"media-desk@example.test","summary":"Camera and audio equipment","tags":["media"]}'

deskId=1
curl -i -X POST "$api/listings" -H 'Content-Type: application/json' \
  -d '{"name":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera"],"ownerId":'"$deskId"'}'

itemId=1
curl "$api/profiles/search?tag=MeDiA"
curl "$api/listings/search?tag=CaMeRa"
curl "$api/listings/by-owner/$deskId"

curl -i -X PUT "$api/listings/$itemId" -H 'Content-Type: application/json' \
  -d '{"name":"Camera CAM-014","description":"Camera and tripod","tags":["camera","video"],"ownerId":'"$deskId"'}'
curl -i -X PATCH "$api/listings/$itemId" -H 'Content-Type: application/json' \
  -d '{"description":"Camera, tripod and bag","ownerId":null}'
curl "$api/listings/$itemId"
```

For IDs of 1, the last GET returns the following JSON. Only the description changed in the PATCH.

```json
{
  "id": 1,
  "name": "Camera CAM-014",
  "description": "Camera, tripod and bag",
  "tags": ["camera", "video"],
  "ownerId": 1
}
```

To check persistence, stop and restart the server from the same directory with the same database. Repeat the final GET and the owner lookup. Both should still return the updated listing.

## Verification results

Verified the application at `b86790d` with OpenJDK 21, Maven 3.9.9 and Java 17 as the compilation target.

| Check | Observed result |
| --- | --- |
| Maven clean verify | All 9 tests passed (8 API tests and 1 context test). No failures, errors or skipped tests. |
| Collection replay against the running JAR | All 22 requests passed their assertions, including 400 for invalid input, 404 for missing records and owners, and 409 for a duplicate email with different capitalization. |
| PATCH | Updating the camera description preserved its name, tags and owner. A null email left the desk email unchanged. |
| H2 restart | After restarting the JAR, the updated desk and camera were retrievable by ID, by mixed-case tags and through the owner lookup. |

The HTTP checks used a local runner to execute the collection requests and assertions against the packaged application. The Maven tests use MockMvc and a separate in-memory database.
