# Employee Management System

A comprehensive Java-based Employee Management System with role-based access control, salary management, and automated reporting capabilities.

## 🚀 Features

### Core Functionality
- **Role-Based Access Control**: Admin, Manager, and Employee roles with different permissions
- **Employee CRUD Operations**: Add, update, delete, and search employees with validation
- **Salary Management**: Automatic calculation of net salary with allowances, deductions, and tax
- **Report Generation**: Automated CSV/TXT reports for payroll and department analytics
- **User Account Management**: Create and manage login accounts for employees

### Technical Features
- **Database Integration**: MySQL with JDBC using PreparedStatement
- **Multithreading**: Batch processing for payroll and report generation
- **Logging**: Comprehensive logging with Log4j2
- **Input Validation**: Robust validation for all user inputs
- **Exception Handling**: Comprehensive error handling throughout
- **Unit Testing**: JUnit tests for data access and service layers

## 🛠️ Technology Stack

- **Backend**: Java 17, Core Java (OOP, Collections, Exception Handling, Multithreading, File I/O)
- **Database**: MySQL 8.0
- **Build Tool**: Maven 3.9+
- **Testing**: JUnit 5
- **Logging**: Log4j2
- **Database Access**: JDBC with PreparedStatement

## 📁 Project Structure

```
EmployeeManagementSystem/
├── src/main/java/com/ems/
│   ├── model/          # Entity classes (Employee, User, Department)
│   ├── dao/            # Data Access Objects (EmployeeDAO, UserDAO)
│   ├── service/        # Business logic (SalaryService, ReportService)
│   ├── util/           # Utilities (DBConnection, ValidationUtil)
│   └── app/            # Main application (MainApp)
├── src/test/java/      # JUnit test cases
├── src/main/resources/ # Configuration files
├── pom.xml            # Maven configuration
└── README.md          # Project documentation
```

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.9+

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd EmployeeManagementSystem
   ```

2. **Set up MySQL database**
   ```sql
   CREATE DATABASE ems_db;
   USE ems_db;
   ```

3. **Configure database connection**
   Edit `src/main/resources/database.properties`:
   ```properties
   db.url=jdbc:mysql://localhost:3306/ems_db?useSSL=false&serverTimezone=UTC
   db.username=your_username
   db.password=your_password
   ```

4. **Build and run**
   ```bash
   mvn clean package
   java -jar target/employee-management-system-1.0.0.jar
   ```

## 👥 User Roles

### Admin
- Full access to all features
- Add/update/delete employees
- Create user accounts
- Generate reports and payslips
- Manage system settings

### Manager
- View all employees
- Search employees
- Generate department reports
- Generate payslips

### Employee
- View own details
- Access limited features

## 🔐 Default Login Credentials

- **Admin**: `admin` / `admin123`
- **Manager**: `jane.smith` / `password123`

## 📊 Key Features in Detail

### Salary Calculation
```
Net Salary = Basic Salary + Allowances - Deductions - Tax
```

### Report Generation
- Monthly payroll reports
- Department-wise employee lists
- Salary statistics
- Export in CSV/TXT formats

### Data Validation
- Employee ID uniqueness
- Email format validation
- Phone number validation
- Salary range validation
- Date format validation

## 🧪 Testing

Run the test suite:
```bash
mvn test
```

## 📝 API Documentation

The application uses a console-based interface with the following main operations:

### Employee Management
- Add Employee
- Update Employee
- Delete Employee
- View All Employees
- Search Employees

### User Management
- Create User Account
- Role-based Authentication

### Reporting
- Generate Payroll Reports
- Generate Department Reports
- Export to CSV/TXT

## 🔧 Configuration

### Database Configuration
Edit `src/main/resources/database.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/ems_db?useSSL=false&serverTimezone=UTC
db.username=root
db.password=your_password
db.driver=com.mysql.cj.jdbc.Driver
```

### Logging Configuration
Logging is configured in `src/main/resources/log4j2.xml` with:
- Console output
- File output
- Rolling file appender

## 🚀 Performance Features

- **Connection Pooling**: Efficient database connection management
- **Multithreading**: Parallel processing for batch operations
- **PreparedStatement**: SQL injection prevention and performance optimization
- **Stream API**: Efficient data processing using Java 8+ features

## 🔒 Security Features

- **SQL Injection Prevention**: Using PreparedStatement
- **Input Validation**: Comprehensive validation for all inputs
- **Role-Based Access**: Granular permission system
- **Password Protection**: Secure password handling

## 📈 Future Enhancements

- Web-based interface using Spring Boot
- RESTful API development
- Advanced reporting with charts
- Email integration for payslip delivery
- Mobile application support

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👨‍💻 Author

[Your Name]
- LinkedIn: [Your LinkedIn]
- Email: [Your Email]
- GitHub: [Your GitHub]

---

**Note**: This project demonstrates proficiency in Core Java, database management, software architecture, and enterprise application development principles.
