# Ozan Electronics

An online electronics shop. It manages its own devices (laptops, phones, monitors) and also shows accessories from an external supplier, the partner application **Murat Accessories**.

| | |
|---|---|
| Student ID | 79789 |
| Partner's student ID | 79865 |
| This application | https://electronics-store-api-xmwl.onrender.com |
| Partner's application | https://accessories-supplier-api.onrender.com |
| Partner's repository | https://github.com/murat79865/accessories-supplier-api |

## Features

- Create, read, update and delete the application's own products in the web interface and through REST.
- Own PostgreSQL database. The partner's database is never accessed.
- The backend reads the partner's products from the partner's REST API.
- "Our products" and "External supplier products" are separate, labelled sections.
- If the partner does not answer within 8 seconds, local products keep working. The page shows the last known supplier data with its time, or "Supplier unavailable" when there is none, and tries again automatically.

**Technology:** Java 21, Spring Boot, Spring Data JPA, PostgreSQL. The web interface is HTML, CSS and JavaScript that calls this application's REST API.

## Architecture

```mermaid
flowchart LR
  subgraph A["Ozan Electronics (student 79789)"]
    UA["Browser UI (HTML + JavaScript)"] --> BA["Spring Boot backend"]
    BA --> DA[("PostgreSQL A")]
  end
  subgraph B["Murat Accessories (student 79865)"]
    UB["Web interface"] --> BB["Spring Boot backend"]
    BB --> DB[("PostgreSQL B")]
  end
  BA -- "GET /api/products (JSON)" --> BB
  BB -- "GET /api/products (JSON)" --> BA
```

`/api/products` returns only the application's own products, so the two applications can never call each other in a loop.

## REST API

| Method | Path | Description | Success | Errors |
|---|---|---|---|---|
| GET | `/api/products` | All own products, optional `?category=` | 200 | |
| GET | `/api/products/{id}` | One product | 200 | 404 |
| POST | `/api/products` | Create a product | 201 | 400, 409 |
| PUT | `/api/products/{id}` | Replace a product | 200 | 400, 404, 409 |
| DELETE | `/api/products/{id}` | Delete a product | 204 | 404 |
| GET | `/api/external/products` | Partner's products, retrieved by this backend | 200 | |
| GET | `/api/info` | Application status, without database access | 200 | |

CORS is open for `GET` requests, so pages from other domains can read the API.

Both applications return the same product format. Fields that only one application has are inside `attributes`.

### Create a product

```bash
curl -X POST https://electronics-store-api-xmwl.onrender.com/api/products \
  -H "Content-Type: application/json" \
  -d '{
  "sku": "EL-2001",
  "name": "Smart Watch",
  "description": "Fitness watch with GPS",
  "category": "Wearables",
  "price": 599.00,
  "stock": 7,
  "brand": "Orbit",
  "warrantyMonths": 24
}'
```

Response `201 Created`:

```json
{
  "id": 6,
  "sku": "EL-2001",
  "name": "Smart Watch",
  "description": "Fitness watch with GPS",
  "category": "Wearables",
  "price": 599.00,
  "currency": "PLN",
  "stock": 7,
  "attributes": { "brand": "Orbit", "warrantyMonths": 24 },
  "source": { "studentId": "79789", "application": "Ozan Electronics" }
}
```

`GET /api/products` returns an array of these objects. `PUT /api/products/{id}` takes the same body as `POST`.

### Read the partner's products

```bash
curl https://electronics-store-api-xmwl.onrender.com/api/external/products
```

```json
{
  "status": "AVAILABLE",
  "message": "Live data from the partner API",
  "fetchedAt": "2026-12-27T21:25:44.096Z",
  "products": [
    { "id": 1, "sku": "AC-2001", "name": "Slim Case X5", "description": "Shock-absorbing phone case",
      "category": "Cases", "price": 79.00, "currency": "PLN", "stock": 60,
      "attributes": { "compatibleWith": "Phone X5", "color": "Graphite" },
      "source": { "studentId": "79865", "application": "Murat Accessories" } }
  ]
}
```

`status` is `AVAILABLE`, `STALE` (partner is down, last known data), `UNAVAILABLE` (partner is down, no earlier data) or `NOT_CONFIGURED`.

### Errors

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fields": { "price": "must be greater than or equal to 0.01" }
}
```

## Run locally

Requires Java 21, Maven and Docker.

```bash
docker compose up -d
mvn spring-boot:run
```

Open http://localhost:8080. Sample products are added on the first start.

To connect a locally running partner application, set its address first:

```bash
PARTNER_API_URL=http://localhost:8081 mvn spring-boot:run
```

Run the tests with `mvn test`. They do not need Docker.

## Deployment

The application runs as a Docker web service on Render, with a PostgreSQL database on Neon.

| Variable | Value |
|---|---|
| `DATABASE_URL` | Connection string of this application's database |
| `PARTNER_API_URL` | `https://accessories-supplier-api.onrender.com` |

The free server sleeps after 15 minutes without traffic, and the first request then takes longer. Both applications call each other's `/api/info` every 10 minutes to stay awake.

The API has no login, because the assignment does not require one. Anyone with the address can change the sample data.

## Screenshots

Local and external data:

![Local and external products](docs/local-and-external.png)

Adding a product:

![Product form](docs/add-product.png)

The partner is unavailable, local products still work:

![Partner unavailable](docs/partner-unavailable.png)
