# Land Route Service

Spring Boot service that finds the shortest land route between two countries using ISO 3166-1 alpha-3 codes (e.g. `CZE`, `ITA`). Country border data is loaded from the [mledoze/countries](https://github.com/mledoze/countries) dataset at startup.

## Requirements

- Java 26
- Maven 3.9+ (or use the included `./mvnw` wrapper)
- Network access on first startup (to download country data)

## Build

```bash
./mvnw clean package
```

## Run

```bash
./mvnw spring-boot:run
```

## Example

```bash
curl http://localhost:8080/routing/CZE/ITA
```

Response:

```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

Invalid or unknown codes, invalid format (not exactly 3 letters), and unreachable routes all return HTTP 400:

```json
{
  "message": "…"
}
```

## Algorithm

The service builds an in-memory undirected graph from `cca3` codes and land `borders`, then runs breadth-first search to find a shortest route. Time complexity is **O(V + E)** per query after the graph is built.

## Configuration

| Property | Default |
|----------|---------|
| `countries.data.url` | `https://raw.githubusercontent.com/mledoze/countries/master/countries.json` |
