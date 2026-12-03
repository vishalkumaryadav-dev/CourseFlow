# Key Engineering Decisions

These are the major technical decisions that shaped CourseFlow. Each decision involved choosing one approach over another based on security, maintainability, application requirements, or development constraints.

## Decision 1: Stateless JWT Authentication

- **Chose:** Stateless JWT authentication using `JwtTokenProvider`, JJWT 0.12.6, and SHA-256 key derivation from `JWT_SECRET`.
- **Rejected:** Database-backed sessions and a separate `refresh_tokens` table.
- **Why:** CourseFlow is a single-tenant application with a straightforward authentication requirement. Stateless JWT authentication keeps the backend simple and avoids maintaining session or refresh-token records in the database. The frontend sends the token with each protected API request.

## Decision 2: Public Registration Restricted to LEARNER

- **Chose:** Public registration always creates accounts with the `LEARNER` role. `RegisterRequest` does not accept a role field, and `AuthService.register` assigns `Role.LEARNER` directly.
- **Rejected:** Allowing users to select their role during registration.
- **Why:** Allowing public role selection could let someone register as an instructor or administrator without authorization. Instructor accounts are provisioned only by `ADMIN` users (`/admin/users`) or controlled seeders (`DemoInstructorSeeder` / `DemoDataSeeder`).

## Decision 3: Append-Only Course Activity Logs

- **Chose:** A restricted `CourseActivityLogRepository` extending Spring Data `Repository<CourseActivityLog, Long>` instead of `JpaRepository`. Entity columns are also marked `updatable = false`.
- **Rejected:** Using a normal CRUD repository that exposes update and delete operations for activity records.
- **Why:** Course activity history should remain reliable and traceable. Restricting repository operations reduces the possibility of accidentally modifying or deleting historical records through normal application code.

## Decision 4: Inactivity Dismissals Based on Activity Timestamp

- **Chose:** Store inactivity dismissals using the combination of `(enrollment_id, last_activity_at)`.
- **Rejected:** Storing only a dismissal flag against an enrollment.
- **Why:** A simple dismissal flag could hide future inactivity alerts permanently. By storing the exact activity timestamp, the dismissal applies only to that inactivity period. When the learner resumes activity and `last_activity_at` changes, the previous dismissal no longer matches. A new alert can appear after another period of more than 14 days without activity.

## Decision 5: Global Total Learners Metric

- **Chose:** Calculate `totalLearners` globally using `userRepository.countByRole(Role.LEARNER)`, while keeping course, enrollment, and completion metrics scoped to the authenticated instructor's courses.
- **Rejected:** Counting only learners enrolled in the current instructor's courses for the total learner metric.
- **Why:** CourseFlow is designed as a single-company training platform. The total learner count represents the overall learner population, while the remaining dashboard metrics show the individual instructor's course performance. This keeps the meaning of each metric clear.

