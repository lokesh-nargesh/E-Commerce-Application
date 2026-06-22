# Software Requirement Specification (SRS)
## Project: General Store E-Commerce Application
**Document Version:** 1.0  
**Date:** June 22, 2026  
**Scope:** Final Year Project Package

---

## 1. Introduction

### 1.1 Purpose
This document specifies the Software Requirement Specification (SRS) for the **General Store E-Commerce Application**. The purpose of this application is to digitize a local single-store general store (similar to DMart, BigBasket, and Blinkit) to facilitate online shopping for customers and comprehensive store management for administrators.

### 1.2 Document Conventions
- Standard IEEE SRS outline format is followed.
- Priority levels for functional requirements are defined as:
  - **High:** Critical core features (e.g., Auth, Cart, Checkout, Order Placement).
  - **Medium:** Operational features (e.g., Wishlist, Coupons, Reviews).
  - **Low:** Reporting and enhancement features (e.g., Advanced Analytics, Notification logs).

### 1.3 Intended Audience and Reading Suggestions
- **Project Evaluators / Professors:** Focus on Section 2 (Overall Description) and Section 3 (Specific Requirements).
- **Developers:** Focus on Section 3 (System Features, Database Schema, and REST APIs).
- **Testers:** Focus on Functional & Non-Functional requirements for test case derivation.

### 1.4 Project Scope
The software system is a single-store General Store E-Commerce web application. It operates under a customer-to-business (B2C) model. The product provides:
- Online search, selection, and purchasing of daily groceries, snacks, household items, beverages, and personal care products.
- Role-based dashboard interfaces: **Customer UI** for browsing and buying, and **Admin Portal** for catalogue, inventory, orders, and sales report management.
- Integration of a mock payment pipeline (UPI, Cards, and Cash on Delivery) to comply with local demonstration constraints.

---

## 2. Overall Description

### 2.1 Product Perspective
The General Store E-Commerce Application is a self-contained, three-tier web application:
1. **Frontend Presentation Layer:** Angular 16+ Single Page Application (SPA).
2. **Backend Application Layer:** Spring Boot 3 Java REST API.
3. **Database Layer:** MySQL Database.

```
+------------------+       HTTP / JSON       +-------------------------+       JPA / JDBC       +------------------+
|   Angular SPA    | <=====================> | Spring Boot REST API    | <=====================> |  MySQL Database  |
| (Presentation)   |       (JWT Auth)        | (Business Logic Layer)  |                        |  (Data Storage)  |
+------------------+                         +-------------------------+                        +------------------+
```

### 2.2 Product Functions
The main functions of the system include:
- **Authentication & User Management:** User sign-up, JWT login, and profile updating.
- **Catalogue Browsing:** Category and subcategory structures containing products with images, weights, and availability status.
- **Search & Filters:** Real-time search query matching with criteria sorting (price, ratings, brand).
- **Cart & Order Processing:** Standard shopping cart calculations (subtotal, taxes, discount, delivery charges) and mock payment completion.
- **Admin Inventory & Catalog Control:** Category creation, product additions, stock levels adjustment, and inventory warnings.
- **Reporting:** Tabular sales summaries and stock reports for shop managers.

### 2.3 User Classes and Characteristics
- **Customers:** General public shopping online. Minimal technical experience required. Accessible via mobile, tablet, and desktop screens.
- **Store Administrator:** Back-office staff. Moderate technical proficiency to manage items, change statuses, review transactions, and download reports.

### 2.4 Operating Environment
- **Server OS:** Cross-platform (Windows, Linux, macOS) running Java 17 Runtime.
- **Database Server:** MySQL 8.0+.
- **Client Access:** Standard web browsers (Chrome, Edge, Firefox, Safari) running on desktop, mobile, or tablet devices.

### 2.5 Design and Implementation Constraints
- Must run entirely on **localhost** using free and open-source software libraries.
- Paid APIs (such as Stripe, Twilio, AWS) cannot be used.
- Static images must be stored locally in the server's uploads folder.
- Security constraints: Passwords must be hashed using BCrypt. JWT must expire after a configurable duration (e.g., 24 hours).

---

## 3. Specific Requirements

### 3.1 External Interface Requirements

#### 3.1.1 User Interfaces
- Highly responsive design adjusting to Mobile, Tablet, and Desktop screen widths.
- Clean layout built with Angular Material and custom styling.
- Interactive elements (hover transitions, loaders) to communicate network states.

#### 3.1.2 Software Interfaces
- **Operating System:** Platform independent (Java 17 JRE).
- **Database Connection:** Spring Data JPA over JDBC driver.
- **APIs:** RESTful JSON endpoints.
- **API Documentation:** Swagger OpenAPI 3.

### 3.2 System Features / Functional Requirements

| Ref ID | Module | Feature Description | Priority |
|---|---|---|---|
| **FR-01** | Auth | User registration and role classification (default: Customer). | High |
| **FR-02** | Auth | Secured JWT login returning claims, roles, and token. | High |
| **FR-03** | Browse | View categories, subcategories, and filter by subcategories. | High |
| **FR-04** | Browse | Search products by name, category, or brand. | High |
| **FR-05** | Cart | Add, update quantities, remove items, calculate subtotals, taxes, and shipping. | High |
| **FR-06** | Checkout | Address selection, mock payments (COD, fake UPI QR, fake Card form). | High |
| **FR-07** | Order | Order creation and state transitions (PENDING to DELIVERED/CANCELLED). | High |
| **FR-08** | Admin | Dashboard summary (revenue, customer counts, top-sellers, low stock). | High |
| **FR-09** | Admin | Product CRUD with stock quantities and image upload. | High |
| **FR-10** | Admin | Category and subcategory CRUD. | High |
| **FR-11** | Admin | Order lifecycle management (status updates). | High |
| **FR-12** | Wishlist | Save products to wishlist and move to cart. | Medium |
| **FR-13** | Review | Customer ratings and review comments on purchased products. | Medium |
| **FR-14** | Coupon | Offer creation, minimum order criteria, usage limits, and application discounts. | Medium |
| **FR-15** | Reports | Daily/Monthly sales reports, customer stats, and inventory warnings. | Medium |
| **FR-16** | Notification| Database-driven system alerts for order status and promotions. | Low |

### 3.3 Non-Functional Requirements

#### 3.3.1 Performance Requirements
- REST API response time should be under 500ms for standard database operations.
- Page rendering in the SPA should be snappy using Angular's pre-bootstrapped components.

#### 3.3.2 Security Requirements
- All user passwords must be encrypted using the BCrypt hashing algorithm before DB write.
- Secure resources (Cart, Checkout, Admin routes) must verify incoming JWT Bearer tokens.
- Cross-Origin Resource Sharing (CORS) must be configured explicitly for Angular client URLs.

#### 3.3.3 Software Quality Attributes
- **Usability:** Simple layout, auto-focus forms, clear error messages, and immediate notification popups (Snackbars).
- **Scalability:** Layered application design (Controller -> Service -> Repository) allowing easy extension.
- **Maintainability:** Standard folder structure, descriptive class/method names, and separation of concerns.
- **Portability:** Configured using application profiles, making it easy to run on local developer PCs or inside Docker containers.
