# REST Assured API Automation Framework

The framework tests the free public **Restful Booker API**:

- Health check
- Authentication
- Get booking IDs
- Create booking
- Read booking by ID
- Full update using token
- Partial update using token
- Delete booking
- Negative authorization check
- JSON schema contract validation
- Excel-driven test data

---

## Tech Stack

| Tool | Purpose |
|---|---|
| Java 21 | Programming language/runtime |
| Gradle | Build tool |
| REST Assured | API automation library |
| JUnit 5 | Test runner |
| Apache POI | Excel test data reader |
| Allure | Test reporting |
| GitHub Actions | CI pipeline |

---

## Project Structure

```text
rest-assured-api-framework
├── src/test/java/com/restassured/api
│   ├── base          # Config and request specification
│   ├── clients       # API client classes
│   ├── models        # Request/response POJOs/records
│   ├── tests         # Test classes
│   └── utils         # Excel reader and data mapper
├── src/test/resources
│   ├── config        # Environment config
│   ├── data          # Excel test data
│   └── schemas       # JSON schema files
├── .github/workflows # CI workflow
├── build.gradle
└── README.md
```

---

## Prerequisites

Install:

1. Java 21+
2. Gradle 8+ or 9+

Check installation:

```bash
java -version
gradle -v
```

---

## How to Run

From the project root:

```bash
gradle clean test
```

Run smoke tests only:

```bash
gradle clean smokeTest
```

Run regression tests only:

```bash
gradle clean regressionTest
```

---

## Test Report

After running tests, open:

```text
build/reports/tests/test/index.html
```

---

## Config File

Main config file:

```text
src/test/resources/config/test.properties
```

Default values:

```properties
baseUrl=https://restful-booker.herokuapp.com
adminUsername=admin
adminPassword=password123
requestTimeoutMs=15000
```

The framework also supports command-line override:

```bash
gradle clean test -DbaseUrl=https://restful-booker.herokuapp.com
```

---

