# AI Prompts & Corrections Log

## AI Prompts

I used AI throughout the development of CourseFlow to plan the architecture, generate initial code, implement features, debug errors, and review the application.

## 1. Project Planning and Architecture

### Prompt

"Analyze the CourseFlow requirements and create a complete implementation plan covering the backend architecture, frontend structure, database schema, API design, authentication, and development milestones."

### What you got

An architecture and implementation plan (`implementation-plan.md`) describing the technology stack, application modules, database structure, API responsibilities, and development sequence.

### What you corrected

Reviewed the plan against the assignment requirements and adjusted the implementation priorities to ensure that all required features were covered.

## 2. Backend and Database Development

### Prompt

"Create a Spring Boot 3.4.1 backend with Java 21, MySQL, Spring Data JPA, and Flyway. Generate the initial database migration, JPA entities, enums, and repositories based on the CourseFlow requirements."

### What you got

A backend project structure, Flyway `V1__init.sql` migration, seven JPA entities, four enums, and repository interfaces.

### What you corrected

Reviewed entity relationships, field constraints, and database constraints. Updated the implementation where needed to maintain consistency with the application requirements.

## 3. Authentication and Authorization

### Prompt

"Implement secure authentication using Spring Security, BCrypt password hashing, and stateless JWT authentication. Add role-based access control for ADMIN, INSTRUCTOR, and LEARNER."

### What you got

JWT authentication, BCrypt password hashing, `SecurityConfig`, protected endpoints, and authentication integration tests.

### What you corrected

Reviewed role-based access restrictions and tested protected endpoints to ensure that users could access only the resources permitted by their roles.

## 4. Course, Lesson, and Enrollment Management

### Prompt

"Implement course lifecycle management, lesson ordering and soft deletion, learner enrollment, and course progress tracking using the required state transitions."

### What you got

Course creation, editing, publishing, archiving and restoring; lesson management; enrollment workflows; and progress tracking.

### What you corrected

Checked the allowed state transitions and added validation for cases such as publishing an empty course, enrolling in an unpublished course, and duplicate enrollment.

## 5. Search, Analytics, and Reporting

### Prompt

"Implement server-side course search, filtering, sorting, and pagination. Also add bulk enrollment, CSV progress export, and instructor dashboard analytics."

### What you got

`CourseSpecification`, batch count queries, bulk enrollment outcomes, CSV export, and dashboard analytics using database aggregations.

### What you corrected

Reviewed sorting allowlists, pagination responses, CSV escaping, ownership checks, and UTC date boundaries used in analytics.

## 6. Frontend Development

### Prompt

"Build the CourseFlow frontend using React 19, Vite, and Tailwind CSS. Follow the provided design interface and integrate the frontend with the Spring Boot REST APIs."

### What you got

Twelve React pages, reusable UI elements, API integration using Axios, navigation, dashboards, and course management interfaces.

### What you corrected

Reviewed the generated UI against the design requirements, fixed API integration issues, and adjusted layouts and interactions where the initial output did not match the expected behavior.

## 7. Testing, Demo Data, and Deployment

### Prompt

"Review the complete application, identify missing requirements, add demo data, configure deployment for Vercel, Railway, Cloudinary, and Brevo, and perform a final implementation audit."

### What you got

An idempotent demo data seeder, deployment configurations (`frontend/vercel.json` and `backend/railway.json`), cloud media/email integrations, and a final review of the application.

### What you corrected

Fixed issues found during testing and verified the frontend production build. The backend test suite completed with **87 tests, 0 failures, and 0 errors**. Live Flyway migration execution against MySQL could not be verified because a local MySQL instance was unavailable.

## Milestone Prompts Used

- **Prompt 0:** Architecture and implementation plan (`implementation-plan.md`).
- **Prompt 1:** Monorepo scaffold (Spring Boot 3.4.1 backend + Vite/React 19/Tailwind v3 frontend).
- **Prompt 2:** Flyway `V1__init.sql` schema, seven JPA entities, four enums, and repositories.
- **Prompt 3:** JWT authentication, BCrypt, `SecurityConfig`, and `AuthSecurityIntegrationTest`.
- **Prompts 4–6:** Course lifecycle, lesson ordering and soft deletion, and enrollment/progress state machines.
- **Prompt 7:** Server-side search, filtering, sorting, and pagination (`CourseSpecification` + batch count queries).
- **Prompt 8:** Bulk email enrollment outcomes and RFC-4180 CSV progress export.
- **Prompt 9:** Instructor dashboard analytics with UTC date boundaries and SQL aggregations.
- **Prompt 10:** Immutable course activity logs, comments, and inactivity alerts for enrollments inactive for more than 14 days.
- **Prompt 11:** Twelve React pages integrated using the Google Stitch design system (`DESIGN.md`).
- **Prompts 12–15:** Integration review, demo seeder, deployment configurations (`vercel.json`, `render.yaml`), and final audit.

## Real AI Output Issues & Fixes

The AI-generated code was not always correct. I reviewed the output, reproduced the errors, and corrected them during development.

### 1. Duplicate Controller Method from `edit_file`

**What went wrong:** Adding an `@GetMapping` endpoint in `CourseController.java` matched `@PostMapping` four times, resulting in duplicate `list(...)` methods.

**What I corrected:** Replaced the affected controller implementation with a single, correctly defined `@GetMapping` endpoint and verified the controller structure.

### 2. Effectively-Final Lambda Compilation Error

**What went wrong:** In `EnrollmentService.java`, reassigning `enrollment = enrollmentRepository.save(enrollment)` after using `enrollment` inside `orElseGet(() -> ...)` caused a Java 21 effectively-final compilation error.

**What I corrected:** Kept the original variable effectively final and stored the saved entity in a separate local variable named `saved`.

### 3. Mockito Strict Stubbing Mismatch

**What went wrong:** In `CourseSearchTest`, `when(cb.equal(any(), any()))` caused a `PotentialStubbingProblem` because of the overloaded `CriteriaBuilder.equal(Expression, Object)` method and the varargs `cb.and(...)` call.

**What I corrected:** Adjusted the Mockito matchers using `lenient()`, `any(Object.class)`, and explicit `Predicate.class` vararg matchers. Then reran the backend test suite to verify the fix.

## Summary

AI helped accelerate planning, implementation, debugging, and code review. However, generated code was treated as a starting point rather than automatically accepted. I reviewed the implementation, tested features, corrected compilation and testing issues, and verified the final application against the assignment requirements.
