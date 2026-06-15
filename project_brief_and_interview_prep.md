# MediConnect Project Brief & Interview Preparation Guide

This document contains a comprehensive breakdown of the MediConnect platform, including its architecture, API details, resume bullet points in STAR format, and possible technical interview questions.

---

## 🛠️ Section 1: Detailed Technology Stack

### Frontend (Client-side)
* **Core Library**: **React 18** (Functional components, hooks like `useState`, `useEffect`, `useCallback`, `useContext`).
* **Build Tool & Dev Server**: **Vite** (Optimized, extremely fast HMR, compiles ES modules directly).
* **Routing**: **React Router DOM v6** (Configured with dynamic layouts, protected routes, and search params query tracking).
* **HTTP Client**: **Axios** (Configured with interceptors to automatically attach the JWT bearer token to outgoing requests and intercept `401 Unauthorized` responses to clear local sessions).
* **Styling**: **Vanilla CSS** (Custom CSS custom properties, grid layouts, responsive media queries, modern UI/UX components).

### Backend (Server-side)
* **Core Language**: **Java 21** (Leveraging modern features like Records, pattern matching, and enhanced Stream APIs).
* **Framework**: **Spring Boot 3.2.5** (Opinionated starter configuration, embedded Tomcat).
* **Security & Auth**: **Spring Security 6** (Stateless filter chain, CORS configuration, method-level security with `@PreAuthorize`, BCrypt hashing).
* **Database Driver**: **Spring Data MongoDB** (Object-Document Mapping (ODM), MongoRepository abstraction).
* **Data Validation**: **Jakarta Validation** (Annotations like `@NotBlank`, `@Email`, `@Size`, `@NotNull`).

### Database & Hosting
* **Database**: **MongoDB Atlas** (Cloud-hosted, document-based NoSQL database using replica sets).
* **Backend Hosting**: **Render** (Deployed inside a Docker container via a multi-stage [Dockerfile](file:///Users/aryamanagarwal/Desktop/vs_code_Aryaman/Projects/mediconnect/backend/Dockerfile) running on Java 21 JRE).
* **Frontend Hosting**: **Vercel** (Global CDN hosting, configured via `vercel.json` for SPA routing fallback redirects).

---

## 🏗️ Section 2: System Architecture & Flow

```mermaid
sequenceDiagram
    participant Browser as React Frontend (Vercel)
    participant Server as Spring Boot API (Render)
    participant DB as MongoDB Atlas (Cloud)

    Browser->>Server: HTTP request with header: 'Authorization: Bearer <JWT>'
    Note over Server: Security Filter Chain:<br/>1. CORS Validation<br/>2. JWT Signature Check & Extract User Details
    alt JWT is invalid / expired
        Server-->>Browser: 401 Unauthorized
    else JWT is valid
        Server->>DB: Query data (e.g. Find Doctor by ID)
        DB-->>Server: Return DB documents
        Server-->>Browser: 200 OK with JSON response
    end
```

### End-to-End Flows (Line-by-Line Execution)

#### 1. The Authentication Flow (Login)
1. The user inputs their email and password on the React login page.
2. React sends a `POST` request to `/api/auth/login` containing `LoginRequest` (email, password, role).
3. The request hits `AuthController.login()`, which delegates validation to `AuthService.login()`.
4. `AuthService` queries the database for the user by email using `UserRepository.findByEmail()`.
5. It checks if the requested login role matches the database `User.role` (otherwise rejects).
6. It passes the plain-text password and database hashed password to `authenticationManager.authenticate()`, which uses `BCryptPasswordEncoder` to match hashes.
7. Upon successful authentication, `JwtUtil` generates a stateless JWT signed with the secret key containing claims (username/email, roles, expiration).
8. The backend returns a `200 OK` response with the token, user details, and profile ID.
9. React saves the token in `localStorage`, updates the global `AuthContext`, and redirects the user to their dashboard.

#### 2. The Booking Flow
1. A logged-in patient clicks **Book Now** on a doctor's card.
2. The UI pops up a booking modal requesting a date, time slot, and reason.
3. React makes a `POST` request to `/api/appointments` with `AppointmentRequest` payload.
4. The request header includes the token: `Authorization: Bearer <JWT>`.
5. The backend's `JwtAuthFilter` intercepts the request, validates the token signature, sets security context, and Spring Security confirms the user is authorized.
6. The request hits `AppointmentController.bookAppointment()`.
7. `AppointmentService.bookAppointment()` runs the business logic:
   * Resolves the current logged-in user's email, fetching their patient profile.
   * Fetches the doctor profile using `doctorRepository.findById()`.
   * Checks if the doctor is available (`doctor.isAvailable()`).
   * Queries the database to verify the slot is not already booked by another patient.
8. If all checks pass, it builds and saves an `Appointment` document.
9. Returns the created appointment details to the frontend, which triggers a toast notification.

---

## 📑 Section 3: API Reference

| Endpoint | Method | Role Allowed | Description |
| :--- | :--- | :--- | :--- |
| `/api/auth/register` | `POST` | Public | Registers a new patient or doctor account. |
| `/api/auth/login` | `POST` | Public | Validates credentials and returns JWT bearer token. |
| `/api/doctors` | `GET` | Public | Fetches paginated list of doctors (filterable by specialty or search terms). |
| `/api/doctors/{id}` | `GET` | Public | Fetves details of a specific doctor by ID. |
| `/api/doctors/me` | `GET` | Doctor | Returns the profile of the authenticated doctor. |
| `/api/doctors/me` | `PUT` | Doctor | Updates the profile details of the authenticated doctor. |
| `/api/patients/me` | `GET` | Patient | Returns the profile of the authenticated patient. |
| `/api/patients/me` | `PUT` | Patient | Updates the profile details of the authenticated patient. |
| `/api/appointments` | `POST` | Patient | Creates a pending appointment request. |
| `/api/appointments/patient` | `GET` | Patient | Returns paginated list of appointments booked by the patient. |
| `/api/appointments/doctor` | `GET` | Doctor | Returns paginated list of appointments assigned to the doctor. |
| `/api/appointments/{id}/status` | `PATCH` | Authenticated | Allows confirming, completing, or cancelling an appointment. |
| `/api/appointments/{id}` | `DELETE` | Patient | Cancels an appointment. |
| `/api/health` | `GET` | Public | Returns system health check status (UP). |

---

## 📝 Section 4: Resume Bullet Points (STAR Structure)

Add these directly to your resume under your projects section:

* **[Situation]** Built a full-stack doctor-patient appointment booking web application from scratch to solve scheduling delays and improve communication between patients and practitioners.
* **[Task]** Tasked with designing a scalable, highly secure authentication model and a stateless booking API, hosting both backend and frontend on cloud infrastructure.
* **[Action]** Implemented a stateless JWT authentication architecture utilizing **Spring Security 6** and **Java 21**, mapped data to **MongoDB Atlas**, developed a responsive user dashboard in **React 18** with **Axios** interceptors, and deployed the backend as a **Docker** service on Render and frontend on Vercel.
* **[Result]** Validated end-to-end reliability with comprehensive JUnit unit tests and successfully resolved production database serialization and CORS issues, establishing real-time scheduling flow for 18+ practitioner profiles.

---

## 💬 Section 5: Technical Interview Questions & Answers

### Q1: Why did you choose MongoDB instead of a Relational Database (SQL) like PostgreSQL?
* **Answer**: *"I chose MongoDB because of the document model flexibility. Doctor profiles contain highly unstructured and nested data, such as variable clinic hours, lists of languages spoken, and arrays of available appointment slots. In SQL, this would require complex multi-table joins or mapping tables (e.g. DoctorLanguages, DoctorSlots). In MongoDB, a doctor's profile is stored as a single, self-contained JSON-like document, resulting in faster read times, simpler object serialization in Java, and easier horizontal scalability."*

### Q2: How does stateless JWT authentication work in your application?
* **Answer**: *"JWT is stateless, meaning the backend does not store session logs in memory. When a user logs in, the backend signs user details (email, role, expiration) with a secret key and returns a token. The frontend stores this token and includes it in the header of every API call (`Authorization: Bearer <token>`). The backend interceptor, `JwtAuthFilter`, extracts the token, verifies the signature, and populates Spring Security's context. This setup is highly scalable because any backend instance can verify the token without sharing a central session store."*

### Q3: What is a CORS error, and how did you resolve it in your production deployment?
* **Answer**: *"CORS (Cross-Origin Resource Sharing) is a security protocol enforced by browsers. Since our frontend is hosted on Vercel and our API is on Render, the browser blocks request responses unless the backend explicitly consents. I resolved this in Spring Security by configuring a `CorsConfigurationSource` bean that loads allowed origins dynamically from an environment variable (`ALLOWED_ORIGINS`). In Render, I set this environment variable to our specific Vercel production URL. Because our API uses credentials (cookies/tokens), we could not use the wildcard (`*`) value, as browsers block credential-sharing with wildcards."*

### Q4: You encountered a bug where a newly seeded doctor could be found, but booking an appointment returned `Doctor not found (404)`. What caused this and how did you fix it?
* **Answer**: *"This was caused by a type mismatch in MongoDB. In Spring Data MongoDB, the `@Id` field on our `Doctor` Java class is defined as a `String`. By default, Spring Data maps 24-character hexadecimal strings to MongoDB's native `ObjectId` binary format. When we initially seeded the database using a Node.js script, we wrote the IDs as plain text `Strings`. When a patient booked an appointment, the backend called `doctorRepository.findById(id)` which searched for `{ "_id": ObjectId(id) }`. Since the database stored it as a String, the lookup returned null. I resolved this by correcting the seeder script to insert user and doctor documents using native MongoDB `ObjectId` types."*

### Q5: How is role-based access control (RBAC) enforced in the system?
* **Answer**: *"RBAC is enforced at two levels. First, when generating the JWT, we write the user's role into the token claims. On incoming requests, our `JwtAuthFilter` parses these claims and loads them into Spring Security's `GrantedAuthority` context. Second, at the controller layer, we use method-level annotations like `@PreAuthorize("hasRole('PATIENT')")` on endpoints (like booking appointments) and `@PreAuthorize("hasRole('DOCTOR')")` on doctor profile updates. This prevents patients from modifying doctor profiles and vice-versa."*
