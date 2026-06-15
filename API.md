# MediConnect API

Base URL for local development:

```text
http://localhost:8080/api
```

Interactive documentation:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Authentication

Registration and login return a JWT in `data.token`. Send it on protected requests:

```http
Authorization: Bearer <token>
```

Example login:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "patient@mediconnect.com",
    "password": "password123",
    "role": "PATIENT"
  }'
```

## Response Format

Successful and error responses use the same envelope:

```json
{
  "success": true,
  "message": "Optional message",
  "data": {}
}
```

Validation errors return HTTP `400`. Invalid credentials return `401`, unauthorized
role or resource access returns `403`, and missing resources return `404`.

## Endpoints

| Method | Path | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register a patient or doctor |
| `POST` | `/api/auth/login` | Public | Authenticate and receive a JWT |
| `GET` | `/api/doctors` | Public | List or search doctors |
| `GET` | `/api/doctors/{id}` | Public | Get a doctor profile |
| `GET` | `/api/doctors/me` | Doctor | Get own doctor profile |
| `PUT` | `/api/doctors/me` | Doctor | Update own doctor profile |
| `GET` | `/api/patients/me` | Patient | Get own patient profile |
| `PUT` | `/api/patients/me` | Patient | Update own patient profile |
| `POST` | `/api/appointments` | Patient | Book an appointment |
| `GET` | `/api/appointments/patient` | Patient | List own appointments |
| `GET` | `/api/appointments/doctor` | Doctor | List assigned appointments |
| `PATCH` | `/api/appointments/{id}/status` | Authenticated | Update an appointment status |
| `DELETE` | `/api/appointments/{id}` | Patient | Cancel an appointment |
| `GET` | `/api/notifications` | Authenticated | List notifications |
| `GET` | `/api/notifications/unread-count` | Authenticated | Get unread count |
| `PATCH` | `/api/notifications/{id}/read` | Authenticated | Mark one notification read |
| `PATCH` | `/api/notifications/read-all` | Authenticated | Mark all notifications read |
| `GET` | `/api/health` | Public | Check API health |

## Pagination

List endpoints accept zero-based `page` and positive `size` query parameters.
Doctor search additionally accepts `search` and `specialty`.

```text
GET /api/doctors?page=0&size=12&search=cardiology
```

Paginated data contains `content`, `page`, `size`, `totalElements`,
`totalPages`, and `last`.

## Appointment Rules

- Only patients can book appointments.
- A doctor can have only one non-cancelled appointment for a date and time.
- Database-level uniqueness prevents concurrent double booking.
- Patients can cancel their own appointments.
- Doctors can confirm, complete, or decline their own appointments.
- Cancelling releases the slot for another booking.

## Notifications

- Doctors receive notifications for new appointment requests and patient cancellations.
- Patients receive notifications when doctors confirm, decline, or complete appointments.
- Notifications are scoped to the authenticated user and persist in MongoDB.
