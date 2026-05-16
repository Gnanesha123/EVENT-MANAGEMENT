# Smart Campus Event Management System

## Overview
The Smart Campus Event Management System is a robust Spring Boot web application designed to provide a comprehensive platform for managing, exploring, and participating in campus events. It features a modern, premium glassmorphism UI design, strong security with OTP-based registration, and automated email notifications.

## Key Features
*   **Secure Authentication:** Robust user registration and login system with OTP-based verification powered by Spring Security.
*   **Event Management:** Capabilities to create, browse, and manage campus events efficiently.
*   **Event Registration:** Seamless registration process for users to sign up for upcoming events.
*   **Automated Email Notifications:** Integration with Gmail SMTP for real-time transactional emails, including registration confirmations and OTP delivery.
*   **Premium UI/UX:** A stunning, responsive interface built with Thymeleaf, HTML, and Vanilla CSS, utilizing a modern glassmorphism design system, smooth gradients, and interactive micro-animations.
*   **Role-Based Access Control:** Secure access levels separating standard users and administrators.

## Tech Stack
*   **Backend:** Java 17, Spring Boot 3.2.3, Spring Data JPA, Spring Security, Spring Mail
*   **Frontend:** Thymeleaf, HTML5, Vanilla CSS
*   **Database:** H2 Database (In-memory, for straightforward development and testing)
*   **Tooling:** Maven, Lombok

## Prerequisites
*   Java Development Kit (JDK) 17 or higher
*   Maven (optional, as the Maven wrapper is included)

## Getting Started

### 1. Clone the Repository
```bash
git clone <repository-url>
cd CAMPUSEVENT
```

### 2. Configure Email Settings (Required for OTP & Notifications)
To enable the email functionality, open `src/main/resources/application.properties` and update the Spring Mail configuration with your Gmail credentials. 

*Note: If you are using Gmail with 2-Step Verification enabled, you must generate and use an App Password instead of your standard account password.*

```properties
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

### 3. Build and Run the Application
You can use the included Maven wrapper to build and launch the application seamlessly.

**On Windows:**
```cmd
mvnw.cmd spring-boot:run
```

**On macOS/Linux:**
```bash
./mvnw spring-boot:run
```

### 4. Access the Application
Once the application has started successfully, open your web browser and navigate to:
[http://localhost:8080](http://localhost:8080)

## Design Aesthetics
This project emphasizes visual excellence to provide a state-of-the-art user experience:
*   Curated, harmonious color palettes with sleek dark mode elements.
*   Modern typography utilizing Google Fonts.
*   Smooth gradients and subtle micro-animations for enhanced interactivity.
*   A fully responsive layout that looks great on both desktop and mobile devices.
