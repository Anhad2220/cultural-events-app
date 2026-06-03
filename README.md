# Cultural Events Management App

A full-stack MVC web application designed to simplify event planning, management, and participation. The platform provides dedicated dashboards for organizers and attendees, enabling seamless event creation, registration, ticket management, and analytics.

## Features

### Organizer Features
- Create, publish, edit, and manage events
- Monitor attendee registrations
- Manage event capacity and schedules
- View event analytics and reports
- Export attendee data
- Upload event posters

### Attendee Features
- Browse upcoming events
- Search events by category or location
- Register for events
- View and manage registrations
- Access event tickets

### Admin Features
- User management
- Activity monitoring
- Audit logging
- System administration

## Tech Stack

### Frontend
- HTML
- CSS
- JavaScript
- Thymeleaf

### Backend
- Java
- JDBC

### Database
- PostgreSQL

### Architecture
- MVC (Model-View-Controller)

## System Modules

### Authentication Module
- User registration
- Secure login/logout
- Password protection

### Event Management Module
- Event creation and publishing
- Event updates and deletion
- Capacity management

### Registration Module
- Event registration
- Ticket generation
- Registration tracking

### Admin Module
- User administration
- Audit logs
- Activity monitoring

## Project Structure

```
src/
├── controller/
├── model/
├── repository/
├── service/
├── config/
└── resources/
    ├── templates/
    ├── static/
    └── application.properties
```

## Installation

### Prerequisites

- Java 17+
- PostgreSQL
- Maven
- Git

### Clone Repository

```bash
git clone https://github.com/Anhad2220/cultural-events-app.git
cd cultural-events-app
```

### Configure Database

Create a PostgreSQL database:

```sql
CREATE DATABASE event_management;
```

Update database credentials in:

```properties
application.properties
```

Example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/event_management
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### Run Application

```bash
mvn clean install
mvn spring-boot:run
```

Application will be available at:

```
http://localhost:8080
```

## Future Enhancements

- Email notification system
- Payment gateway integration
- QR-code ticket verification
- Mobile application
- AI-powered event recommendations
- Real-time chat
- Multi-language support


## License

This project was developed as part of the MCA Java Hackathon at VIT.

---
Developed using Java, PostgreSQL, JDBC, Thymeleaf, HTML, CSS, and JavaScript.
