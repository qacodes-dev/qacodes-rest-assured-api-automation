# REST Assured API Automation Framework

Intermediate-level REST Assured API automation framework in **Java 17 + Maven + JUnit 5 + Allure**, testing the [Restful Booker](https://restful-booker.herokuapp.com) API. Built as a portfolio project demonstrating layered architecture, reusable specs, cookie-based auth, and positive/negative/schema test coverage with green GitHub Actions CI.

---

## Tech Stack

| Tool | Version | Role |
|------|---------|------|
| Java | 17 | Language |
| Maven | 3.x | Build & dependency management |
| REST Assured | 5.4.0 | HTTP client & assertion DSL |
| JUnit 5 | 5.10.3 | Test framework |
| Allure | 2.27.0 | Test reporting |
| Jackson | 2.17.1 | JSON serialisation/deserialisation |
| AssertJ | 3.26.0 | Fluent assertions |
| AspectJ Weaver | 1.9.22.1 | Enables Allure `@Step` lifecycle |
| SLF4J Simple | 2.0.13 | Quiets REST Assured verbose logs |

---

## API Under Test

**Base URL:** `https://restful-booker.herokuapp.com`

Created by [Mark Winteringham](https://www.mwtestconsultancy.co.uk/) as a deliberate-bug practice API. Key behaviors to know:

| Endpoint | Method | Auth | Response |
|----------|--------|------|----------|
| `/ping` | GET | None | **201** (not 200) |
| `/auth` | POST | None | 200 + `{"token": "..."}` |
| `/booking` | POST | None | **200** + `{ bookingid, booking: {...} }` |
| `/booking/{id}` | GET | None | 200 + flat booking object |
| `/booking/{id}` | PUT | **Cookie** | 200 + updated flat object |
| `/booking/{id}` | PATCH | **Cookie** | 200 + updated flat object |
| `/booking/{id}` | DELETE | **Cookie** | **201** (not 200/204) |

**Critical notes:**
- Auth on writes uses a **Cookie** (`Cookie: token=<value>`), NOT `Authorization: Bearer`. Sending Bearer returns 403.
- DELETE returns **201**, not 200 or 204.
- The API runs on Heroku and can cold-start — the test suite polls `/ping` for up to 30s before running.

---

## Test Scenarios Covered

### AuthTests (3 tests)
- Valid credentials → 200 + non-empty token
- Invalid credentials → 200 + `{"reason":"Bad credentials"}` (API quirk: no 401)
- Missing credentials → 200 + reason field

### BookingCrudTests (7 tests)
- Create booking → 200 + bookingid + echoed fields
- Get booking by ID → 200 + flat object (no wrapper, no bookingid in body)
- Get all bookings → 200 + created ID appears in list
- Full update (PUT) with cookie auth → 200 + updated fields
- Partial update (PATCH) with cookie auth → 200
- Delete → **201**
- Get after delete → 404

### BookingNegativeTests (7 tests)
- Create with missing firstname → 200 (API quirk: no validation)
- Create with invalid dates → 200 (API quirk: no date-range check)
- Update without auth → 403
- Delete without auth → 403
- Update with Bearer header → 403 (documents the cookie-only requirement)
- Partial update without auth → 403
- Get non-existing ID → 404

### BookingSchemaTests (4 tests)
- GET /booking/{id} validates against `booking-response-schema.json`
- PUT /booking/{id} validates against `booking-response-schema.json`
- PATCH /booking/{id} validates against `booking-response-schema.json`
- Auth bad-credentials validates against `error-response-schema.json`

---

## Framework Architecture

```
┌─────────────────────────────────────────────────────────┐
│  Test Layer  (tests/)                                   │
│  AuthTests · BookingCrudTests · BookingNegativeTests    │
│  BookingSchemaTests  ← extend BaseApiTest               │
├─────────────────────────────────────────────────────────┤
│  Base Layer  (base/BaseApiTest)                         │
│  @BeforeAll: cold-start gate, timeouts, token cache     │
├───────────────────┬─────────────────────────────────────┤
│  Client Layer     │  Utility Layer                      │
│  AuthClient       │  TokenManager (lazy, cached)        │
│  BookingClient    │  DataGenerator (unique payloads)    │
│                   │  JsonUtils (Jackson + resources)    │
├───────────────────┼─────────────────────────────────────┤
│  Spec Layer       │  Model Layer                        │
│  RequestSpecs     │  BookingRequest (send)              │
│  ResponseSpecs    │  BookingResponse (GET/PUT flat)     │
│                   │  CreateBookingResponse (POST wrap)  │
│                   │  AuthRequest · AuthResponse         │
├───────────────────┴─────────────────────────────────────┤
│  Config Layer                                           │
│  ConfigReader (properties + env-var + system-property)  │
│  Environment enum                                       │
└─────────────────────────────────────────────────────────┘
```

---

## How Authentication Works

Restful Booker uses a custom token scheme — **NOT standard Bearer auth**:

```java
// 1. Get token
POST /auth  { username, password } → { token: "abc123" }

// 2. Use it as a Cookie on every write operation
Cookie: token=abc123
```

```java
// REST Assured example — correct
given().cookie("token", token).put("/booking/1", body)

// WRONG — returns 403
given().header("Authorization", "Bearer " + token).put("/booking/1", body)
```

`TokenManager` caches the token for the test run so we only authenticate once.

---

## How to Run Tests

```bash
# Run all tests
mvn clean test

# Run a specific test class
mvn clean test -Dtest=BookingCrudTests

# Run against a different API endpoint
mvn clean test -Dbase.url=http://localhost:3001

# With verbose output
mvn clean test -Dsurefire.useFile=false
```

---

## How to View Reports

```bash
# Generate and serve the Allure report (opens in browser)
mvn allure:serve

# Generate only (static output in target/site/allure-maven-plugin/)
mvn allure:report
```

The Allure report shows:
- Request/response bodies attached to each test (via `AllureRestAssured` filter)
- `@Step` annotations from test code shown as sub-steps
- Pass/fail breakdown by test class

---

## Test Data Strategy

- All test data is generated dynamically via `DataGenerator` with random UUID-based names and random prices, so tests never depend on a specific ID or collide with each other on the shared public API.
- JSON files in `src/test/resources/testdata/` demonstrate the data-file pattern but the tests primarily use `DataGenerator` directly for flexibility.
- Each test creates its own booking and cleans up in `@AfterEach` — tests are independent.

---

## CI/CD Setup

GitHub Actions workflow (`.github/workflows/rest-assured-tests.yml`):
1. Triggers on push and pull request to `main`
2. Checks out code and sets up Temurin JDK 17
3. Caches `~/.m2` to speed up subsequent runs
4. Runs `mvn -B clean test`
5. Always uploads `allure-results` and `surefire-reports` as artifacts (even on failure)

No secrets needed — the Restful Booker demo credentials (`admin`/`password123`) are public. A comment in the workflow explains how to swap in GitHub Secrets for real projects.

---

## Known Limitations

- **Shared public API** — Restful Booker at `restful-booker.herokuapp.com` is a shared instance. Any user can modify or delete bookings. Tests create fresh data and clean up, but a simultaneous heavy load from other users could occasionally cause flakes.
- **Heroku cold starts** — The API can sleep and take 5–30s to wake. The `/ping` gate in `BaseApiTest` handles this.
- **Deliberate API bugs** — Several endpoints intentionally misbehave (no 4xx for invalid input, `201` on DELETE). Tests document and assert the actual behavior rather than the ideal behavior.
- **totalprice float precision** — The API may lose float precision on `totalprice`. Tests use integers.
- **No test isolation for the ID list** — `GET /booking` returns all bookings from all users. The "get all" test creates its own booking and searches for that specific ID.

---

## What I Learned

1. **Always probe first** — The Restful Booker API has surprising non-standard behaviors (201 on DELETE, 200 on bad auth). Testing against the actual API before writing assertions saved significant rework.
2. **Cookie auth vs Bearer auth** — Real-world APIs sometimes use non-standard token schemes. The framework explicitly documents this gotcha.
3. **Model shape asymmetry** — The POST create response wraps the booking under a `booking` key, while GET returns it flat. Splitting `CreateBookingResponse` and `BookingResponse` keeps deserialization clean.
4. **Cold-start resilience** — A polling health gate in `BaseApiTest` is a simple but effective way to prevent CI flakes from Heroku sleeps.
5. **Layered architecture pays off** — Changing the auth scheme or base URL requires edits in one place only.

---

## Next Improvements

- Add parameterized tests (`@ParameterizedTest`) for boundary values on `totalprice` and date fields
- Integrate Allure TestOps or GitHub Pages for persistent report hosting
- Add contract testing with Pact to catch API breaking changes early
- Add a test for concurrent booking creation to verify ID uniqueness
- Expand schema validation to cover the create-response shape (`CreateBookingResponse`)
