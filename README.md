# 📊 Business Management System

A **full-stack multi-tenant SaaS application** built with **Spring Boot** and **React** for managing companies, employees, inventory, and orders — with JWT authentication, role-based access control, and real-time dashboard analytics.

> 🎯 Built as a portfolio/interview project showcasing production-grade architecture patterns.

---

## ✨ Features

### 🔐 Authentication & Security
- JWT-based stateless authentication
- Role-based access control (ADMIN / EMPLOYEE)
- Password encryption with BCrypt
- Auto token refresh & 401 handling

### 🏢 Multi-Tenancy
- One backend serves multiple businesses
- All data scoped by `companyId` embedded in JWT
- Complete tenant isolation at the service layer

### 👥 Employee Management
- Add, edit, and deactivate employees
- Assign roles (Admin / Staff)
- Search and filter employees
- Soft delete (toggle active/inactive)

### 📦 Inventory Management
- Full product CRUD with stock tracking
- Color-coded stock level indicators
- Low stock threshold alerts
- Real-time stock updates on order creation

### 🧾 Order Management
- Multi-item order creation
- Auto-calculated totals
- Price snapshot at time of purchase
- Atomic inventory deduction (transactional)
- Expandable order history with line items

### 📊 Dashboard Analytics
- Total revenue, orders, employees, products
- Revenue bar chart (Recharts)
- Inventory health donut chart
- Low stock alert cards

### 🔔 Notifications
- Low stock warnings
- Configurable stock thresholds

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| **Backend** | Java 17+, Spring Boot 3.2, Spring Security, Spring Data JPA |
| **Frontend** | React 19, Vite, React Router v6 |
| **Database** | H2 (in-memory, zero setup) |
| **Auth** | JWT (jjwt 0.12.5) |
| **API Docs** | Swagger / OpenAPI 3 (SpringDoc) |
| **Charts** | Recharts |
| **Styling** | Custom CSS (glassmorphism dark theme) |
| **HTTP Client** | Axios with interceptors |
| **Notifications** | React Toastify |
| **Icons** | React Icons (Heroicons 2) |
| **Build Tools** | Maven (backend), npm + Vite (frontend) |

---

## 📁 Project Structure

```
business-management-system/
├── README.md
├── backend/                              # Spring Boot API
│   ├── pom.xml
│   └── src/main/java/com/bms/
│       ├── BmsApplication.java           # Entry point
│       ├── model/                        # JPA Entities
│       │   ├── User.java                 # Auth user with companyId
│       │   ├── Company.java              # Tenant entity
│       │   ├── Employee.java             # Workforce management
│       │   ├── Product.java              # Inventory item
│       │   ├── Order.java                # Sales order
│       │   ├── OrderItem.java            # Line item (price snapshot)
│       │   └── Role.java                 # ADMIN / EMPLOYEE enum
│       ├── repository/                   # Spring Data JPA repos
│       ├── dto/                          # Request/Response DTOs
│       │   ├── RegisterRequest.java
│       │   ├── LoginRequest.java
│       │   ├── AuthResponse.java
│       │   ├── EmployeeDto.java
│       │   ├── ProductDto.java
│       │   ├── OrderRequest.java
│       │   ├── OrderItemRequest.java
│       │   ├── OrderResponse.java
│       │   ├── OrderItemResponse.java
│       │   ├── DashboardDto.java
│       │   └── NotificationDto.java
│       ├── service/                      # Business logic
│       │   ├── AuthService.java          # Register + Login
│       │   ├── CompanyService.java       # Tenant CRUD
│       │   ├── EmployeeService.java      # Workforce CRUD
│       │   ├── ProductService.java       # Inventory CRUD
│       │   ├── OrderService.java         # Transactional orders
│       │   └── DashboardService.java     # Aggregated metrics
│       ├── controller/                   # REST endpoints
│       │   ├── AuthController.java       # /api/auth/**
│       │   ├── CompanyController.java    # /api/company/**
│       │   ├── EmployeeController.java   # /api/employees/**
│       │   ├── ProductController.java    # /api/products/**
│       │   ├── OrderController.java      # /api/orders/**
│       │   ├── DashboardController.java  # /api/dashboard
│       │   └── NotificationController.java # /api/notifications
│       ├── security/                     # JWT Auth Layer
│       │   ├── JwtUtil.java              # Token generate/validate
│       │   ├── JwtAuthFilter.java        # OncePerRequestFilter
│       │   └── SecurityConfig.java       # Security + CORS config
│       ├── exception/                    # Error handling
│       │   ├── GlobalExceptionHandler.java
│       │   └── ResourceNotFoundException.java
│       └── config/
│           └── SwaggerConfig.java        # OpenAPI + JWT docs
│
└── frontend/                             # React + Vite
    ├── package.json
    ├── index.html
    └── src/
        ├── main.jsx                      # Entry point
        ├── App.jsx                       # Router + providers
        ├── index.css                     # Full design system
        ├── api/
        │   └── axios.js                  # Axios + JWT interceptor
        ├── context/
        │   └── AuthContext.jsx           # Global auth state
        ├── components/
        │   ├── Sidebar.jsx               # Navigation sidebar
        │   ├── Layout.jsx                # App shell
        │   └── ProtectedRoute.jsx        # Auth guard
        └── pages/
            ├── LoginPage.jsx             # JWT login
            ├── RegisterPage.jsx          # User + company creation
            ├── DashboardPage.jsx         # Charts + stats
            ├── CompanyPage.jsx           # Org details
            ├── EmployeesPage.jsx         # CRUD table
            ├── ProductsPage.jsx          # Inventory table
            ├── OrdersPage.jsx            # Order creation
            └── NotificationsPage.jsx     # Stock alerts
```

---

## 🚀 Getting Started

### Prerequisites
- **Java 17+** (Java 25 tested & supported)
- **Maven 3.8+**
- **Node.js 18+** & npm

### 1. Start the Backend

```bash
cd backend
mvn spring-boot:run
```

The API server starts at **http://localhost:8080**

- 📖 Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- 🗄️ H2 Console: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
  - JDBC URL: `jdbc:h2:mem:bmsdb`
  - Username: `sa` / Password: *(empty)*

### 2. Start the Frontend

```bash
cd frontend
npm install
npm run dev
```

The app opens at **http://localhost:5173**

### 3. Use the App

1. **Register** — creates your user account + company
2. **Login** — get a JWT token
3. **Add Employees** — build your team
4. **Add Products** — set up inventory with stock thresholds
5. **Create Orders** — auto-calculates totals & reduces stock
6. **Dashboard** — view business analytics

---

## 🔌 API Endpoints

### Auth (Public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/auth/register` | Register user + company |
| `POST` | `/api/auth/login` | Login → JWT token |

### Protected (JWT Required)
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/dashboard` | Aggregated business metrics |
| `GET` | `/api/company` | Get company details |
| `PUT` | `/api/company` | Update company |
| `GET` | `/api/employees/all` | List all employees |
| `GET` | `/api/employees?page=0&size=10` | Paginated employees |
| `POST` | `/api/employees` | Add employee |
| `PUT` | `/api/employees/{id}` | Update employee |
| `PATCH` | `/api/employees/{id}/toggle` | Toggle active/inactive |
| `GET` | `/api/products/all` | List all products |
| `GET` | `/api/products?page=0&size=10` | Paginated products |
| `POST` | `/api/products` | Add product |
| `PUT` | `/api/products/{id}` | Update product |
| `DELETE` | `/api/products/{id}` | Delete product |
| `GET` | `/api/orders` | List all orders |
| `POST` | `/api/orders` | Create order (reduces stock) |
| `GET` | `/api/notifications` | Low stock alerts |

---

## 🏗️ Architecture & Design Patterns

### Multi-Tenant Data Isolation
```
JWT Token → { email, role, companyId }
    ↓
Every Service method → filters by companyId
    ↓
Company A's data is NEVER visible to Company B
```

### Layered Architecture
```
Controller (REST) → Service (Business Logic) → Repository (JPA) → Database
     ↑                      ↑
   DTOs              Entities + Validation
```

### Key Patterns Used
| Pattern | Where | Why |
|---------|-------|-----|
| **DTO Pattern** | All APIs | Decouple API contracts from entities |
| **Builder Pattern** | Lombok `@Builder` | Clean object construction |
| **Repository Pattern** | Spring Data JPA | Abstract data access |
| **Filter Chain** | `JwtAuthFilter` | Stateless auth per request |
| **Template Method** | `OncePerRequestFilter` | Extend Spring's filter |
| **Singleton** | Spring `@Service` beans | One instance per service |
| **Observer** | React Context | Global state management |

### Transaction Management
```java
@Transactional  // Atomic operation
public OrderResponse createOrder(OrderRequest request, Long companyId) {
    // 1. Validate stock availability
    // 2. Reduce inventory
    // 3. Create order + items
    // 4. Calculate total
    // → ALL or NOTHING (rollback on failure)
}
```

---

## 🔐 Security Flow

```
1. User registers → Password hashed (BCrypt) → Saved to DB
2. User logs in → Credentials verified → JWT generated
3. JWT contains: { email, role, companyId, exp }
4. Every API call → JwtAuthFilter extracts & validates token
5. SecurityContext populated → Controller accesses user info
6. Service layer filters data by companyId from JWT
```

---

## 🎨 Frontend Design

- **Dark glassmorphism theme** with blur effects
- **CSS custom properties** for consistent theming
- **Micro-animations** (fadeIn, slideUp, hover effects)
- **Responsive** design with mobile sidebar
- **Inter** font from Google Fonts
- **Color-coded** stock indicators and role badges

---

## 📝 Interview Talking Points

1. **Multi-tenancy** — How one backend serves multiple businesses
2. **JWT stateless auth** — No server-side sessions
3. **@Transactional** — Atomic order creation with inventory updates
4. **Price snapshots** — Orders store price at time of purchase, not current price
5. **Soft deletes** — Employees deactivated, not deleted (data integrity)
6. **DTO pattern** — API response decoupled from database entities
7. **CORS configuration** — Cross-origin setup for React ↔ Spring Boot
8. **Global exception handling** — Consistent error responses with `@ControllerAdvice`
9. **Pagination** — Server-side paging with Spring Data `Pageable`
10. **React Context** — Global auth state without Redux

---

## 📄 License

This project is for educational and portfolio purposes.
