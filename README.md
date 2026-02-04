# Expense Tracker API

A RESTful API backend for the Expense Tracker application, built with Spring Boot. Provides user authentication, expense tracking, receipt OCR processing, budget management, and more.

## About

The Expense Tracker API handles all backend operations including:

- **JWT Authentication** - Secure user registration, login, and session management
- **Expense Management** - CRUD operations for expense records
- **Receipt Processing** - PDF OCR with AI-powered data extraction using OpenAI
- **Category Management** - Custom expense categories
- **Budget Management** - Set and track spending budgets per category
- **User Management** - Profile management and device-based session control

## Features

| Feature                   | Description                                          |
| ------------------------- | ---------------------------------------------------- |
| **JWT Authentication**    | Secure token-based auth with configurable expiration |
| **Single Device Session** | Only one device allowed per user at a time           |
| **Receipt OCR**           | Automatic data extraction from PDF bank receipts     |
| **Location Tracking**     | Store GPS coordinates with expenses                  |
| **File Upload**           | Secure PDF receipt storage with user isolation       |
| **Budget Alerts**         | Configurable alert thresholds for budgets            |

## Tech Stack

| Component          | Technology                          |
| ------------------ | ----------------------------------- |
| **Framework**      | Spring Boot 4.0.2                   |
| **Language**       | Java 21                             |
| **Database**       | PostgreSQL                          |
| **ORM**            | Spring Data JPA (Hibernate)         |
| **Security**       | Spring Security + JWT (jjwt 0.12.6) |
| **PDF Processing** | Apache PDFBox 2.0.30                |
| **AI/OCR**         | OpenAI Java SDK 4.17.0              |
| **Validation**     | Jakarta Validation                  |
| **Env Config**     | dotenv-java 3.0.0                   |
| **Build Tool**     | Maven                               |

## Prerequisites

Before running this application, ensure you have:

- **Java 21** - [Download](https://adoptium.net/)
- **Maven 3.8+** - [Download](https://maven.apache.org/download.cgi)
- **PostgreSQL 14+** - [Download](https://www.postgresql.org/download/)
- **OpenAI API Key** - [Get yours](https://platform.openai.com/api-keys)

## Setup Instructions

### 1. Clone & Navigate

```bash
cd expense-tracker-api
```

### 2. Configure Environment Variables

Create a `.env` file in the project root:

```env
# Database
DB_HOST=localhost
DB_PORT=5432
DB_NAME=expense_tracker
DB_USERNAME=postgres
DB_PASSWORD=your_password

# JWT Secret (generate a secure random string)
JWT_SECRET=your_very_secure_secret_key_at_least_256_bits

# JWT Expiration (in milliseconds)
JWT_EXPIRATION=3600000

# OpenAI API Key (for receipt OCR)
OPENAI_API_KEY=sk-your-openai-api-key

# File Upload
FILE_UPLOAD_DIR=uploads
```

### 3. Setup PostgreSQL Database

```sql
CREATE DATABASE expense_tracker;
```

The application will auto-create tables on first run using Hibernate.

### 4. Build & Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

**Logs**: Application logs are written to `./logs/expense-tracker-api.log`

## Available Maven Commands

| Command               | Description         |
| --------------------- | ------------------- |
| `mvn clean install`   | Build the project   |
| `mvn spring-boot:run` | Run the application |
| `mvn test`            | Run tests           |
| `mvn clean package`   | Build JAR file      |

## Project Structure

```
expense-tracker-api/
├── src/main/java/com/expensetracker/api/
│   ├── config/              # Security, JWT, app configuration
│   │   ├── ApplicationConfiguration.java
│   │   ├── DotenvConfig.java
│   │   ├── JwtAuthenticationFilter.java
│   │   └── SecurityConfiguration.java
│   ├── controller/          # REST API endpoints
│   │   ├── AuthenticationController.java
│   │   ├── BudgetController.java
│   │   ├── CategoryController.java
│   │   ├── ExpenseController.java
│   │   ├── ReceiptController.java
│   │   ├── ReceiptViewController.java
│   │   └── UserController.java
│   ├── dto/                 # Data Transfer Objects
│   │   ├── BudgetDto.java
│   │   ├── CategoryDto.java
│   │   ├── ExpenseDto.java
│   │   ├── LoginResponse.java
│   │   ├── LoginUserDto.java
│   │   └── RegisterUserDto.java
│   ├── entity/              # JPA Entities
│   │   ├── Budget.java
│   │   ├── Category.java
│   │   ├── Expense.java
│   │   ├── Receipt.java
│   │   └── User.java
│   ├── exception/           # Global exception handling
│   │   └── GlobalExceptionHandler.java
│   ├── repository/          # JPA Repositories
│   │   ├── BudgetRepository.java
│   │   ├── CategoryRepository.java
│   │   ├── ExpenseRepository.java
│   │   ├── ReceiptRepository.java
│   │   └── UserRepository.java
│   └── service/             # Business logic
│       ├── AuthenticationService.java
│       ├── BudgetService.java
│       ├── CategoryService.java
│       ├── ExpenseService.java
│       ├── FileStorageService.java
│       ├── JwtService.java
│       ├── OpenAiService.java
│       └── UserService.java
└── src/main/resources/
    └── application.properties
```

## API Endpoints

### Authentication

| Method | Endpoint           | Description           |
| ------ | ------------------ | --------------------- |
| POST   | `/api/auth/signup` | Register new user     |
| POST   | `/api/auth/login`  | Login & get JWT token |

### Users

| Method | Endpoint        | Description              |
| ------ | --------------- | ------------------------ |
| GET    | `/api/users/me` | Get current user profile |
| GET    | `/api/users/`   | Get all users            |

### Categories

| Method | Endpoint               | Description         |
| ------ | ---------------------- | ------------------- |
| GET    | `/api/categories`      | Get all categories  |
| POST   | `/api/categories`      | Create new category |
| GET    | `/api/categories/{id}` | Get category by ID  |
| PUT    | `/api/categories/{id}` | Update category     |
| DELETE | `/api/categories/{id}` | Delete category     |

### Expenses

| Method | Endpoint                         | Description                |
| ------ | -------------------------------- | -------------------------- |
| GET    | `/api/expenses`                  | Get all expenses           |
| POST   | `/api/expenses`                  | Create expense             |
| GET    | `/api/expenses/{id}`             | Get expense by ID          |
| GET    | `/api/expenses/by-date-range`    | Get expenses by date range |
| GET    | `/api/expenses/by-category/{id}` | Get expenses by category   |
| DELETE | `/api/expenses/{id}`             | Delete expense             |

### Receipts

| Method | Endpoint                 | Description               |
| ------ | ------------------------ | ------------------------- |
| POST   | `/api/receipts/upload`   | Upload PDF & extract data |
| GET    | `/api/receipts/view`     | View receipt PDF          |
| GET    | `/api/receipts/download` | Download receipt PDF      |

### Budgets

| Method | Endpoint                        | Description             |
| ------ | ------------------------------- | ----------------------- |
| GET    | `/api/budgets`                  | Get all budgets         |
| POST   | `/api/budgets`                  | Create budget           |
| GET    | `/api/budgets/{id}`             | Get budget by ID        |
| PUT    | `/api/budgets/{id}`             | Update budget           |
| DELETE | `/api/budgets/{id}`             | Delete budget           |
| GET    | `/api/budgets/active`           | Get active budgets      |
| GET    | `/api/budgets/by-category/{id}` | Get budgets by category |

## Authentication Flow

1. **Signup**: User registers → Returns user entity
2. **Login**: User credentials → Returns JWT token (1 hour validity)
3. **Authenticated Request**: Include `Authorization: Bearer <token>` header
4. **Token Validation**: JWT filter validates token on protected endpoints

## Single Device Session

Each user can only be logged in from one device at a time:

- On login, a new `deviceId` is generated and stored
- Any existing session from another device is invalidated
- The JWT token contains the deviceId for validation

## File Storage

Uploaded receipts are stored in the `uploads/` directory:

```
uploads/
├── {user_id}/
│   ├── {timestamp}.pdf
│   └── {timestamp}.pdf
└── {user_id}/
    └── {timestamp}.pdf
```

File path format: `{userId}/{yyyyMMdd_HHmmss}.pdf`

## Environment Variables

| Variable          | Required | Default         | Description            |
| ----------------- | -------- | --------------- | ---------------------- |
| `DB_HOST`         | Yes      | localhost       | Database host          |
| `DB_PORT`         | Yes      | 5432            | Database port          |
| `DB_NAME`         | Yes      | expense_tracker | Database name          |
| `DB_USERNAME`     | Yes      | postgres        | Database user          |
| `DB_PASSWORD`     | Yes      | -               | Database password      |
| `JWT_SECRET`      | Yes      | -               | JWT signing secret     |
| `JWT_EXPIRATION`  | No       | 3600000         | Token expiry (ms)      |
| `OPENAI_API_KEY`  | Yes      | -               | OpenAI API key for OCR |
| `FILE_UPLOAD_DIR` | No       | uploads         | Upload directory       |
