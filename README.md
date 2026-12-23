# Learning Management System (LMS) - MVP

A full-stack **Learning Management System (LMS)** built with **React.js**, **Java 21 + Spring Boot**, and **MySQL**.

## Tech Stack

- **Frontend:** React.js (Vite), HTML5, CSS3, JavaScript, Bootstrap 5, Axios, React Router
- **Backend:** Java 21, Spring Boot 3.3.5, Spring Web, Spring Data MongoDB, Spring Security, JWT (`jjwt`), Maven
- **Database:** MongoDB (Local or MongoDB Atlas)
- **API Testing:** Postman

## User Roles & Default Demo Accounts

1. **Platform Admin** (`admin@lms.com` / `admin123`)
   - Manage users (activate/deactivate), manage courses, and view platform statistics.
2. **Instructor** (register via `/register` as `Instructor`)
   - Create/edit/publish/archive/delete courses, manage modules & lessons, build MCQ quizzes, and monitor learner progress & quiz scores.
3. **Learner** (register via `/register` as `Learner`)
   - Browse & search published courses, enroll, study lessons, mark lessons complete, take MCQ quizzes, and track completion % and quiz history.
4. **Evaluator** (`evaluator@lms.com` / `eval123`)
   - Review learner assessment results, pass rates, average scores, and course assessment summaries.

## Project Structure

```text
LMS-Project/
├── database/
│   ├── schema.sql
│   └── seed.sql
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/lms/
│       │   │   ├── config/
│       │   │   ├── controller/
│       │   │   ├── dto/
│       │   │   ├── entity/
│       │   │   ├── exception/
│       │   │   ├── repository/
│       │   │   ├── security/
│       │   │   ├── service/
│       │   │   └── LmsApplication.java
│       │   └── resources/application.properties
│       └── test/java/com/lms/service/QuizServiceTest.java
├── frontend/
│   ├── index.html
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── components/
│       ├── dashboards/
│       ├── pages/
│       ├── services/
│       ├── App.jsx
│       └── main.jsx
└── README.md
```

## Setup & Execution Guide

### 1. Database (MySQL)
1. Start MySQL Server.
2. Run `database/schema.sql` and `database/seed.sql` in MySQL Workbench or MySQL CLI.
3. Update your MySQL password in `backend/src/main/resources/application.properties`.

### 2. Backend (Spring Boot)
Run `LmsApplication.java` from your IDE (IntelliJ IDEA / VS Code / Eclipse), or using Maven:
```powershell
cd backend
mvn spring-boot:run
```
Backend runs at: `http://localhost:8080`

### 3. Frontend (React + Vite)
```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```
Frontend runs at: `http://localhost:5173`

## REST API Endpoints Summary

- **Auth:** `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me`
- **Admin:** `GET /api/admin/stats`, `GET /api/admin/users`, `PATCH /api/admin/users/{id}/toggle-active`, `GET /api/admin/courses`
- **Instructor:** `GET /api/instructor/dashboard`, `POST/GET/PUT/DELETE /api/instructor/courses`, `PATCH /api/instructor/courses/{id}/status`, `POST /api/instructor/courses/{id}/modules`, `POST /api/instructor/modules/{id}/lessons`, `POST/GET /api/instructor/courses/{id}/questions`, `GET /api/instructor/courses/{id}/enrollments`, `GET /api/instructor/courses/{id}/progress`, `GET /api/instructor/courses/{id}/quiz-attempts`
- **Learner:** `GET /api/courses/published`, `POST /api/learner/courses/{id}/enroll`, `GET /api/learner/enrollments`, `GET /api/courses/{id}/modules`, `POST /api/learner/lessons/{id}/complete`, `GET /api/learner/courses/{id}/progress`, `GET /api/learner/progress`, `GET /api/learner/courses/{id}/quiz`, `POST /api/learner/courses/{id}/quiz/submit`, `GET /api/learner/quiz-attempts`
- **Evaluator:** `GET /api/evaluator/results`, `GET /api/evaluator/courses`
