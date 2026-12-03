# Architecture

CourseFlow is built as a **modular monolith**. The frontend and backend are separate applications, but the backend is maintained as one Spring Boot application with clearly separated layers. This keeps the system easier to develop, test, and maintain without the complexity of microservices.

## 1. What are the moving pieces, and how do they communicate?

### Backend (`backend/src/main/java/com/courseflow/`)

The backend follows a layered architecture:

- **Controllers (`controller/`):** Handle HTTP requests, validate incoming DTOs using Jakarta Bean Validation, and identify the authenticated user through `@AuthenticationPrincipal CustomUserDetails`.
- **Services (`service/`):** Contain the main business logic, transaction management, ownership verification, course lifecycle transitions, enrollment and lesson progress tracking, dashboard calculations, CSV generation, and inactivity alert computation.
- **Repositories (`repository/`):** Communicate with MySQL using Spring Data JPA. They handle database operations, dynamic course search through `JpaSpecificationExecutor`, pagination, and optimized aggregation queries.
- **Security (`security/`, `config/`):** Handle JWT authentication, BCrypt password hashing, role-based authorization using `@PreAuthorize`, and CORS configuration.

The activity log repository exposes only the required save and read operations, helping maintain append-only activity history.

### Frontend (`frontend/src/`)

- **Routing (`App.jsx`, `ProtectedRoute.jsx`):** Provides separate navigation and protected route trees for ADMIN, INSTRUCTOR, and LEARNER roles.
- **API Client (`api/client.js`):** Uses Axios to communicate with backend REST APIs, attaches the JWT bearer token from `localStorage`, and handles unauthorized responses.
- **Pages and Components (`pages/`, `components/`):** Provide the user interface for authentication, course management, learning, enrollment, dashboards, and analytics.

The frontend is built using React 19, Tailwind CSS 3, Lucide icons, and Recharts, following the project's design system.

### Database and External Services

- **MySQL 8:** Stores users, courses, lessons, enrollments, progress, and activity history.
- **Flyway:** Manages database schema changes through versioned SQL migrations.
- **Cloudinary:** Stores course cover images and lesson attachments such as videos and PDFs.
- **Email OTP service:** Supports email verification during learner registration and account notifications via Brevo HTTPS API (or SMTP).

The frontend communicates with the backend through REST APIs over HTTP/HTTPS. The backend communicates with MySQL through Spring Data JPA and uses external services when required.

## 2. Where does each piece run?

CourseFlow is deployed using separate frontend and backend hosting platforms.

| Component | Where it runs | Responsibility |
|---|---|---|
| Frontend | Vercel | Hosts the React application |
| Backend | Railway | Runs the Java 21 Spring Boot application |
| Database | Railway MySQL 8 | Stores application data |
| Media storage | Cloudinary | Stores uploaded images, videos, PDFs, and assignments |
| Email delivery | Brevo HTTPS API | Sends registration OTPs and account notifications |
| Database migrations | Flyway in backend | Applies versioned database schema changes (`V1`–`V6`) |

The browser loads the frontend from Vercel. When a user performs an action, the frontend sends an API request to the backend hosted on Railway. The backend validates the request, checks authorization, executes the business logic, and communicates with MySQL or external services.

## 3. What is the request path for one representative user action?

**Example: A learner enrolls in a published course.**

1. The learner logs in and receives a JWT access token from the backend.
2. The learner opens the course catalogue and selects a published course.
3. The frontend sends an enrollment request through Axios, attaching the JWT in the `Authorization: Bearer` header.
4. The Spring Security JWT filter validates the token and identifies the authenticated learner.
5. The enrollment controller receives the request and passes it to the enrollment service.
6. The enrollment service checks that the course exists, is published, and that the learner is not already enrolled.
7. The service creates an enrollment with the initial progress status `NOT_STARTED`.
8. Spring Data JPA saves the enrollment in MySQL. The database's unique `(learner_id, course_id)` constraint also prevents duplicate enrollments.
9. The backend returns the enrollment response to the frontend.
10. The frontend updates the interface to show that the learner is enrolled and can access the course.

This flow keeps authorization and business rules on the backend rather than relying only on frontend restrictions.

## 4. What did you decide not to build, and why?

I deliberately kept the first version focused on the core course delivery and enrollment requirements.

- **Microservices:** I did not split the application into multiple services because the project did not require independent scaling or separate service deployments. A modular monolith was simpler to develop, test, and deploy.
- **Real-time video conferencing:** I did not build an integrated live classroom because it would require additional infrastructure for live streaming, communication, and session management. The current version focuses on course content, lessons, and progress tracking.
- **Google OAuth and social login:** I kept authentication based on email, password, and OTP verification to complete the required authentication flow without adding another identity provider.
- **Separate analytics infrastructure:** I used MySQL aggregation queries for dashboards instead of introducing a separate data warehouse or analytics platform because the application's data volume did not justify the additional complexity.
- **Dedicated message queue:** I did not introduce Kafka or RabbitMQ because the current workflows can be handled through Spring Boot services and database transactions.

These decisions helped keep the application focused, manageable, and aligned with the assignment requirements. They can be reconsidered as the number of users and system requirements grow.