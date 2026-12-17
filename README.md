# IT_Desk

A full-stack IT Service Management (ITSM) platform built with Java and Spring Boot. IT_Desk helps organisations manage support requests, track incidents, monitor service levels, and manage IT resources through a centralised dashboard.

<p>
  <a href="https://it-desk-6z1w.onrender.com"><strong>Live application</strong></a> ·
  <a href="https://github.com/JayRams32/IT_Desk"><strong>GitHub repository</strong></a>
</p>

## Overview

IT_Desk provides a central workspace for IT support operations, with role-based access for administrators and technicians.

## Features

- **Authentication and access control** with administrator and technician roles.
- **Ticket management** to create, assign, prioritise, track, and resolve support tickets.
- **Technician workspace** for managing assigned tickets.
- **Dashboard and analytics** for operational metrics, ticket trends, priority breakdowns, and technician workload.
- **SLA monitoring** with priority-based deadlines, warnings, and escalation monitoring.
- **Email notifications** for ticket creation, assignment, resolution, and password reset using the Resend email API.
- **Password reset** with time-limited email reset links.
- **IT asset management** for organisational equipment.
- **Employee and department management**.
- **User management** for application accounts and roles.

## Technology Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot 4.2 |
| Security | Spring Security |
| Data access | Spring Data JPA, Hibernate |
| Local database | H2 (persistent file database) |
| Production database | PostgreSQL (Neon) |
| Frontend | Thymeleaf, HTML, CSS, JavaScript |
| Email delivery | Resend REST API |
| Build | Maven |
| Hosting | Render (Docker) |

## Live Deployment

The production application is hosted on Render and uses a Neon PostgreSQL database.

- **Application:** https://it-desk-6z1w.onrender.com
- **Repository:** https://github.com/JayRams32/IT_Desk

The production database is separate from the local H2 database. A fresh production deployment does not automatically contain local development records.

## Getting Started

### Prerequisites

- Java 21
- Git
- Internet connection for Maven dependency downloads

### Clone the repository

```bash
git clone https://github.com/JayRams32/IT_Desk.git
cd IT_Desk
```

### Configure initial accounts

Set the initial account passwords before starting the application:

```bash
export ITDESK_ADMIN_PASSWORD='your-admin-password'
export ITDESK_TECHNICIAN_PASSWORD='your-technician-password'
export ITDESK_TECHNICIAN_EMAIL='technician@example.com'
```

The application creates the initial administrator and technician accounts only when those usernames do not already exist. Passwords are stored as encoded hashes. Existing accounts are not overwritten.

### Configure email with Resend

Email delivery uses the Resend HTTPS API, so the deployed application does not depend on outbound SMTP.

1. Create an account at [Resend](https://resend.com/).
2. Create an API key with **Sending access**.
3. Add and verify a sending domain in Resend if you want to deliver to arbitrary recipient addresses.
4. Configure the environment variables:

```bash
export RESEND_API_KEY='re_your_api_key'
export RESEND_FROM_EMAIL='IT Desk <notifications@your-verified-domain.com>'
```

For an initial test, Resend provides the sender `onboarding@resend.dev`, but its sandbox is restricted to the email address associated with your Resend account. A verified domain is required for normal delivery to other recipients.

Never commit API keys, passwords, or other secrets to GitHub.

### Run locally

```bash
./mvnw spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080).

### Run tests

```bash
./mvnw clean test
```

## Production Environment Configuration

Configure the following variables in the Render service's Environment settings:

| Variable | Purpose |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Set to `render` |
| `SPRING_DATASOURCE_URL` | Neon PostgreSQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | PostgreSQL username |
| `SPRING_DATASOURCE_PASSWORD` | PostgreSQL password |
| `ITDESK_ADMIN_PASSWORD` | Initial administrator password |
| `ITDESK_TECHNICIAN_PASSWORD` | Initial technician password |
| `ITDESK_TECHNICIAN_EMAIL` | Initial technician email address |
| `RESEND_API_KEY` | Resend sending API key |
| `RESEND_FROM_EMAIL` | Sender name and address on the verified domain |

Keep all credentials in Render environment variables, not in source files.

## Database

Local development uses a persistent H2 database at:

```text
data/itdesk
```

The `data/` directory is excluded from Git. Production uses PostgreSQL hosted by Neon. Hibernate runs in schema update mode to apply compatible schema changes without recreating the database.

The local H2 database and production PostgreSQL database are independent. Do not copy database files into the repository.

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
│   │       ├── templates/
│   │       ├── application.properties
│   │       └── application-render.properties
│   └── test/
├── Dockerfile
├── pom.xml
└── README.md
```

## Security Notes

- Use environment variables for credentials and API keys.
- Never commit `.env` files, database files, passwords, or API keys.
- Use a Resend sending-only API key for the application.
- Use HTTPS for production access.
- The included H2 database is intended for local development; production uses PostgreSQL.

## Author

**Jay Rams**  
Computer Science | Java | Spring Boot | Software Development

GitHub: https://github.com/JayRams32

## Application Screenshots

The following screenshots demonstrate the IT_Desk interface and its core workflows.

### Dashboard
![IT Desk Screenshot 1](screenshots/screenshot-1.png)

### Ticket Management
![IT Desk Screenshot 2](screenshots/screenshot-2.png)

### Workspace
![IT Desk Screenshot 3](screenshots/screenshot-3.png)

### Management
![IT Desk Screenshot 4](screenshots/screenshot-4.png)
