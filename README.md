# Currency Rate Service (WebFlux + R2DBC)

### Run

```bash
./gradlew bootRun
```

Service starts on http://localhost:8080

### Endpoint

- GET `/currency-rates`
  - Response shape:

```json
{
  "fiat": [{"currency":"USD","rate":123.45}],
  "crypto": [{"currency":"BTC","rate":12345.67}]
}
```

### Behavior

- Fetches from two mock APIs:
  - Fiat: `https://github.com/illenko/currencies-mocks` (fiat.json)
  - Crypto: `https://github.com/illenko/currencies-mocks` (crypto.json)
- On success: saves to DB and returns data.
- On failure/timeout: falls back to latest DB values; if none, returns empty arrays.

### Tech

- Spring Boot 3, WebFlux, R2DBC
- H2 (in-memory) via R2DBC

### Config

Edit `src/main/resources/application.properties` to change URLs/timeouts.

```properties
currency.api.fiat=...
currency.api.crypto=...
```
