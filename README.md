# civic-problem-reporting-platform
A full-stack civic issue management platform built with Java, Spring Boot, Spring Security, Thymeleaf and MySQL, featuring role-based access, issue tracking, Razorpay payments and secure password recovery.



# 🏙️ CivicReport – Civic Problem Reporting Platform

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-Framework-green)
![Spring Security](https://img.shields.io/badge/Spring%20Security-Enabled-green)
![MySQL](https://img.shields.io/badge/MySQL-Database-blue)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-Frontend-darkgreen)
![Maven](https://img.shields.io/badge/Maven-Build-red)
![Status](https://img.shields.io/badge/Status-Active%20Development-blue)

## 📌 Project Overview

CivicReport is a full-stack web application designed to bridge
the communication gap between citizens and municipal authorities.

The platform enables citizens to report civic problems such as
damaged roads, garbage accumulation, water leakage, drainage
issues, and malfunctioning streetlights.

It provides a centralized system for reporting, assigning,
monitoring, and resolving civic issues through a structured
role-based workflow.

The application aims to improve transparency, accountability,
and efficiency in civic problem management.

## 🎯 Project Objectives

- Simplify civic issue reporting for citizens.
- Provide centralized issue management.
- Improve communication between citizens and authorities.
- Enable efficient department-wise issue assignment.
- Track issue resolution progress.
- Provide secure authentication and authorization.
- Support digital payment integration.
- Maintain transparency throughout the issue lifecycle.

## 👥 User Roles

### 1. Citizen

- Register and securely log in.
- Manage personal profile.
- Report civic issues with images and descriptions.
- Track reported issue status.
- Make payments through Razorpay.
- View payment history.
- Download payment receipts.
- Recover forgotten passwords.

### 2. Administrator

- Manage registered users.
- Manage departments and issue categories.
- Manage department heads and staff.
- Monitor reported and resolved issues.
- Review staff registration requests.
- View administrative dashboard statistics.

### 3. Department Head

- View department-related civic issues.
- Assign issues to department staff.
- Monitor assigned and resolved issues.
- Manage department staff.
- Track department performance.

### 4. Staff

- View assigned civic issues.
- Update issue progress and status.
- Upload resolution proof.
- Mark completed issues as resolved.
- Manage personal profile.

## ✨ Key Features

- Role-Based Access Control (RBAC)
- Secure Authentication and Authorization
- BCrypt Password Hashing
- Session-Based Authentication
- Email-Based Password Recovery
- Password Reset Token Expiration
- Civic Issue Reporting
- Department-Wise Issue Management
- Staff Assignment and Tracking
- Image Upload and Resolution Proof
- Issue Status History
- Razorpay Payment Gateway Integration
- Payment History and PDF Receipts
- User Profile Management
- Interactive Dashboards
- Responsive User Interface
- Environment-Based Configuration

## 🛠️ Technology Stack

| Layer | Technologies |
|-------|-------------|
| Programming Language | Java 17 |
| Backend | Spring Boot, Spring MVC |
| Security | Spring Security, BCrypt |
| ORM | Hibernate, Spring Data JPA |
| Database | MySQL |
| Frontend | Thymeleaf, HTML5, CSS3, JavaScript |
| Payment Gateway | Razorpay |
| Email Service | Spring Boot Mail, Gmail SMTP |
| PDF Generation | OpenHTMLToPDF, PDFBox |
| Build Tool | Maven |
| Version Control | Git, GitHub |
| IDE | Eclipse / Spring Tool Suite |

## 🏗️ Application Architecture

The application follows a layered architecture to maintain
separation of concerns, modularity, and maintainability.

```text
Client / Web Browser
         |
         v
Thymeleaf Presentation Layer
         |
         v
Spring Security
         |
         v
Controller Layer
         |
         v
Service Layer
         |
         v
Repository Layer
         |
         v
Hibernate / JPA
         |
         v
MySQL Database
```

## 🔄 Issue Management Workflow

```text
Citizen Reports an Issue
          |
          v
Issue Routed to Department
          |
          v
Department Head Reviews Issue
          |
          v
Issue Assigned to Staff
          |
          v
Staff Works on Resolution
          |
          v
Staff Updates Status and Uploads Proof
          |
          v
Issue Resolved
          |
          v
Citizen Tracks Final Status
```

## 📂 Project Structure

```text
civic-problem-reporting-platform/
|
├── src/
│   ├── main/
│   │   ├── java/com/techm/cprp/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   │       └── impl/
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   ├── js/
│   │       │   └── images/
│   │       ├── templates/
│   │       └── application.properties
│   │
│   └── test/
│
├── .mvn/
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## ⚙️ Prerequisites

Before running the application, ensure that the following
software is installed:

- Java Development Kit (JDK) 17
- Maven
- MySQL Server
- Git
- Eclipse, Spring Tool Suite, or IntelliJ IDEA

A Razorpay test account and a Gmail App Password are required
to configure payment and email functionality.

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/civic-problem-reporting-platform.git

cd civic-problem-reporting-platform
```

### 2. Configure MySQL Database

Create a MySQL database.

```sql
CREATE DATABASE civicreport;
```

### 3. Configure Environment Variables

The application uses environment variables to manage
sensitive credentials and environment-specific configuration.

| Variable | Description |
|----------|-------------|
| DB_URL | MySQL JDBC connection URL |
| DB_USERNAME | MySQL username |
| DB_PASSWORD | MySQL password |
| RAZORPAY_KEY_ID | Razorpay API key ID |
| RAZORPAY_KEY_SECRET | Razorpay API secret |
| MAIL_USERNAME | Sender Gmail address |
| MAIL_PASSWORD | Gmail App Password |
| APP_BASE_URL | Application base URL |

Example database URL:

```text
jdbc:mysql://localhost:3306/civicreport
```

Example local application URL:

```text
http://localhost:8080
```

Configure these variables in your IDE or operating system
before starting the application.

Never commit actual passwords, API secrets, or private
environment configuration files to GitHub.

### 4. Build the Application

```bash
mvn clean package
```

### 5. Run the Application

```bash
mvn spring-boot:run
```

### 6. Access the Application

Open the following URL in your browser:

```text
http://localhost:8080
```

## 🔐 Security Features

- Spring Security-based authentication.
- Role-based authorization for protected resources.
- BCrypt password hashing.
- Secure password recovery through email.
- Hashed password reset tokens.
- Time-limited password reset links.
- Token invalidation after successful password reset.
- Externalized database and API credentials.

## 🌿 Git Branching Strategy

The project follows a structured branching strategy
to support development, testing, and releases.

| Branch | Purpose |
|--------|---------|
| main | Stable production-ready code |
| develop | Development and integration |
| feature/* | New feature implementation |
| bugfix/* | Bug fixes |
| hotfix/* | Critical production fixes |

Planned development workflow:

```text
Feature Branch
      |
      v
Pull Request
      |
      v
CI Validation
      |
      v
Develop Branch
      |
      v
Release Pull Request
      |
      v
Main Branch
      |
      v
Production Deployment
```

## 🐳 DevOps and Deployment Roadmap

The project is being extended with an automated
build and deployment process.

- [ ] Dockerize the Spring Boot application.
- [ ] Configure Docker Compose with MySQL.
- [ ] Implement persistent database and upload volumes.
- [ ] Configure GitHub Actions CI pipeline.
- [ ] Build and publish versioned Docker images.
- [ ] Deploy the application to AWS EC2.
- [ ] Implement automated CD pipeline.
- [ ] Configure acceptance and production environments.
- [ ] Configure HTTPS and domain name.
- [ ] Implement application monitoring and rollback.

### Planned Deployment Architecture

```text
Developer
    |
    v
GitHub Repository
    |
    v
GitHub Actions CI/CD
    |
    v
Docker Hub
    |
    v
AWS EC2
    |
    v
Docker Compose
    |
    ├── Spring Boot Application
    ├── MySQL Database
    └── Persistent Storage
```

## 📸 Application Screenshots

Application screenshots will be added here to demonstrate:

- Home Page
- Sign In and Registration
- Citizen Dashboard
- Administrator Dashboard
- Department Head Dashboard
- Staff Dashboard
- Civic Issue Reporting
- Payment Checkout
- Forgot and Reset Password

## 🔮 Future Enhancements

- Email notifications for issue status updates.
- Location-based issue reporting.
- Map integration for civic issues.
- Advanced search and filtering.
- REST API development.
- Automated unit and integration testing.
- Application monitoring and centralized logging.
- Cloud-based file storage.
- AI-assisted civic issue categorization.

## 👨‍💻 Author

**Akhil Chaurasiya**

Java Backend Developer | Spring Boot | MySQL

Passionate about building scalable, secure, and maintainable
backend applications and exploring cloud deployment and
DevOps practices.

## 📌 Project Status

Core application functionality is implemented.

Dockerization, automated CI/CD, cloud deployment, and
production security improvements are planned as the
next stages of development.

---

If you find this project useful, consider giving it a ⭐.

