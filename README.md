# Candidate Shortlisting Management System (FSD-10)

Recruiters add and review candidates and move them through a fixed flow; HR oversees all candidates and their history.

**Tech stack:** Java 21, Spring Boot 3.5.7, Spring Security, JWT (JJWT, HttpOnly cookie + CSRF), MongoDB, springdoc, HTML/JavaScript.

## Status flow
`APPLIED → SHORTLISTED → REJECTED`. Skipping, going back and changing `REJECTED` return `400`.

## Roles
| Action | RECRUITER | HR |
|---|---|---|
| Register | yes | no (created from `HR_EMAIL`, `HR_PASSWORD`) |
| Log in, view candidates | yes | yes |
| Add candidate, update status | yes | no |
| View status history on dashboard | no | yes |

## API
| Method | Endpoint | Access |
|---|---|---|
| GET | /api/auth/csrf | public |
| POST | /api/auth/register | public |
| POST | /api/auth/login | public |
| POST | /api/auth/logout | logged in |
| GET | /api/users/me | logged in |
| GET | /api/candidates, /api/candidates/{id} | RECRUITER, HR |
| POST | /api/candidates | RECRUITER |
| PATCH | /api/candidates/{id}/status | RECRUITER |

POST and PATCH need the `X-XSRF-TOKEN` header equal to the `XSRF-TOKEN` cookie. Swagger: `/swagger-ui/index.html`.

## Database
- **users:** id, name, email (unique), passwordHash, role, active, createdAt, lastLoginAt
- **candidates:** id, name, email (unique), phone, position, skills, status, history[{status, changedBy, changedAt}], createdAt, updatedAt, version

## Run locally
Needs JDK 21 and MongoDB (or Docker).
```bash
cp .env.example .env      # set JWT_SECRET: openssl rand -base64 48
docker compose up -d
./mvnw spring-boot:run    # Windows: mvnw.cmd spring-boot:run
```
Open http://localhost:8080. Optional sample data:
```bash
mongoimport --uri="mongodb://localhost:27017/shortlisting_db" --collection=candidates --jsonArray --file=sample-data/candidates.json
```

## Deploy
1. Database: MongoDB Atlas.
2. Backend: Render web service (Docker). Set `MONGODB_URI`, `JWT_SECRET`, `HR_EMAIL`, `HR_PASSWORD`, `COOKIE_SECURE=true`.
3. Frontend: put the backend URL in `frontend/vercel.json`, then deploy the `frontend` folder on Vercel.

## Live links
- Frontend: _add after deploying_
- Backend: _add after deploying_
