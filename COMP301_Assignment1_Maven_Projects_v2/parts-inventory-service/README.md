# Parts Inventory Service (instructor project)

Fully implemented Spring Boot 4.2.0 / Java 21 Maven application. No database, Docker or external dependency.

Run with `mvn spring-boot:run` (port 8081).

- `GET /api/parts`
- `GET /api/parts/{id}` → `{id, partName, unitPrice, availableQuantity}`
- `GET /api/parts/{id}/availability?quantity=2` → `{partId, requestedQuantity, availableQuantity, available}`

Fixed dataset: 101 Oil Filter 250.00 qty 20; 102 Air Filter 450.00 qty 12; 103 Brake Pad Set 1200.00 qty 8; 104 Spark Plug 180.00 qty 30; 105 Engine Belt 850.00 qty 0. Unknown part returns 404.

Quick test: `curl http://localhost:8081/api/parts/101` and `curl "http://localhost:8081/api/parts/105/availability?quantity=1"`. Start this service before the student application. Do not change API names or port.
