# Database Schema

Schema is managed by Flyway (`backend/src/main/resources/db/migration/V1__init.sql` through `V6__email_verification.sql`) using MySQL 8 types, `BIGINT` primary keys, UTC `TIMESTAMP` / `TIMESTAMP(6)` columns, and explicit foreign keys/indexes.

## Tables

1. **`users`**: `id`, `name`, `email` (unique), `password_hash`, `role` (`ADMIN` | `INSTRUCTOR` | `LEARNER`), `active` (`BOOLEAN NOT NULL DEFAULT TRUE`, added in `V4`), `created_at`, `updated_at`.
2. **`courses`**: `id`, `instructor_id` (FK `users`), `title`, `description`, `category`, `cover_image_url` (`VARCHAR(500)`, added in `V2`), `status` (`DRAFT` | `PUBLISHED` | `ARCHIVED`), `created_at`, `updated_at`. Indexed on `(instructor_id, status)`, `category`, `created_at`, `title`.
3. **`lessons`**: `id`, `course_id` (FK `courses`), `title`, `content`, `video_url` (`VARCHAR(500)`, `V2`), `pdf_url` (`VARCHAR(500)`, `V2`), `assignment_title` (`VARCHAR(200)`, `V2`), `assignment_description` (`TEXT`, `V2`), `position`, `deleted_at` (soft-delete timestamp), `created_at`, `updated_at`. Indexed on `(course_id, position)`.
4. **`enrollments`**: `id`, `learner_id` (FK `users`), `course_id` (FK `courses`), `progress_status` (`NOT_STARTED` | `IN_PROGRESS` | `COMPLETED`), `enrolled_at`, `started_at`, `last_activity_at`, `completed_at`. Unique constraint on `(learner_id, course_id)`.
5. **`lesson_progress`**: `id`, `enrollment_id` (FK `enrollments`), `lesson_id` (FK `lessons`), `completed_at` (nullable when video is partially watched), `watched_percent` (`INT NOT NULL DEFAULT 0`, added in `V3`). Unique constraint on `(enrollment_id, lesson_id)`.
6. **`course_activity_logs`**: `id`, `course_id` (FK `courses`), `actor_user_id` (FK `users`), `action`, `details`, `created_at`. Append-only (`updatable = false` on all columns); indexed on `(course_id, created_at)`.
7. **`alert_dismissals`**: `id`, `enrollment_id` (FK `enrollments`), `inactivity_period_last_activity_at`, `dismissed_by` (FK `users`), `dismissed_at`. Unique constraint on `(enrollment_id, inactivity_period_last_activity_at)` so dismissing one inactivity period never suppresses a future inactivity period after new learner activity.
8. **`assignment_submissions`** (`V2`): `id`, `lesson_id` (FK `lessons`), `enrollment_id` (FK `enrollments`), `learner_id` (FK `users`), `submission_text`, `file_path` (Cloudinary URL or local filename), `file_name`, `submitted_at`, `updated_at`. Unique constraint on `(enrollment_id, lesson_id)`; indexed on `lesson_id` and `learner_id`.
9. **`platform_audit_logs`** (`V4`): `id`, `actor_user_id` (FK `users`, nullable), `action`, `target_type`, `target_id`, `details`, `created_at`. Append-only immutable platform audit trail; indexed on `created_at`.
10. **`profile_change_requests`** (`V5`): `id`, `user_id` (FK `users`, cascade delete), `current_name`, `current_email`, `requested_name`, `requested_email`, `reason`, `status` (`PENDING` | `APPROVED` | `REJECTED`), `reviewed_by_id` (FK `users`, set null), `review_note`, `created_at`, `reviewed_at`. Indexed on `(user_id, status)` and `(status, created_at)`.
11. **`email_verification_tokens`** (`V6`): `id`, `email` (unique), `name`, `password_hash`, `otp_hash`, `expires_at`, `created_at`. Stores short-lived hashed 6-digit registration OTPs until verified.
