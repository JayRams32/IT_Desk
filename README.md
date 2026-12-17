# IT_Desk

A full-stack IT Service Management (ITSM) platform built with Java Spring Boot. IT_Desk helps organisations manage support requests, track incidents, monitor service levels, and manage IT resources through a centralised dashboard.

**GitHub Repository:** https://github.com/JayRams32/IT_Desk

## Features

- **Authentication and access control** – secure login with administrator and technician roles.
- **Ticket management** – create, assign, prioritise, track, and resolve IT support tickets.
- **Technician workspace** – dedicated workspace for technicians to manage assigned tickets.
- **Dashboard and analytics** – operational metrics, ticket trends, priority breakdowns, and technician workload.
- **SLA monitoring** – priority-based service deadlines, warnings, and escalation monitoring.
- **Email notifications** – email alerts for relevant ticket and account events.
- **Password reset** – email-based password reset functionality.
- **IT asset management** – manage organisational IT assets.
- **Employee management** – maintain employee records.
- **Department management** – organise employees and departments.
- **User management** – manage application accounts and roles.

## Technology Stack

| Area | Technology |
|---|---|
| Language | Java |
| Backend | Spring Boot |
| Security | Spring Security |
| Data access | Spring Data JPA, Hibernate |
| Database | H2 |
| Frontend | Thymeleaf, HTML, CSS, JavaScript |
| Email | Spring Mail |
| Build tool | Maven |
| Testing | JUnit, Spring Boot Test |

## Getting Started

### Prerequisites

- Java 26 or a compatible configured Java environment
- Git
- Internet connection for the initial Maven dependency download

### Clone the repository

```bash
git clone https://github.com/JayRams32/IT_Desk.git
cd IT_Desk
```

### Configure initial accounts

Set passwords through environment variables before starting the application.

```bash
export ITDESK_ADMIN_PASSWORD='your-admin-password'
export ITDESK_TECHNICIAN_PASSWORD='your-technician-password'
export ITDESK_TECHNICIAN_EMAIL='technician@example.com'
```

The application creates the initial administrator and technician accounts only when they do not already exist. Passwords are stored as encoded hashes.

### Configure email (optional)

For email notifications and password reset emails, configure your SMTP credentials:

```bash
export MAIL_USERNAME='your-email@gmail.com'
export MAIL_PASSWORD='your-gmail-app-password'
```

Use a Gmail App Password where applicable. Do not commit passwords, app passwords, or other secrets to GitHub.

### Run the application

```bash
./mvnw spring-boot:run
```

Open the application at:

http://localhost:8080

### Run tests

```bash
./mvnw clean test
```

## Database

The application uses a persistent local H2 database.

Database location:

```text
data/itdesk
```

The database directory is excluded from Git to prevent local application data from being published. Hibernate uses schema update mode to preserve existing data while applying compatible schema changes.

A fresh installation creates its own local database.

## Project Structure

```text
IT_Desk/
├── src/
│   ├── main/
│   │   ├── java/com/itdesk/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   └── js/
│   │       ├── templates/
│   │       └── application.properties
│   └── test/
├── .mvn/
├── mvnw
├── pom.xml
└── README.md
```

## Security Notes

- Configure passwords and email credentials through environment variables.
- Never commit `.env` files, database files, or personal credentials.
- The included H2 database is intended for local development.
- Before production deployment, configure a production-grade database, HTTPS, secure secret management, and appropriate access restrictions.

## Author

**Jay Rams**

Computer Science | Java | Spring Boot | Software Development

GitHub: https://github.com/JayRams32

## Application Screenshots

The following screenshots demonstrate the IT_Desk application interface and its core workflows.

### Screenshot 1
![IT Desk Screenshot 1](screenshots/screenshot-1.png)

### Screenshot 2
![IT Desk Screenshot 2](screenshots/screenshot-2.png)

### Screenshot 3
![IT Desk Screenshot 3](screenshots/screenshot-3.png)

### Screenshot 4
![IT Desk Screenshot 4](screenshots/screenshot-4.png)

## Application Screenshots

The following screenshots demonstrate the IT_Desk application interface and its core workflows.

### Screenshot 1
![IT Desk Screenshot 1](screenshots/screenshot-1.png)

### Screenshot 2
![IT Desk Screenshot 2](screenshots/screenshot-2.png)

### Screenshot 3
![IT Desk Screenshot 3](screenshots/screenshot-3.png)

### Screenshot 4
![IT Desk Screenshot 4](screenshots/screenshot-4.png)
