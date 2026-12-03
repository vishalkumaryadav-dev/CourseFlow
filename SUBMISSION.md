# Assignment 05 Submission Summary

## Links

- **GitHub repository:** https://github.com/vishalkumaryadav-dev/CourseFlow
- **Live application:** https://course-flow-wine.vercel.app/

- **Project:** CourseFlow — Enterprise Course Delivery & Enrollment Platform

## Notes for the reviewer

- The frontend is deployed on Vercel (`https://course-flow-wine.vercel.app/`), and the Spring Boot backend + MySQL database are deployed on Railway (`https://courseflow-production-2eb6e966.up.railway.app`).
- Media uploads (course covers, videos, PDFs, assignment files) are stored in Cloudinary, and transactional/OTP emails are sent via Brevo HTTPS API.
- The project includes separate dashboards and features for Admins, Instructors, and Learners.
- Backend tests: **87 tests run, 0 failures, and 0 errors.**
- Frontend production build completed successfully using `npm run build`.
- Flyway migrations (`V1`–`V6`) have been applied and verified live against Railway MySQL 8.4.
- Demo data is available through `APP_SEED_DEMO_DATA=true`, with one-click demo login buttons on the sign-in page.

## Demo credentials

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@courseflow.demo | DemoAdmin123! |
| Instructor | instructor@courseflow.demo | DemoInstructor123! |
| Learner | alice@courseflow.demo | DemoLearner123! |
| Learner | bob@courseflow.demo | DemoLearner123! |
| Learner | charlie@courseflow.demo | DemoLearner123! |

## Stack

| Layer | What you used | Why |
|-------|---------------|-----|
| Frontend | React 19, Vite 6, Tailwind CSS 3, Axios, Lucide React, Recharts | To create a responsive and user-friendly interface with API integration and interactive charts. |
| Backend | Java 21, Spring Boot 3.4.1, Spring Security, JWT, Spring Data JPA | To build REST APIs, manage user authentication, control access, and handle application logic. |
| Database | MySQL 8, Flyway | To store users, courses, lessons, enrollments, and activity records while managing database changes. |
| Storage & Email | Cloudinary, Brevo HTTPS API | To persist uploaded videos, PDFs, cover images, and assignments in the cloud and deliver OTP/notification emails. |
| Hosting | Vercel (Frontend), Railway (Backend & MySQL) | To deploy the application and make it accessible online. |

## Goal Checklist

| # | Goal | Status | Notes |
|---|------|--------|-------|
| 1 | **Accounts and roles (FR-01)** | Done | Implemented email/password login using BCrypt and JWT. Added Admin, Instructor, and Learner roles with role-based access. Learners can register using email validation and OTP verification. |
| 2 | **Course management (FR-02)** | Done | Instructors can create, edit, publish, archive, and restore courses. Draft and archived courses are hidden from learners while their existing data is preserved. |
| 3 | **Lessons (FR-03)** | Done | Added lesson creation, editing, reordering, and soft deletion. Lessons support videos, PDFs, and assignment attachments stored using Cloudinary. |
| 4 | **Course and progress management (FR-04)** | Done | Added course status management from Draft to Published to Archived. Learner progress moves from Not Started to In Progress to Completed based on lesson activity and video progress. |
| 5 | **Enrollment (FR-05)** | Done | Learners can enroll themselves, and instructors can enroll learners in published courses. Duplicate enrollments and invalid course enrollments are prevented. |
| 6 | **Course search and filters (FR-06)** | Done | Added search by course title and description, along with category, status, and instructor filters. Also implemented sorting and server-side pagination. |
| 7 | **Bulk enrollment and CSV export (FR-07)** | Done | Instructors can enroll multiple learners using their email addresses. The system identifies new, existing, and unknown learners. Course progress can also be exported as a CSV file. |
| 8 | **Instructor dashboard and analytics (FR-08)** | Done | Added dashboard statistics, course-wise enrollments, learner progress charts, monthly completions, an 8-week activity chart, and Learner Pulse. |
| 9 | **Course activity history (FR-09)** | Done | Added an activity log to record course creation, updates, status changes, lesson changes, and comments. Previous activity records cannot be edited or deleted through the application. |
| 10 | **Inactivity alerts (FR-10)** | Done | The system identifies learners who have not been active for more than 14 days. Instructors can see inactivity alerts and dismiss them. New learner activity resets the alert. |

## How much time did you actually spend?

Roughly 18–22 hours across backend development, database design, frontend implementation, testing, and deployment. Additional time was spent implementing features like the Admin portal, OTP verification, and Cloudinary file uploads.

## What would you do next, with another 12 hours?

1. **Implement a Live Study System:** Add a feature where instructors and learners can join live study sessions. Include session scheduling, joining links, participant management, and live interaction to make the platform more engaging.

2. **Add OAuth Authentication:** Implement Google OAuth so students can register and log in directly using their Google accounts. Automatically use the name available in their Google account as their profile name, along with their verified email address.

3. **Improve Admin and Instructor Tables:** Add pagination and better filtering to Admin activity logs and the Instructor Learner Pulse table to handle larger amounts of data.

4. **Improve Video Uploads:** Allow videos to upload directly to Cloudinary instead of passing every file through the backend. This will make uploading large videos faster and improve scalability.

## What are you least happy with in this codebase, and why?

1. **Large frontend components:** Some pages, such as `InstructorCourseDetailPage.jsx` and `CourseLearningPlayerPage.jsx`, contain too much code in a single file. I would split them into smaller components and add lazy loading to improve maintainability and reduce the initial bundle size.

2. **File upload process:** Currently, video files pass through the Spring Boot backend before reaching Cloudinary. This works for normal uploads, but direct and secure uploads to Cloudinary would be better for handling larger videos.

3. **Database testing:** The automated tests cover service logic and Spring Security using MockMvc and Mockito. However, database migrations and queries have not been fully tested against a real MySQL instance through automated integration tests.