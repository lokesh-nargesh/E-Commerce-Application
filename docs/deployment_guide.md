# Deployment and Setup Guide

This guide describes how to run and demonstrate the **General Store E-Commerce Application** locally.

---

## 1. System Requirements

Ensure the following tools are installed on your system:
1. **Java Development Kit (JDK) 17** (or Oracle JDK/OpenJDK 17)
2. **Node.js LTS (v18 or v20)** (which includes `npm`)
3. **Angular CLI** (`npm install -g @angular/cli@16`)
4. **MySQL Community Server 8.0+**
5. **Maven 3.8+** (optional; the project includes a wrapper `./mvnw` or `mvnw.cmd`)

---

## 2. Database Setup (MySQL)

1. Launch your MySQL command line client or graphical interface (e.g., MySQL Workbench, DBeaver).
2. Execute the DDL script found in [database_schema.md](file:///c:/Users/narge/OneDrive/Documents/project/E-Commerce-Application/docs/database_schema.md) to create the schema, tables, and seed the default admin account:
   ```sql
   source docs/database_schema.md;
   ```
3. Default Database Configuration details (configured in backend `/src/main/resources/application.properties`):
   - **URL:** `jdbc:mysql://localhost:3306/general_store_db`
   - **Username:** `root`
   - **Password:** `root` (change this in your configuration if necessary)

---

## 3. Backend Deployment (Spring Boot)

1. Open a terminal and navigate to the backend directory:
   ```cmd
   cd backend
   ```
2. Build the project using Maven wrapper to pull all packages:
   ```cmd
   mvnw clean package -DskipTests
   ```
3. Start the Spring Boot application server:
   ```cmd
   mvnw spring-boot:run
   ```
4. Verification:
   - The server boots on port `8080`.
   - Open your browser and navigate to `http://localhost:8080/swagger-ui.html` to review the REST endpoints.
   - The server automatically creates a local directory named `uploads/` in the project root to store product images.

---

## 4. Frontend Deployment (Angular)

1. Open a second terminal and navigate to the frontend directory:
   ```cmd
   cd frontend
   ```
2. Install all frontend dependencies:
   ```cmd
   npm install
   ```
3. Start the Angular local development server:
   ```cmd
   npm start
   ```
   *(or `ng serve --o` to launch the browser automatically)*
4. Verification:
   - The web client launches at `http://localhost:4200`.
   - The page redirects to the home/login screen.

---

## 5. Mock Demo Sign-in Credentials

Use the credentials below to demonstrate user role-based dashboards:

### 1. Store Administrator
- **Email:** `admin@generalstore.com`
- **Password:** `admin123`

### 2. Regular Customer
- Create a new account using the **Register** screen.
- Or use any customer account registered during testing.
