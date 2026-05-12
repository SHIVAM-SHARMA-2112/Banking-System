# Banking System

A secure, servlet-based banking management system built with Java, MySQL, and Bootstrap 5.

## Features

- **Role-based Access Control**: Separate admin and user interfaces
- **Account Management**: Create, delete, and view accounts
- **Transactions**: Secure deposit and withdrawal operations with transaction history
- **Security**:
  - Passwords hashed using PBKDF2 with salt
  - Session-based authentication with timeout (30 minutes)
  - CSRF protection on all state-changing operations
  - Input validation on server side
  - SQL injection prevention via PreparedStatements
- **Responsive UI**: Bootstrap 5 design with alert notifications
- **Transaction History**: Complete audit trail for all accounts

## Technology Stack

- Java 8+ (Servlet 3.1)
- MySQL 8+
- JSP for views
- Bootstrap 5.3 for frontend
- No external framework (pure servlets)

## Project Structure

```
src/
├── controller/   - HTTP request handlers (Servlets)
├── dao/          - Database access objects
├── model/        - Data classes (User, Account, Transaction)
├── service/      - Business logic layer
├── util/         - Utilities (Config, PasswordHasher, CSRFGuard, Alert, Validator)
├── filter/       - Servlet filters (AuthFilter, CSRFFilter)
└── listener/     - Application lifecycle (AppInitializer)

web/
├── WEB-INF/
│   ├── web.xml           - Servlet & filter configuration
│   ├── jsp/              - JSP view pages
│   │   ├── admin/
│   │   ├── user/
│   │   ├── includes/
│   │   └── common/
│   └── classes/          - Compiled classes (auto)
└── index.html, Admin.html, User.html, Front.html - Public pages
```

## Setup Instructions

### Prerequisites

- Java Development Kit (JDK) 8 or higher
- Apache Tomcat 9+ (or any Servlet 3.1+ container)
- MySQL Server 8.0+ (or MariaDB)

### Database Setup

1. Start MySQL server.
2. Create the database schema:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
   This will create a database named `banking` and all required tables.

3. (Optional) The default admin account will be created automatically on first startup:
   - Username: `admin`
   - Password: `admin123`
   **Important**: Change this password after first login.

### Application Configuration

Edit `config/config.properties` to match your environment:

```properties
db.url=jdbc:mysql://localhost:3306/banking?useSSL=false&serverTimezone=UTC
db.username=root
db.password=your_password
```

### Build and Deploy

**Option A: Manual Compilation**

```bash
# Create output directory
mkdir -p web/WEB-INF/classes

# Compile all Java sources
javac -cp "lib/*" -d web/WEB-INF/classes $(find src -name "*.java")

# Package as WAR (or deploy exploded)
cd web
jar cvf banking.war *
```

**Option B: Deploy Exploded Directory to Tomcat**

1. Compile classes into `web/WEB-INF/classes/`
2. Copy the entire `web/` directory to Tomcat's `webapps/banking/`
3. Ensure `config/config.properties` is on the classpath (place under `WEB-INF/classes/config/config.properties`)

**Option C: Using Eclipse/IntelliJ**

Import as Dynamic Web Project and add the `lib/*` jars to the build path. Deploy to Tomcat directly.

### Dependencies

All required libraries are in the `lib/` directory:

- `mysql-connector-j-9.2.0.jar` - MySQL JDBC driver
- `servlet-api.jar` - Servlet API (provided by container; keep for compilation only)

Make sure these jars are included in the build classpath.

## Running the Application

1. Start Tomcat server.
2. Open browser and navigate to: `http://localhost:8080/bank/` (or your context path)
3. You will see the landing page (`Front.html`). Click "Login to Bank".
4. Login as admin (`admin` / `admin123`) or register a new user account via admin panel.

## Usage

### Admin

After logging in:
- **Dashboard**: View system statistics
- **Add Account**: Create a new user account (account number auto-generated)
- **Remove Account**: Delete a user account by account number
- **View All Users**: List all registered users with balances
- **Total Balance**: See total deposits across all accounts

### User

After logging in (account created by admin):
- **Dashboard**: View account information and recent transactions
- **Deposit**: Add money to account (records transaction)
- **Withdraw**: Remove money from account (checks balance)
- **Check Balance**: View current balance
- **Transactions**: View full transaction history with optional date filtering

## Security Features

- **Password Hashing**: All passwords stored as PBKDF2-HMAC-SHA256 hashes with random salt.
- **CSRF Protection**: Every state-changing form includes a token validated on submission.
- **Session Management**: HttpOnly cookies, session fixation protection (regenerated on login), 30-minute timeout.
- **Input Validation**: Server-side validation for all user inputs (account numbers, amounts, phone numbers).
- **SQL Injection Prevention**: All database queries use prepared statements.
- **XSS Prevention**: JSP pages use scriptlets (avoiding EL injection) and output sanitization where needed.
- **Role-Based Access**: Admin URLs (`/admin/*`) accessible only to ADMIN role; user URLs (`/user/*`) only to USER role.

## Default Credentials

- **Admin**:
  - Username: `admin`
  - Password: `admin123`
  **Change this immediately after first login.**

## Database Schema

Three main tables:

- `admin_info`: Stores admin usernames and password hashes.
- `users`: Stores user accounts (account_number, user_name, phone_number, password_hash, balance, role, created_at).
- `transactions`: Audit log of all deposits/withdrawals (type, amount, balance_after, description, created_at).

See `database/schema.sql` for exact DDL.

## Development Notes

### Adding New Features

1. Add models in `src/model/`
2. Add data access methods in appropriate DAO (`src/dao/`)
3. Add business logic in service layer (`src/service/`)
4. Create controller servlet (`src/controller/`) and map URL in `web.xml` or use `@WebServlet`
5. Create JSP view under `web/WEB-INF/jsp/`
6. Use `Alert` objects for feedback, stored in session.

### Debugging

- Enable logging (currently uses `System.out`/`System.err`). For production, integrate SLF4J/Logback.
- Check Tomcat logs for errors during initialization.

## Future Enhancements

- Email notifications for transactions
- Password reset functionality
- Account-to-account transfers
- Interest calculation on balances
- Admin dashboard charts
- REST API for mobile clients
- Unit and integration tests

## Disclaimer

This is an educational project. Not intended for production use without further security hardening.
"# Bank-Management-System" 
