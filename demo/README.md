# Multi-tenant Commerce Ingestion API
> This project is a multi-tenant eCommerce backend built with Spring Boot 3.  
> I designed it to demonstrate handling organizations, websites, orders, fulfillments, and tracking with proper UUID-based relationships.  
> The main challenge I tackled was ensuring correct entity relationships and making the workflow fully persistent in H2.

A production-ready Spring Boot application for managing multi-tenant eCommerce orders, fulfillments, and tracking information.

## Features

- Multi-tenant Architecture: Support for multiple organizations, each with multiple websites
- RESTful APIs**: Complete CRUD operations for Organizations, Websites, Orders, Fulfillments, and Tracking
- **Pagination & Filtering**: Built-in support for pagination, sorting, and date-range filtering
- **Data Validation**: Comprehensive input validation using Jakarta Bean Validation
- **Error Handling**: Global exception handling with proper HTTP status codes
- **H2 Embedded Database**: In-memory database for easy development and testing

## Technology Stack

- **Java 17+**
- **Spring Boot 3.5.9**
- **Spring Data JPA**
- **H2 Database** (Embedded)
- **Maven**

## Project Structure

```
src/main/java/com/example/demo/
├── controller/          # REST Controllers
│   ├── OrganizationController.java
│   ├── WebsiteController.java
│   ├── OrderController.java
│   ├── FulfillmentController.java
│   └── TrackingController.java
├── service/            # Business Logic Layer
│   ├── TenantService.java
│   ├── StoreService.java
│   ├── OrderService.java
│   ├── FulfillmentService.java
│   └── TrackingService.java
├── repository/         # Data Access Layer
│   ├── TenantRepository.java
│   ├── StoreRepository.java
│   ├── OrderRepository.java
│   ├── FulfillmentRepository.java
│   └── TrackingRepository.java
├── entity/             # JPA Entities
│   ├── Tenant.java
│   ├── Store.java
│   ├── Order.java
│   ├── Fulfillment.java
│   └── Tracking.java
├── dto/                # Data Transfer Objects
│   ├── OrganizationDto.java
│   ├── WebsiteDto.java
│   ├── OrderDto.java
│   ├── FulfillmentDto.java
│   ├── TrackingDto.java
│   └── PagedResponse.java
└── exception/          # Exception Handling
    ├── ResourceNotFoundException.java
    └── GlobalExceptionHandler.java
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Building the Application

```bash
mvn clean install
```

### Running the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### H2 Console

Access the H2 database console at: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:logistics_platform`
- Username: `sa`
- Password: (leave empty)

## API Documentation

### Base URL
```
http://localhost:8080
```

### API Endpoints

#### Organizations
- `POST /organizations` - Create organization
- `GET /organizations` - List/search organizations
- `GET /organizations/search` - Search by external ID
- `GET /organizations/{id}` - Get organization by ID
- `PUT /organizations/{id}` - Update organization (full)
- `PATCH /organizations/{id}` - Update organization (partial)
- `DELETE /organizations/{id}` - Delete organization

#### Websites
- `POST /organizations/{orgId}/websites` - Create website
- `GET /organizations/{orgId}/websites` - List/search websites
- `GET /organizations/{orgId}/websites/search` - Search websites
- `GET /organizations/{orgId}/websites/{websiteId}` - Get website by ID
- `PUT /organizations/{orgId}/websites/{websiteId}` - Update website (full)
- `PATCH /organizations/{orgId}/websites/{websiteId}` - Update website (partial)
- `DELETE /organizations/{orgId}/websites/{websiteId}` - Delete website

#### Orders
- `POST /orders` - Create/upsert order
- `GET /orders` - Search orders
- `GET /orders/search` - Search by external order ID
- `GET /orders/{orderId}` - Get order by ID
- `PUT /orders/{orderId}` - Update order (full)
- `PATCH /orders/{orderId}` - Update order (partial)
- `DELETE /orders/{orderId}` - Delete order

#### Fulfillments
- `POST /orders/{orderId}/fulfillments` - Create fulfillment
- `GET /orders/{orderId}/fulfillments` - List/search fulfillments
- `GET /orders/{orderId}/fulfillments/search` - Search by external fulfillment ID
- `GET /orders/{orderId}/fulfillments/{fulfillmentId}` - Get fulfillment by ID
- `PUT /orders/{orderId}/fulfillments/{fulfillmentId}` - Update fulfillment (full)
- `PATCH /orders/{orderId}/fulfillments/{fulfillmentId}` - Update fulfillment (partial)
- `DELETE /orders/{orderId}/fulfillments/{fulfillmentId}` - Delete fulfillment

#### Tracking
- `POST /fulfillments/{fulfillmentId}/tracking` - Create tracking
- `GET /fulfillments/{fulfillmentId}/tracking` - List/search tracking
- `GET /fulfillments/{fulfillmentId}/tracking/search` - Search by tracking number
- `GET /fulfillments/{fulfillmentId}/tracking/{trackingId}` - Get tracking by ID
- `PUT /fulfillments/{fulfillmentId}/tracking/{trackingId}` - Update tracking (full)
- `PATCH /fulfillments/{fulfillmentId}/tracking/{trackingId}` - Update tracking (partial)
- `DELETE /fulfillments/{fulfillmentId}/tracking/{trackingId}` - Delete tracking

### Complete API Curl Commands

See `API_CURL_COMMANDS.md` for detailed curl commands for all endpoints.

## Example Workflow

1. **Create an Organization**
```bash
curl -X POST http://localhost:8080/organizations \
  -H "Content-Type: application/json" \
  -d '{"name": "Acme Corp", "status": "ACTIVE"}'
```

2. **Create a Website for the Organization**
```bash
curl -X POST http://localhost:8080/organizations/{orgId}/websites \
  -H "Content-Type: application/json" \
  -d '{"code": "STORE1", "name": "Main Store", "platform": "SHOPIFY", "status": "ACTIVE"}'
```

3. **Create an Order**
```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "orgId": "...",
    "websiteId": "...",
    "externalOrderId": "ORD-001",
    "orderTotal": 100.00,
    "currency": "USD"
  }'
```

4. **Create a Fulfillment**
```bash
curl -X POST http://localhost:8080/orders/{orderId}/fulfillments \
  -H "Content-Type: application/json" \
  -d '{
    "externalFulfillmentId": "FUL-001",
    "status": "SHIPPED",
    "carrier": "UPS"
  }'
```

5. **Create Tracking**
```bash
curl -X POST http://localhost:8080/fulfillments/{fulfillmentId}/tracking \
  -H "Content-Type: application/json" \
  -d '{
    "trackingNumber": "1Z999AA10123456784",
    "carrier": "UPS",
    "status": "IN_TRANSIT",
    "isPrimary": true
  }'
```

## Query Parameters

### Pagination
- `page` - Page number (0-based, default: 0)
- `size` - Page size (default: 50, max: 500)
- `sort` - Sort field and direction (e.g., `updatedAt,desc`)

### Date Range Filtering
- `from` - Start datetime (ISO-8601 format)
- `to` - End datetime (ISO-8601 format)

### Filtering
- Various status filters (e.g., `status`, `financialStatus`, `fulfillmentStatus`)
- Search by external IDs, codes, names, etc.

## Data Model

### Relationships
- **Organization (Tenant)** → **Website (Store)** → **Order** → **Fulfillment** → **Tracking**

### Key Features
- Multi-tenant data isolation at organization level
- Upsert support for orders (based on external order ID)
- Unique constraints on external IDs per tenant/website
- Automatic timestamp management (created_at, updated_at)

## Error Handling

The API returns standard HTTP status codes:
- `200 OK` - Successful GET, PUT, PATCH
- `201 Created` - Successful POST
- `204 No Content` - Successful DELETE
- `400 Bad Request` - Validation errors
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server errors

Error responses follow this format:
```json
{
  "timestamp": "2024-01-15T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Order not found",
  "path": "/orders/123"
}
```

## Database Schema

The application uses an H2 embedded database with the following main tables:
- `tenant` - Organizations
- `store` - Websites/Stores
- `orders` - Orders
- `fulfillments` - Fulfillments
- `tracking` - Tracking information

See `src/main/resources/data.sql` for the complete schema.

## Testing

### Using curl
See `API_CURL_COMMANDS.md` for comprehensive curl examples.

### Using Postman
Import the OpenAPI 3.0 specification from `src/main/java/com/example/demo/OpenAPI 3.0.json` into Postman.

## Production Considerations

For production deployment, consider:
- Replace H2 with MySQL/PostgreSQL
- Add authentication/authorization (Spring Security)
- Enable HTTPS
- Add API rate limiting
- Implement comprehensive logging
- Add monitoring and metrics
- Set up database connection pooling
- Configure proper error handling and logging

## License

This is a demo project for evaluation purposes.

