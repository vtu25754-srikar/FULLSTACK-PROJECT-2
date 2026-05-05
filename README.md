# Job Portal Management System

Production-ready full-stack project with authentication-first access, JWT security, role-based dashboards, advanced job search, saved jobs, analytics, and simple keyword-based recommendations.

## Folder Structure

```text
JobPortal/
├── frontend/
└── backend/
```

## Backend

Spring Boot Maven project for Eclipse.

Key packages:

```text
backend/src/main/java/com/jobportal/
├── controller/
├── dto/
├── exception/
├── model/
├── repository/
├── security/
└── service/
```

Important files:

```text
backend/pom.xml
backend/src/main/resources/application.properties
backend/src/main/resources/schema.sql
```

### Run Backend

1. Create MySQL database and tables:

```sql
SOURCE backend/src/main/resources/schema.sql;
```

2. Update `backend/src/main/resources/application.properties`:

```properties
spring.datasource.username=root
spring.datasource.password=your_mysql_password
app.jwt.secret=replace-with-a-long-secret-key-at-least-32-characters
```

3. From `JobPortal/backend`, run:

```bash
mvn spring-boot:run
```

Or import `backend` into Eclipse as an existing Maven project and run `JobPortalApplication`.

## Frontend

React + Vite application using hooks, React Router, Axios, and responsive neuromorphic CSS.

### Run Frontend

From `JobPortal/frontend`:

```bash
npm install
npm run dev
```

Open:

```text
http://localhost:5173
```

The login/register page is the default entry. Protected routes redirect unauthorized users to `/login`.

## Default API Base URL

The frontend calls:

```text
http://localhost:8080/api
```

Override with:

```bash
VITE_API_URL=http://localhost:8080/api
```

## Core API

Public:

```text
POST /api/auth/register
POST /api/auth/login
```

Authenticated:

```text
GET /api/auth/me
GET /api/jobs
```

Student:

```text
GET /api/student/dashboard
GET /api/student/profile
PUT /api/student/profile
POST /api/student/profile/resume
POST /api/student/jobs/{jobId}/apply
GET /api/student/applications
GET /api/student/recommendations
GET /api/student/bookmarks
POST /api/student/bookmarks/{jobId}
DELETE /api/student/bookmarks/{jobId}
```

Employer:

```text
GET /api/employer/dashboard
GET /api/employer/jobs
POST /api/employer/jobs
PUT /api/employer/jobs/{id}
DELETE /api/employer/jobs/{id}
GET /api/employer/jobs/{jobId}/applicants
PATCH /api/employer/applications/{applicationId}/status?status=SHORTLISTED
```

Admin:

```text
GET /api/admin/dashboard
GET /api/admin/users
GET /api/admin/jobs
```
