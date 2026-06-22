# Testing Strategy

This document outlines the testing methodology, execution frameworks, and key verification scenarios for the **General Store E-Commerce Application**.

---

## 1. Testing Methodology

The testing lifecycle follows a traditional V-Model mapping requirements directly to verification phases:

```
    SRS / Requirements  ==========================>  System / E2E Testing
           \                                              /
      Architecture / Design  =======================>  Integration Testing
             \                                          /
            Component Design  =====================>  Unit Testing
                   \                              /
                    ================== Coding ====
```

---

## 2. Testing Levels & Frameworks

### 2.1 Unit Testing
Unit tests isolate class components using mock injections.
- **Backend (Java):**
  - **Frameworks:** JUnit 5, Mockito, AssertJ.
  - **Target Areas:** Password hashing (BCrypt), JWT creation, cart price calculations, and coupon eligibility validation.
- **Frontend (TypeScript):**
  - **Frameworks:** Jasmine, Karma.
  - **Target Areas:** Form validation feedback, HTTP interceptor injection.

### 2.2 Integration Testing
Integration tests verify communication paths between layers.
- **Backend Service-Repository Testing:**
  - **Frameworks:** `@SpringBootTest` with `@Transactional` rolls back DB changes after each run.
  - **Target Areas:** Database writes, cascading deletions (e.g., deleting a category deletes its subcategories), foreign key constraints.
- **API Endpoint Verification:**
  - **Frameworks:** `MockMvc` or direct Swagger UI interaction.
  - **Target Areas:** Security checks, JWT authorization, request payload validations (e.g., email patterns, positive prices).

### 2.3 System & E2E Testing
Manual verification of the end-to-end user checkout journey.
- **Tools:** Manual validation in web browsers (Chrome/Edge/Firefox) inspecting the Developer Console for errors.

---

## 3. Core Test Scenarios (Manual Verification Checklist)

### 3.1 Authentication & Profile
| Test Case ID | Description | Input | Expected Output | Status |
|---|---|---|---|---|
| **TC-AUTH-01** | Register with unique email | Valid fields | Success msg; user created in DB. | Pending |
| **TC-AUTH-02** | Register with duplicate email| Already registered email| HTTP 400 Bad Request; display error. | Pending |
| **TC-AUTH-03** | Login with valid credentials | Correct email & password| HTTP 200 OK; returns valid JWT. | Pending |
| **TC-AUTH-04** | Login with wrong password | Invalid password | HTTP 401 Unauthorized; prompt retry. | Pending |

### 3.2 Catalogue, Search & Cart
| Test Case ID | Description | Input | Expected Output | Status |
|---|---|---|---|---|
| **TC-CAT-01** | Search by product name | "Rice" | List matches name containing "Rice". | Pending |
| **TC-CAT-02** | Filter products by price | Range: $100 - $300 | Display items falling in range. | Pending |
| **TC-CAT-03** | Add item to shopping cart | Click 'Add to Cart' | Cart icon count increments; totals update. | Pending |
| **TC-CAT-04** | Exceed stock limit in cart | Add qty = 50 (stock = 10) | UI displays "Maximum available stock: 10". | Pending |

### 3.3 Checkout, Orders & Payment
| Test Case ID | Description | Input | Expected Output | Status |
|---|---|---|---|---|
| **TC-CHK-01** | Apply valid coupon code | "WELCOME10" | Deducts discount amount; recalculates total. | Pending |
| **TC-CHK-02** | Apply expired coupon code | "EXPIRED5" | Displays error message: "Coupon has expired". | Pending |
| **TC-CHK-03** | Mock payment via Card | Card No: 4111..., CVV: 123 | Status = SUCCESS; places order; empty cart. | Pending |
| **TC-CHK-04** | Cash on Delivery Checkout | Select COD method | Status = PENDING; order placed. | Pending |

### 3.4 Admin Controls
| Test Case ID | Description | Input | Expected Output | Status |
|---|---|---|---|---|
| **TC-ADM-01** | Access Admin Panel as Customer| Try URL `/admin` | Route guard redirects to `/login` or `/home`. | Pending |
| **TC-ADM-02** | Add new product | Fill form & upload img | Product lists in customer view immediately. | Pending |
| **TC-ADM-03** | Update Order Status | Status -> "SHIPPED" | Client tracking view updates live. | Pending |
| **TC-ADM-04** | Inventory Low Alert | Stock of item drops < 5 | Item highlighted in Admin Dashboard. | Pending |
