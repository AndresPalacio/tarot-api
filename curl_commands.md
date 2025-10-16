# API Curl Commands

Base URL: `http://localhost:8080` (default port, can be configured via PORT environment variable)

## User Endpoints

### Create a single user
```bash
curl -X POST http://localhost:8080/user \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 12345,
    "name": "John Doe",
    "email": "john@example.com",
    "jobStatus": "EMPLOYED",
    "address": {
      "street": "123 Main St",
      "city": "New York",
      "state": "NY",
      "zipCode": "10001"
    }
  }'
```

### Create multiple users
```bash
curl -X POST http://localhost:8080/user-list \
  -H "Content-Type: application/json" \
  -d '[
    {
      "userId": 12345,
      "name": "John Doe",
      "email": "john@example.com",
      "jobStatus": "EMPLOYED",
      "address": {
        "street": "123 Main St",
        "city": "New York",
        "state": "NY",
        "zipCode": "10001"
      }
    },
    {
      "userId": 12346,
      "name": "Jane Smith",
      "email": "jane@example.com",
      "jobStatus": "UNEMPLOYED",
      "address": {
        "street": "456 Oak Ave",
        "city": "Los Angeles",
        "state": "CA",
        "zipCode": "90210"
      }
    }
  ]'
```

### Get all users
```bash
curl -X GET http://localhost:8080/user/all
```

### Get users by creation date range
```bash
curl -X GET "http://localhost:8080/user?start=2024-01-01T00:00:00&end=2024-12-31T23:59:59"
```

### Get expired users
```bash
curl -X GET http://localhost:8080/user/expired
```

## Product Endpoints

### Create a product
```bash
curl -X POST http://localhost:8080/product \
  -H "Content-Type: application/json" \
  -d '{
    "id": "PROD001",
    "name": "Sample Product",
    "description": "A sample product description",
    "price": 29.99,
    "category": "Electronics"
  }'
```

### Update a product
```bash
curl -X PUT http://localhost:8080/product \
  -H "Content-Type: application/json" \
  -d '{
    "id": "PROD001",
    "name": "Updated Product Name",
    "description": "Updated description",
    "price": 39.99,
    "category": "Electronics"
  }'
```

### Get product by ID
```bash
curl -X GET http://localhost:8080/product/PROD001
```

### Get all products
```bash
curl -X GET http://localhost:8080/product/all
```

### Delete a product
```bash
curl -X DELETE http://localhost:8080/product/PROD001
```

## Order Endpoints

### Create an order
```bash
curl -X POST http://localhost:8080/order \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST001",
    "orderDate": 1640995200000,
    "products": [
      {
        "productId": "PROD001",
        "quantity": 2,
        "price": 29.99
      }
    ],
    "totalAmount": 59.98,
    "paymentType": "CREDIT_CARD"
  }'
```

### Update an order
```bash
curl -X PUT http://localhost:8080/order \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST001",
    "orderDate": 1640995200000,
    "products": [
      {
        "productId": "PROD001",
        "quantity": 3,
        "price": 29.99
      }
    ],
    "totalAmount": 89.97,
    "paymentType": "CREDIT_CARD"
  }'
```

### Get order by customer ID and order date
```bash
curl -X GET "http://localhost:8080/order/?customerId=CUST001&orderDate=1640995200000"
```

### Get all orders
```bash
curl -X GET http://localhost:8080/order/all
```

### Delete an order
```bash
curl -X DELETE "http://localhost:8080/order?customerId=CUST001&orderDate=1640995200000"
```

### Get orders by payment type and date
```bash
curl -X GET "http://localhost:8080/order/payment?paymentType=CREDIT_CARD&orderDate=1640995200000"
```

### Get orders by product and date range
```bash
curl -X GET "http://localhost:8080/order/product?productId=PROD001&fromOrderDate=1640995200000&toOrderDate=1643673600000"
```

## Medication Endpoints

**Note:** All medication endpoints require the `X-User-ID` header.

### Create a medication
```bash
curl -X POST http://localhost:8080/api/medications \
  -H "Content-Type: application/json" \
  -H "X-User-ID: user123" \
  -d '{
    "name": "Aspirin",
    "description": "Pain reliever",
    "dosage": "1 tablet",
    "frequency": "daily",
    "instructions": "Take with food",
    "startDate": "2024-01-01T00:00:00",
    "endDate": "2024-12-31T23:59:59"
  }'
```

### Get all medications for a user
```bash
curl -X GET http://localhost:8080/api/medications \
  -H "X-User-ID: user123"
```

### Get medication by ID
```bash
curl -X GET http://localhost:8080/api/medications/med123 \
  -H "X-User-ID: user123"
```

### Update a medication
```bash
curl -X PUT http://localhost:8080/api/medications/med123 \
  -H "Content-Type: application/json" \
  -H "X-User-ID: user123" \
  -d '{
    "name": "Updated Aspirin",
    "dosage": "2 tablets",
    "frequency": "twice daily",
    "isActive": true
  }'
```

### Delete a medication
```bash
curl -X DELETE http://localhost:8080/api/medications/med123 \
  -H "X-User-ID: user123"
```

### Record a dose
```bash
curl -X POST http://localhost:8080/api/medications/dose \
  -H "Content-Type: application/json" \
  -H "X-User-ID: user123" \
  -d '{
    "medicationId": "med123",
    "date": "2024-01-15",
    "mealType": "BREAKFAST",
    "taken": true,
    "notes": "Taken with breakfast"
  }'
```

### Record a side effect
```bash
curl -X POST http://localhost:8080/api/medications/side-effect \
  -H "Content-Type: application/json" \
  -H "X-User-ID: user123" \
  -d '{
    "date": "2024-01-15",
    "sideEffect": "nausea",
    "hasEffect": true
  }'
```

### Get medication calendar
```bash
curl -X GET http://localhost:8080/api/medications/calendar/2024/1 \
  -H "X-User-ID: user123"
```

### Get adherence rate
```bash
curl -X GET http://localhost:8080/api/medications/analytics/adherence/2024/1 \
  -H "X-User-ID: user123"
```

### Get monthly statistics
```bash
curl -X GET http://localhost:8080/api/medications/analytics/stats/2024/1 \
  -H "X-User-ID: user123"
```

### Get streak analysis
```bash
curl -X GET http://localhost:8080/api/medications/analytics/streak/2024/1 \
  -H "X-User-ID: user123"
```

### Get side effect analysis
```bash
curl -X GET http://localhost:8080/api/medications/analytics/side-effects/2024/1 \
  -H "X-User-ID: user123"
```

### Get perfect adherence days
```bash
curl -X GET http://localhost:8080/api/medications/analytics/perfect-days/2024/1 \
  -H "X-User-ID: user123"
```

### Get days with side effects
```bash
curl -X GET http://localhost:8080/api/medications/analytics/side-effect-days/2024/1 \
  -H "X-User-ID: user123"
```

## Fortune/Tarot Endpoints

### Get fortune by session and question
```bash
curl -X GET http://localhost:8080/api/fortunes/session123/question456
```

### Create a fortune
```bash
curl -X POST http://localhost:8080/api/fortunes \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "session123",
    "questionId": "question456",
    "text": "The cards reveal a bright future ahead..."
  }'
```

## Notes

1. **Port Configuration**: The default port is 8080, but it can be configured via the `PORT` environment variable.

2. **DynamoDB**: The application uses DynamoDB running on `http://localhost:8000` (local development).

3. **User ID Requirements**: 
   - User IDs must be between 10000 and 99999
   - Names must be 16 characters or less
   - Email addresses must be valid format

4. **Medication Headers**: All medication endpoints require the `X-User-ID` header to identify the user.

5. **Date Formats**:
   - LocalDateTime: `YYYY-MM-DDTHH:mm:ss` (e.g., `2024-01-01T00:00:00`)
   - Date only: `YYYY-MM-DD` (e.g., `2024-01-15`)
   - Timestamps: Unix timestamp in milliseconds

6. **Job Status Values**: `EMPLOYED`, `UNEMPLOYED`, `ON_LEAVE`

7. **Meal Types**: `BREAKFAST`, `LUNCH`, `DINNER`

8. **Payment Types**: `CREDIT_CARD`, `DEBIT_CARD`, `CASH`, `BANK_TRANSFER` 