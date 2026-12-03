# CourseFlow — Enterprise Course Delivery & Enrollment Platform

CourseFlow is a full-stack modular monolith for training delivery, enrollment tracking, and learning operations, built with **React 19 + Vite 6 + Tailwind CSS 3** and **Spring Boot 3.4.1 (Java 21) + MySQL 8 + Flyway + Cloudinary**.

## Live Deployment
- **Frontend (Vercel):** `https://course-flow-wine.vercel.app`
- **Backend API (Railway):** `https://courseflow-production-2eb6e966.up.railway.app`

## Technology Stack
- **Frontend:** React 19, Vite 6, Tailwind CSS 3, React Router 7, Axios, Recharts, Lucide Icons
- **Backend:** Java 21, Spring Boot 3.4.1, Spring Security (stateless JWT), Spring Data JPA, Flyway, Spring Mail
- **Database:** MySQL 8 (Flyway migrations `V1`–`V5`)
- **Media Storage:** Cloudinary (videos, PDFs, course cover images, and assignment submissions)
- **Hosting:** Vercel (frontend), Railway (backend + MySQL)

## Architecture
- **3-Role RBAC:**
  - `ADMIN`: Platform analytics, user & instructor provisioning, profile change request approvals, cross-course moderation, immutable audit logs.
  - `INSTRUCTOR`: Course & lesson authoring, video/PDF/assignment uploads, enrollment provisioning, at-a-glance Learner Pulse, 14-day inactivity alerts, CSV progress exports.
  - `LEARNER`: Course catalogue browsing, self-enrollment, distraction-free video/PDF player with watch-progress tracking, assignment submission, account settings.
- **Media Flow:** All uploads go through Spring Boot (`/api/files/upload` and `/api/enrollments/.../submit`) with backend extension/size validation, then persist to Cloudinary; MySQL stores the resulting `secure_url` and metadata. Assignment downloads remain behind backend authorization (`/api/submissions/{id}/file`).

## Prerequisites (Local)
- **Java 21** (`JAVA_HOME` configured)
- **MySQL 8.x** running locally
- **Node.js 20+** and **npm**

## Environment Variables
Copy `.env.example` to `.env` for local runs, and configure the same keys in Railway / Vercel (never commit `.env` or real secrets).

### Backend Variables
| Variable | Description |
|---|---|
| `DB_URL` | JDBC MySQL URL (or use Railway `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`) |
| `DB_USERNAME` / `DB_PASSWORD` | MySQL credentials (or Railway `MYSQLUSER` / `MYSQLPASSWORD`) |
| `PORT` | Server port (automatically injected by Railway) |
| `JWT_SECRET` | 256-bit+ secret for signing HS256 JWTs |
| `JWT_EXPIRATION` | Token lifetime in ms (default `86400000`) |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed frontend origins (e.g. `https://your-app.vercel.app`) |
| `CLOUDINARY_CLOUD_NAME` | Cloudinary cloud name |
| `CLOUDINARY_API_KEY` | Cloudinary API key |
| `CLOUDINARY_API_SECRET` | Cloudinary API secret |
| `BREVO_API_KEY` | Brevo HTTPS API key for OTP and notification emails |
| `MAIL_FROM` | Verified sender email address |
| `REQUIRE_EMAIL_VERIFICATION` | Enforce 6-digit OTP verification on learner signup (default `true`) |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | Initial Admin bootstrap account (optional) |
| `APP_SEED_DEMO_DATA` | Set `true` only for demo/evaluation environments |

### Frontend Variables
| Variable | Description |
|---|---|
| `VITE_API_BASE_URL` | Production backend base URL (e.g. `https://your-backend.up.railway.app`) |

## Local Setup
1. Create MySQL database `courseflow`:
   ```sql
   CREATE DATABASE courseflow;
   ```
2. Start Backend:
   ```powershell
   .\start-backend.ps1
   ```
   Health check: `GET http://localhost:8080/api/health`
3. Start Frontend:
   ```powershell
   cd frontend
   npm install
   npm run dev
   ```

## Production Deployment (Vercel + Railway + Cloudinary)
1. **GitHub:** Push this repository to GitHub (`main` branch).
2. **Railway (MySQL + Backend):** Create a Railway project, provision a MySQL database, add a service pointing to the `backend` root directory, configure the backend environment variables above (with `SPRING_PROFILES_ACTIVE=prod`), and deploy. Verify `/api/health` returns `{"status":"UP"}`.
3. **Cloudinary:** Create a free Cloudinary account and copy `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, and `CLOUDINARY_API_SECRET` into Railway.
4. **Vercel (Frontend):** Import the GitHub repo in Vercel with Root Directory `frontend`, set `VITE_API_BASE_URL` to your Railway backend URL, and deploy.
5. **CORS:** Update `CORS_ALLOWED_ORIGINS` in Railway to your final `https://<your-app>.vercel.app` URL.

## Demo Accounts (Only when `APP_SEED_DEMO_DATA=true`)
| Role | Email | Password |
|---|---|---|
| Admin | `<configured-admin-email>` | `<configured-admin-password>` |
| Instructor | `instructor@courseflow.demo` | `DemoInstructor123!` |
| Learner | `alice@courseflow.demo` | `DemoLearner123!` |
