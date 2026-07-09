# Weather Information Service

A backend-only Spring Boot service that fetches current weather for a city from
[WeatherAPI.com](https://www.weatherapi.com/docs/), caches it locally, and serves
subsequent requests within a 1-minute window straight from local storage.

## Tech Stack

- Java 25
- Spring Boot 3.4 (Web, Data JPA, Validation)
- Gradle
- H2 (file-based, persistent storage on disk at `./data/weatherdb`)

## How caching works

1. Client calls `GET /api/weather?city=Dhaka`.
2. If a row for that city already exists **and** was fetched less than 60 seconds ago,
   the service returns that row directly — **no external API call is made**.
3. Otherwise, the service calls WeatherAPI.com's `current.json` endpoint, upserts the
   result into the `weather_data` table with a fresh timestamp, and returns it.

The TTL is configurable via `weather.cache.ttl-seconds` in `application.yml` (default `60`).

## API

### `GET /api/weather`

Returns current weather for a city.

**Query parameters**

| Name | Type   | Required | Notes                                             |
|------|--------|----------|----------------------------------------------------|
| city | string | yes      | Letters, spaces, or hyphens only, must not be blank |

**Success response — `200 OK`**

```json
{
  "city": "Dhaka",
  "latitude": 23.7,
  "longitude": 90.38,
  "temperatureCelsius": 31.0,
  "windKmh": 11.2,
  "humidity": 70.0,
  "source": "LIVE"
}
```

`source` is `"LIVE"` when the data was just fetched from WeatherAPI.com, or `"CACHE"`
when served from local storage within the 1-minute window.

**Error responses**

| Status | Cause                                             |
|--------|----------------------------------------------------|
| 400    | Missing/blank `city`, or invalid characters         |
| 404    | WeatherAPI.com could not resolve the given city     |
| 502    | Upstream (WeatherAPI.com) call failed unexpectedly  |

Example error body:

```json
{
  "timestamp": "2026-07-09T10:15:30Z",
  "status": 404,
  "error": "Not Found",
  "message": "No weather data found for city: Atlantis"
}
```

## Setup & Running

0. Generate the Gradle wrapper jar once (not included in this bundle since it's a binary
   downloaded from Gradle's distribution server). From the project root, using your local
   Gradle install:

   ```bash
   gradle wrapper --gradle-version 8.12
   ```

   This creates `gradlew`, `gradlew.bat`, and `gradle/wrapper/gradle-wrapper.jar`. After that,
   use `./gradlew` (or `gradlew.bat` on Windows) for everything below.

1. Create a free account at [weatherapi.com](https://www.weatherapi.com/) and copy your API key.
2. Set the key as an environment variable (never commit it):

   ```bash
   export WEATHER_API_KEY=your_key_here      # macOS/Linux
   set WEATHER_API_KEY=your_key_here         # Windows cmd
   $env:WEATHER_API_KEY="your_key_here"      # Windows PowerShell
   ```

   Or copy `.env.example` to `.env` and load it with your preferred tool — `.env` is gitignored.

3. Run the app:

   ```bash
   ./gradlew bootRun
   ```

4. Call it:

   ```bash
   curl "http://localhost:8080/api/weather?city=Dhaka"
   ```

## API key security

- The key is **never hardcoded**. It's injected at runtime via the `WEATHER_API_KEY`
  environment variable and referenced in `application.yml` as `${WEATHER_API_KEY}`.
- `.gitignore` excludes `.env`, `application-local.yml`, and the local H2 `data/` directory,
  so neither the key nor cached data can accidentally be committed.

## Persistent storage

Weather data is stored in a file-based H2 database (`./data/weatherdb.mv.db`), so it
survives application restarts. Swap the `datasource` block in `application.yml` for an
Oracle connection if you'd rather point this at a local Oracle instance — the JPA
entity/repository layer doesn't need to change.

## Running tests

```bash
./gradlew test
```

## Pushing to GitHub

```bash
git init
git add .
git commit -m "Weather information service"
git branch -M main
git remote add origin https://github.com/<your-username>/weather-info-service.git
git push -u origin main
```
