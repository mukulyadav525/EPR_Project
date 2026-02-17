# University ERP System

A comprehensive Enterprise Resource Planning (ERP) system for universities, built with Java Swing for the UI and MySQL for data persistence. The system supports three user roles: Admin, Instructor, and Student.

## Features

- **Authentication & Authorization**: Secure login system with role-based access control
- **Admin Dashboard**: Manage users, courses, sections, and instructor assignments
- **Instructor Dashboard**: View assigned sections, enter grades, and manage course materials
- **Student Dashboard**: View enrolled courses, check grades, and manage enrollments
- **Grade Management**: Comprehensive grading system with weighted components
- **Report Generation**: Export data to CSV and PDF formats
- **Notification System**: Real-time notifications for students and instructors

## Prerequisites

Before running this application, ensure you have the following installed:

1. **Java Development Kit (JDK) 17 or higher**
   - Download from: https://www.oracle.com/java/technologies/downloads/
   - Verify installation: `java -version`

2. **Apache Maven 3.6 or higher**
   - Download from: https://maven.apache.org/download.cgi
   - Verify installation: `mvn -version`

3. **MySQL Server 8.0 or higher**
   - Download from: https://dev.mysql.com/downloads/mysql/
   - Verify installation: `mysql --version`

## Database Setup

### Step 1: Create Databases

Start MySQL and create the required databases:

```sql
-- Connect to MySQL
mysql -u root -p

-- Create the databases
CREATE DATABASE auth_db;
CREATE DATABASE erp_db;

-- Verify databases were created
SHOW DATABASES;

-- Exit MySQL
EXIT;
```

### Step 2: Create Database Tables

Run the following SQL scripts to create the required tables:

**For auth_db:**
```sql
USE auth_db;

CREATE TABLE users_auth (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    role VARCHAR(20) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    last_login TIMESTAMP NULL
);

-- Create default admin user (username: admin, password: admin123)
INSERT INTO users_auth (username, role, password_hash, status) 
VALUES ('admin', 'ADMIN', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE');
```

**For erp_db:**
```sql
USE erp_db;

CREATE TABLE students (
    student_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    roll_no VARCHAR(20) UNIQUE NOT NULL,
    program VARCHAR(100),
    year INT,
    FOREIGN KEY (user_id) REFERENCES auth_db.users_auth(user_id)
);

CREATE TABLE instructors (
    instructor_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    department VARCHAR(100),
    FOREIGN KEY (user_id) REFERENCES auth_db.users_auth(user_id)
);

CREATE TABLE courses (
    code VARCHAR(20) PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    credits INT NOT NULL,
    registration_deadline DATE,
    drop_deadline DATE
);

CREATE TABLE sections (
    section_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    course_code VARCHAR(20) NOT NULL,
    instructor_id BIGINT,
    day_time VARCHAR(100),
    room VARCHAR(50),
    capacity INT,
    semester VARCHAR(20),
    year INT,
    FOREIGN KEY (course_code) REFERENCES courses(code),
    FOREIGN KEY (instructor_id) REFERENCES instructors(instructor_id)
);

CREATE TABLE enrollments (
    enrollment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    section_id BIGINT NOT NULL,
    status VARCHAR(20) DEFAULT 'ENROLLED',
    UNIQUE KEY unique_enrollment (student_id, section_id),
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (section_id) REFERENCES sections(section_id)
);

CREATE TABLE grades (
    grade_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    enrollment_id BIGINT NOT NULL,
    component VARCHAR(50),
    score DECIMAL(5,2),
    final_grade VARCHAR(5),
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id)
);

CREATE TABLE settings (
    `key` VARCHAR(100) PRIMARY KEY,
    `value` TEXT
);
```

### Step 3: Configure Database Connection

1. **Copy the template file:**
   ```bash
   cp src/main/resources/db.properties.template src/main/resources/db.properties
   ```

2. **Edit `src/main/resources/db.properties`** with your MySQL credentials:
   ```properties
   # Auth Database
   auth.jdbc.url=jdbc:mysql://localhost:3306/auth_db
   auth.db.user=root
   auth.db.pass=YOUR_MYSQL_PASSWORD
   
   # ERP Database
   erp.jdbc.url=jdbc:mysql://localhost:3306/erp_db
   erp.db.user=root
   erp.db.pass=YOUR_MYSQL_PASSWORD
   ```

3. **Important**: Never commit `db.properties` to version control! It's already excluded in `.gitignore`.

## Building and Running

### Option 1: Using Maven

```bash
# Clean and compile the project
mvn clean compile

# Run the application
mvn exec:java -Dexec.mainClass="edu.univ.erp.MainApp"
```

### Option 2: Using IDE

1. Import the project as a Maven project in your IDE (IntelliJ IDEA, Eclipse, etc.)
2. Let the IDE download dependencies
3. Run the `MainApp.java` class

### Option 3: Create JAR and Run

```bash
# Package the application
mvn clean package

# Run the JAR (with dependencies)
java -jar target/university-erp-1.0-SNAPSHOT.jar
```

## Default Login Credentials

After setting up the databases, you can log in with:

- **Username**: `admin`
- **Password**: `admin123`
- **Role**: Admin

**Important**: Change the default admin password after first login!

## Project Structure

```
university-erp/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── edu/univ/erp/
│   │   │       ├── MainApp.java          # Application entry point
│   │   │       ├── api/                  # API layer
│   │   │       ├── auth/                 # Authentication
│   │   │       ├── data/                 # Data repositories
│   │   │       ├── domain/               # Domain models
│   │   │       ├── service/              # Business logic
│   │   │       ├── ui/                   # Swing UI components
│   │   │       └── util/                 # Utilities
│   │   └── resources/
│   │       ├── db.properties.template    # Database config template
│   │       └── schema-notes.txt          # Database schema notes
│   └── test/                             # Unit tests
├── pom.xml                               # Maven configuration
├── .gitignore                            # Git ignore rules
└── README.md                             # This file
```

## Troubleshooting

### Database Connection Issues

**Error**: `Failed to initialize database connection pools`

**Solutions**:
1. Verify MySQL is running: `mysql -u root -p`
2. Check that databases exist: `SHOW DATABASES;`
3. Verify credentials in `db.properties`
4. Ensure MySQL is listening on port 3306

### Compilation Errors

**Error**: `Package does not exist` or dependency issues

**Solution**: Clean and rebuild
```bash
mvn clean install -U
```

### Application Won't Start

**Error**: `db.properties not found`

**Solution**: Make sure you've created `db.properties` from the template:
```bash
cp src/main/resources/db.properties.template src/main/resources/db.properties
```

## Development

### Adding New Features

1. Create domain models in `domain/` package
2. Add repository classes in `data/` package
3. Implement business logic in `service/` package
4. Create API endpoints in `api/` package
5. Build UI components in `ui/` package

### Running Tests

```bash
mvn test
```

## Technologies Used

- **Java 17**: Core programming language
- **Swing**: GUI framework
- **MySQL**: Database
- **HikariCP**: Connection pooling
- **BCrypt**: Password hashing
- **OpenCSV**: CSV export
- **OpenPDF**: PDF generation
- **Maven**: Build and dependency management

## Security Notes

- Passwords are hashed using BCrypt before storage
- Database credentials should never be committed to version control
- Use strong passwords for production deployments
- Change default admin credentials immediately
- Consider using environment variables for production credentials

## License

This project is for educational purposes.

## Support

For issues or questions, please refer to the project documentation or contact the development team.
