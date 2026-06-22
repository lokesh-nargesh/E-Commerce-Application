# System Architecture and Design Diagrams

This document contains the structural, behavioral, and architectural diagrams for the **General Store E-Commerce Application**. These diagrams are defined using **Mermaid.js**, which renders natively in standard markdown viewers.

---

## 1. System Architecture Diagram

The application follows a standard **Three-Tier Layered Architecture** with strict separation of concerns.

```mermaid
graph TD
    %% Presentation Layer
    subgraph Presentation_Layer [Presentation Layer - Angular SPA Client]
        UI[Angular 16 Components]
        Forms[Reactive Forms & Material UI]
        Interceptors[JWT Auth HttpInterceptor]
        Guards[Route Guards Auth/Admin]
    end

    %% Security & API Layer
    subgraph API_Layer [API & Security Layer - Spring Boot 3]
        Gateway[REST Controllers]
        Security[Spring Security Filter Chain]
        JWT[JWT Authentication Provider]
    end

    %% Business Logic Layer
    subgraph Business_Layer [Business Logic Layer - Spring Boot 3]
        Service[Service Interfaces & Implementations]
        DTO[Data Transfer Objects DTOs]
        Mappers[Entity-DTO Mappers]
    end

    %% Data Access Layer
    subgraph Data_Layer [Data Access Layer]
        Repo[Spring Data JPA Repositories]
        Hibernate[Hibernate ORM Engine]
    end

    %% Database Layer
    subgraph Database_Layer [Database Layer]
        DB[(MySQL Database Server)]
    end

    %% Flow
    UI -->|HTTP Requests| Security
    Security -->|JWT Verification| JWT
    JWT -->|Authenticated| Gateway
    Gateway -->|Invoke Logic| Service
    Service -->|DTO/Entity Mapping| Mappers
    Service -->|CRUD Operations| Repo
    Repo -->|ORM Mapping| Hibernate
    Hibernate -->|SQL Queries| DB
```

---

## 2. Use Case Diagram

The use case diagram illustrates the interactions between the two primary actors (**Customer** and **Admin**) and the e-commerce system.

```mermaid
rect User_Boundary
    classDef actor font-weight:bold;

    Customer((Customer)):::actor
    Admin((Admin)):::actor

    subgraph E_Commerce_System [General Store E-Commerce System]
        %% Customer Use Cases
        UC_Reg[Register & Login]
        UC_Browse[Browse Categories/Products]
        UC_Search[Search & Filter Products]
        UC_Cart[Manage Cart]
        UC_Wishlist[Manage Wishlist]
        UC_Address[Manage Shipping Addresses]
        UC_Checkout[Place Order & Mock Payment]
        UC_Track[Track Orders & View Invoice]
        UC_Review[Write Review & Ratings]

        %% Admin Use Cases
        UA_Dashboard[View Admin Dashboard]
        UA_Cat[Manage Categories/Subcategories]
        UA_Prod[Manage Products]
        UA_Inventory[Manage Stock Levels]
        UA_Orders[Update Order Status]
        UA_Coupons[Manage Discount Coupons]
        UA_Reports[View & Generate Sales Reports]
    end

    %% Customer Associations
    Customer --> UC_Reg
    Customer --> UC_Browse
    Customer --> UC_Search
    Customer --> UC_Cart
    Customer --> UC_Wishlist
    Customer --> UC_Address
    Customer --> UC_Checkout
    Customer --> UC_Track
    Customer --> UC_Review

    %% Admin Associations
    Admin --> UC_Reg
    Admin --> UA_Dashboard
    Admin --> UA_Cat
    Admin --> UA_Prod
    Admin --> UA_Inventory
    Admin --> UA_Orders
    Admin --> UA_Coupons
    Admin --> UA_Reports
```

---

## 3. Entity-Relationship (ER) Diagram

The ER diagram defines the logical database design with entities, attributes, primary keys, foreign keys, and relationships.

```mermaid
erDiagram
    USER {
        bigint id PK
        varchar name
        varchar email UK
        varchar mobile_number
        varchar password
        varchar role "CUSTOMER / ADMIN"
        varchar status "ACTIVE / INACTIVE"
        datetime created_date
        datetime updated_date
    }

    ADDRESS {
        bigint id PK
        bigint user_id FK
        varchar house_number
        varchar street
        varchar landmark
        varchar city
        varchar state
        varchar pincode
        boolean is_default
    }

    CATEGORY {
        bigint id PK
        varchar name UK
        varchar description
        varchar image_url
        varchar status "ACTIVE / INACTIVE"
    }

    SUBCATEGORY {
        bigint id PK
        bigint category_id FK
        varchar name
        varchar description
        varchar status "ACTIVE / INACTIVE"
    }

    PRODUCT {
        bigint id PK
        bigint category_id FK
        bigint subcategory_id FK
        varchar name
        text description
        varchar brand
        decimal price
        decimal discount_price
        integer stock_quantity
        varchar unit "kg, g, l, ml, pcs"
        varchar weight
        decimal rating
        integer review_count
        varchar status "ACTIVE / INACTIVE"
        datetime created_date
        datetime updated_date
    }

    PRODUCT_IMAGE {
        bigint id PK
        bigint product_id FK
        varchar image_url
    }

    CART {
        bigint id PK
        bigint user_id FK
        datetime created_date
    }

    CART_ITEM {
        bigint id PK
        bigint cart_id FK
        bigint product_id FK
        integer quantity
    }

    WISHLIST {
        bigint id PK
        bigint user_id FK
        bigint product_id FK
    }

    COUPON {
        bigint id PK
        varchar code UK
        varchar type "PERCENTAGE / FLAT"
        decimal value
        date expiry_date
        decimal min_order_amount
        integer usage_limit
        integer times_used
        varchar status "ACTIVE / INACTIVE"
    }

    ORDERS {
        bigint id PK
        bigint user_id FK
        bigint address_id FK
        varchar status "PENDING, CONFIRMED, PACKING, SHIPPED, OUT_FOR_DELIVERY, DELIVERED, CANCELLED, RETURNED, REFUNDED"
        decimal subtotal
        decimal discount
        decimal delivery_charge
        decimal tax
        decimal final_amount
        varchar coupon_code
        varchar payment_method "COD / CARD / UPI"
        varchar payment_status "PENDING / SUCCESS / FAILED / REFUNDED"
        datetime created_date
        datetime updated_date
    }

    ORDER_ITEM {
        bigint id PK
        bigint order_id FK
        bigint product_id FK
        integer quantity
        decimal price
        varchar unit
        varchar weight
    }

    PAYMENT {
        bigint id PK
        bigint order_id FK
        varchar payment_method
        varchar transaction_id
        varchar payment_status
        decimal amount
        datetime created_date
    }

    REVIEW {
        bigint id PK
        bigint user_id FK
        bigint product_id FK
        integer rating
        text comment
        datetime created_date
    }

    NOTIFICATION {
        bigint id PK
        bigint user_id FK
        text message
        boolean read_status
        varchar type "ORDER / PROMO / STOCK"
        datetime created_date
    }

    %% Relationships
    USER ||--o{ ADDRESS : "has"
    USER ||--o| CART : "has"
    USER ||--o{ ORDERS : "places"
    USER ||--o{ REVIEW : "writes"
    USER ||--o{ WISHLIST : "saves"
    USER ||--o{ NOTIFICATION : "receives"

    CATEGORY ||--o{ SUBCATEGORY : "contains"
    CATEGORY ||--o{ PRODUCT : "classifies"
    SUBCATEGORY ||--o{ PRODUCT : "sub-classifies"

    PRODUCT ||--o{ PRODUCT_IMAGE : "has"
    PRODUCT ||--o{ CART_ITEM : "in"
    PRODUCT ||--o{ ORDER_ITEM : "in"
    PRODUCT ||--o{ REVIEW : "receives"
    PRODUCT ||--o{ WISHLIST : "in"

    CART ||--o{ CART_ITEM : "contains"
    ORDERS ||--o{ ORDER_ITEM : "contains"
    ORDERS ||--o| PAYMENT : "settled_by"

---

## 4. Class Diagram

This diagram shows the relationship between key Spring Boot JPA Entity classes.

```mermaid
classDiagram
    class User {
        +Long id
        +String name
        +String email
        +String mobileNumber
        +String password
        +UserRole role
        +UserStatus status
        +LocalDateTime createdDate
        +LocalDateTime updatedDate
        +List~Address~ addresses
    }

    class Address {
        +Long id
        +User user
        +String houseNumber
        +String street
        +String landmark
        +String city
        +String state
        +String pincode
        +Boolean isDefault
    }

    class Category {
        +Long id
        +String name
        +String description
        +String imageUrl
        +List~SubCategory~ subCategories
    }

    class SubCategory {
        +Long id
        +Category category
        +String name
        +String description
    }

    class Product {
        +Long id
        +String name
        +String description
        +String brand
        +BigDecimal price
        +BigDecimal discountPrice
        +Integer stockQuantity
        +String unit
        +String weight
        +Double rating
        +Integer reviewCount
        +ProductStatus status
        +List~ProductImage~ images
    }

    class Cart {
        +Long id
        +User user
        +List~CartItem~ items
        +LocalDateTime createdDate
    }

    class CartItem {
        +Long id
        +Cart cart
        +Product product
        +Integer quantity
    }

    class Order {
        +Long id
        +User user
        +Address shippingAddress
        +OrderStatus status
        +BigDecimal subtotal
        +BigDecimal discount
        +BigDecimal deliveryCharge
        +BigDecimal tax
        +BigDecimal finalAmount
        +String couponCode
        +PaymentMethod paymentMethod
        +PaymentStatus paymentStatus
        +List~OrderItem~ items
        +LocalDateTime createdDate
    }

    class OrderItem {
        +Long id
        +Order order
        +Product product
        +Integer quantity
        +BigDecimal price
        +String unit
        +String weight
    }

    User "1" *-- "many" Address : owns
    User "1" *-- "0..1" Cart : owns
    Category "1" *-- "many" SubCategory : composed_of
    Product "many" o-- "1" Category : belongs_to
    Product "many" o-- "1" SubCategory : belongs_to
    Cart "1" *-- "many" CartItem : contains
    CartItem "many" o-- "1" Product : references
    Order "1" *-- "many" OrderItem : contains
    OrderItem "many" o-- "1" Product : references
    Order "many" o-- "1" Address : ships_to
    Order "many" o-- "1" User : placed_by
```

---

## 5. Sequence Diagram: Checkout & Mock Payment Flow

This diagram illustrates the sequence of actions when a Customer checks out their shopping cart and completes a mock payment.

```mermaid
sequenceDiagram
    autonumber
    actor Customer as Customer (Angular SPA)
    participant AuthFilter as JWT Security Filter
    participant CheckoutCtrl as Checkout/Order Controller
    participant OrderServ as Order Service
    participant ProductRepo as Product Repository
    participant OrderRepo as Order Repository
    participant PaymentServ as Mock Payment Service
    database DB as MySQL Database

    Customer->>CheckoutCtrl: POST /api/orders (OrderRequestDTO, JWT Token)
    activate CheckoutCtrl
    CheckoutCtrl->>AuthFilter: Validate JWT Token
    AuthFilter-->>CheckoutCtrl: Token Valid (User Details)

    CheckoutCtrl->>OrderServ: placeOrder(userId, requestDTO)
    activate OrderServ

    OrderServ->>ProductRepo: Fetch Products & Lock Stock
    activate ProductRepo
    ProductRepo-->>OrderServ: List of Products (Verify Availability)
    deactivate ProductRepo

    alt Stock Insufficient
        OrderServ-->>CheckoutCtrl: Throw OutOfStockException
        CheckoutCtrl-->>Customer: HTTP 400 Bad Request (Error Msg)
    else Stock Available
        OrderServ->>OrderServ: Calculate Subtotal, Tax, Shipping, Coupons
        OrderServ->>ProductRepo: Deduct stock quantity
        OrderServ->>OrderRepo: Save Order (Status = PENDING)
        activate OrderRepo
        OrderRepo->>DB: INSERT INTO orders & order_items
        OrderRepo-->>OrderServ: Saved Order Entity
        deactivate OrderRepo

        OrderServ->>PaymentServ: processMockPayment(orderId, paymentMethod, details)
        activate PaymentServ
        PaymentServ-->>OrderServ: PaymentResult (SUCCESS / FAILED)
        deactivate PaymentServ

        alt Mock Payment Success
            OrderServ->>OrderRepo: Update Order (Status = CONFIRMED, Payment = SUCCESS)
            OrderServ->>DB: UPDATE orders SET status='CONFIRMED'
            OrderServ-->>CheckoutCtrl: Return OrderResponseDTO (Success)
            CheckoutCtrl-->>Customer: HTTP 201 Created (Order Receipt)
        else Mock Payment Failed
            OrderServ->>OrderRepo: Update Order (Status = CANCELLED, Payment = FAILED)
            OrderServ->>ProductRepo: Restore product stock quantities
            OrderServ-->>CheckoutCtrl: Return OrderResponseDTO (Failure detail)
            CheckoutCtrl-->>Customer: HTTP 402 Payment Required
        end
    end
    deactivate OrderServ
    deactivate CheckoutCtrl
```

