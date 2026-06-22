# REST API Specification

This document details the REST API endpoints exposed by the Spring Boot 3 backend. All requests and responses are in **JSON** format unless specified otherwise (such as image upload endpoints).

---

## 1. Global Response Envelope

All API endpoints return standard HTTP statuses and resource-specific JSON payloads. In case of errors, the payload follows this global structure:

```json
{
  "timestamp": "2026-06-22T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Product with ID 5 does not exist",
  "path": "/api/products/5"
}
```

---

## 2. Authentication & Authorization Modules

| Endpoint | Method | Role | Description |
|---|---|---|---|
| `/api/auth/register` | `POST` | Public | Sign up a new customer. |
| `/api/auth/login` | `POST` | Public | Authenticate user and return JWT. |
| `/api/auth/profile` | `GET` | Authenticated | Retrieve profile details of logged-in user. |
| `/api/auth/profile` | `PUT` | Authenticated | Update profile details. |

### Auth API Payloads

#### POST `/api/auth/register`
- **Request Body:**
  ```json
  {
    "name": "John Doe",
    "email": "john@example.com",
    "mobileNumber": "9876543210",
    "password": "securepassword123"
  }
  ```
- **Response Body (201 Created):**
  ```json
  {
    "message": "User registered successfully",
    "userId": 2
  }
  ```

#### POST `/api/auth/login`
- **Request Body:**
  ```json
  {
    "email": "john@example.com",
    "password": "securepassword123"
  }
  ```
- **Response Body (200 OK):**
  ```json
  {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huQGV4YW1wbGUuY29tIiw...",
    "email": "john@example.com",
    "role": "CUSTOMER",
    "name": "John Doe"
  }
  ```

---

## 3. Product & Category Modules

| Endpoint | Method | Role | Description |
|---|---|---|---|
| `/api/categories` | `GET` | Public | Fetch all active categories. |
| `/api/categories` | `POST` | Admin | Create a new category. |
| `/api/categories/{id}` | `PUT` | Admin | Update category details. |
| `/api/categories/{id}` | `DELETE` | Admin | Delete category. |
| `/api/products` | `GET` | Public | Fetch/Filter/Sort products (paginated). |
| `/api/products/{id}` | `GET` | Public | Fetch individual product details. |
| `/api/products` | `POST` | Admin | Create product. |
| `/api/products/{id}` | `PUT` | Admin | Update product details. |
| `/api/products/{id}` | `DELETE` | Admin | Delete product. |
| `/api/products/{id}/images` | `POST` | Admin | Upload images (Multipart). |

### Product Filter Parameters (GET `/api/products`)
- `page`: Page index (default: `0`)
- `size`: Items per page (default: `10`)
- `search`: Keyword matching product name or brand
- `categoryId`: Filter by category ID
- `subcategoryId`: Filter by subcategory ID
- `minPrice`: Filter by minimum price
- `maxPrice`: Filter by maximum price
- `sortBy`: Sorting field (`priceAsc`, `priceDesc`, `rating`, `newest`)

---

## 4. Shopping Cart Module

All cart operations represent the current session cart for the logged-in customer.

| Endpoint | Method | Role | Description |
|---|---|---|---|
| `/api/cart` | `GET` | Customer | Fetch current cart items and totals. |
| `/api/cart/items` | `POST` | Customer | Add or update product quantity in cart. |
| `/api/cart/items/{itemId}` | `DELETE` | Customer | Remove item from cart. |
| `/api/cart/clear` | `DELETE` | Customer | Empty the cart. |

#### GET `/api/cart` Response (200 OK)
```json
{
  "cartId": 1,
  "items": [
    {
      "cartItemId": 12,
      "productId": 5,
      "productName": "Basmati Rice 5kg",
      "price": 450.00,
      "discountPrice": 400.00,
      "quantity": 2,
      "imageUrl": "/uploads/rice.jpg"
    }
  ],
  "subtotal": 800.00,
  "discount": 100.00,
  "deliveryCharge": 40.00,
  "tax": 40.00,
  "finalAmount": 780.00
}
```

---

## 5. Addresses & Checkout Modules

| Endpoint | Method | Role | Description |
|---|---|---|---|
| `/api/addresses` | `GET` | Customer | List user's saved addresses. |
| `/api/addresses` | `POST` | Customer | Save a new address. |
| `/api/addresses/{id}` | `DELETE` | Customer | Remove address. |
| `/api/orders` | `POST` | Customer | Place new order (performs checkout). |

#### POST `/api/orders` Request
```json
{
  "addressId": 3,
  "couponCode": "WELCOME10",
  "paymentMethod": "UPI",
  "paymentDetails": {
    "upiId": "john@okaxis",
    "cardNumber": "",
    "cvv": "",
    "expiryDate": ""
  }
}
```

---

## 6. Orders & Invoice Modules

| Endpoint | Method | Role | Description |
|---|---|---|---|
| `/api/orders` | `GET` | Customer / Admin | Retrieve orders list (paginated, filtered). |
| `/api/orders/{id}` | `GET` | Customer / Admin | Fetch full order receipt details. |
| `/api/orders/{id}/status` | `PUT` | Admin | Update order status. |
| `/api/orders/{id}/cancel` | `POST` | Customer | Cancel an order (only if status is PENDING). |
| `/api/orders/{id}/invoice` | `GET` | Customer | Download PDF invoice (mocked stream). |

---

## 7. Coupon, Review, Wishlist Modules

| Endpoint | Method | Role | Description |
|---|---|---|---|
| `/api/coupons/validate` | `GET` | Customer | Check coupon eligibility & value. |
| `/api/coupons` | `POST` | Admin | Add new coupon code. |
| `/api/products/{id}/reviews` | `POST` | Customer | Leave product review. |
| `/api/products/{id}/reviews` | `GET` | Public | Fetch product reviews. |
| `/api/wishlist` | `GET` | Customer | List wishlist items. |
| `/api/wishlist/{productId}` | `POST` | Customer | Add product to wishlist. |
| `/api/wishlist/{productId}` | `DELETE` | Customer | Remove product from wishlist. |

---

## 8. Admin Reports & Analytics Modules

| Endpoint | Method | Role | Description |
|---|---|---|---|
| `/api/admin/dashboard` | `GET` | Admin | Overall counts, sales metrics, and lists. |
| `/api/admin/reports/sales` | `GET` | Admin | Excel/CSV format daily or monthly logs. |
| `/api/admin/reports/inventory`| `GET` | Admin | List out-of-stock or low-stock items. |
