# Project Plan & Scope Notes

## 1. Completed Scope

All 10 mandatory functional requirements (FR-01 through FR-10) were implemented.

1. **Authentication and role-based security (FR-01):** Email/password authentication, OTP verification, JWT, and role-based access for ADMIN, INSTRUCTOR, and LEARNER.
2. **Course authoring and lifecycle (FR-02):** Course creation, editing, publishing, archiving, and restoration.
3. **Ordered lessons and soft deletion (FR-03):** Lesson creation, editing, reordering, and soft deletion.
4. **Enrollment and progress tracking (FR-04, FR-05):** Learner self-enrollment, instructor enrollment, duplicate prevention, and automatic lesson progress tracking.
5. **Course discovery (FR-06):** Server-side search, filtering, allowlisted sorting, and pagination.
6. **Bulk enrollment and CSV export (FR-07):** Bulk learner enrollment with individual result statuses and course progress export.
7. **Instructor dashboard (FR-08):** Dashboard metrics, enrollment analytics, progress breakdown, and UTC-based completion statistics.
8. **Activity history and comments (FR-09):** Append-only course activity logs and course-related comments.
9. **Inactivity alerts (FR-10):** Alerts for enrollments inactive for more than 14 days, with period-specific dismissal.

## 2. How I Broke the Work into Sessions

I organized the development into focused work sessions instead of trying to build the entire application at once.

- **Session 1 – Understanding and planning:** Reviewed the requirement, identified functional requirements, selected the technology stack, and prepared the implementation plan.
- **Session 2 – Backend foundation:** Created the Spring Boot project, database schema, Flyway migration, JPA entities, enums, and repositories.
- **Session 3 – Authentication and security:** Implemented registration, login, JWT authentication, password hashing, OTP verification, and role-based access.
- **Session 4 – Core business logic:** Developed course management, lesson ordering, enrollment, and progress state transitions.
- **Session 5 – Advanced backend features:** Added search, filtering, pagination, bulk enrollment, CSV export, dashboard analytics, activity history, and inactivity alerts.
- **Session 6 – Frontend development:** Built the React pages, navigation, dashboards, course interfaces, and API integration.
- **Session 7 – Integration and verification:** Connected the frontend and backend, added demo data, fixed errors, ran tests, and checked the production build.
- **Session 8 – Deployment and documentation:** Prepared Vercel, Railway, Cloudinary, and Brevo configurations, verified live deployment, and documented the implementation and engineering decisions.

These sessions represent the logical development phases. Some activities overlapped during implementation and debugging.

## 3. What Order I Built In, and Why

I followed a dependency-based implementation order.

1. **Database and backend foundation first:** The entities, relationships, and database structure were required before implementing business operations.
2. **Authentication and authorization next:** User identity and roles were important because most application features depend on knowing who is making a request and what they are allowed to do.
3. **Core course and enrollment workflows:** Course management, lessons, enrollment, and progress tracking formed the main functionality of the platform.
4. **Advanced features:** Search, pagination, analytics, CSV export, activity history, and inactivity alerts depended on the core data model and business logic.
5. **Frontend development and API integration:** Once the main backend endpoints were available, I connected them to the React interface.
6. **Testing and deployment:** I used the final stage to identify integration issues, correct errors, add demo data, and prepare deployment configurations.

This order reduced rework because the frontend and advanced features could depend on an established backend structure.

## 4. Estimated Time vs Actual Time

I did not maintain a formal hour-by-hour estimate for every milestone. My actual development time was approximately **18–22 hours**.

The time was spent across:

- Requirement analysis and architecture planning.
- Backend API and database development.
- Authentication and authorization.
- Frontend pages and API integration.
- Advanced features and dashboard analytics.
- Debugging, testing, and deployment preparation.

The work took longer than a basic CRUD application because CourseFlow included additional requirements such as role-based security, state transitions, optimized database queries, immutable activity history, CSV export, and inactivity alerts.

I also spent time correcting AI-generated code issues, resolving Java compilation errors, fixing Mockito test failures, and handling Windows native bundler compatibility problems.

## 5. What I Cut When I Ran Short

I prioritized completing and verifying all mandatory requirements rather than adding optional features.

The following features were intentionally left out because they were outside the required scope or would require additional development and infrastructure:

- **Certificates:** Automated certificate generation after course completion.
- **Quizzes:** Assessments, question management, and automatic grading.
- **WebSockets:** Real-time notifications and live updates.
- **Docker:** Containerized development and deployment.
- **TypeScript:** Kept the frontend in JavaScript to avoid introducing a language migration during the project.
- **Redux:** Used simpler React state management because the current application did not require a separate global state management library.

These were intentional scope decisions, not unfinished mandatory requirements. I focused on completing the required features, enforcing authorization, and maintaining test coverage.

## Final Reflection

The main lesson from this project was that completing features in dependency order is more effective than developing the frontend and backend without a clear plan. I also learned that generating code is only one part of development. Reviewing the implementation, debugging errors, testing business rules, and verifying integration are equally important.
