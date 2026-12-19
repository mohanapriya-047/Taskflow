# TaskFlow API

Base URL: `http://localhost:8080/api`. All bodies are JSON. Protected routes need `Authorization: Bearer <jwt>`.

Every response uses this shape:

```json
{ "success": true, "message": "OK", "data": { }, "errors": null }
```

On failure `success` is `false`, `data` is `null` and `errors` may map field names to messages.

| Status | Meaning |
|---|---|
| 400 | Validation failed, or a bad / expired code |
| 401 | Not signed in, or wrong credentials |
| 403 | Signed in but not allowed (wrong role, bad manager invitation) |
| 404 | Not found, **including projects that belong to someone else** |
| 409 | Email or username already in use |
| 429 | Too many OTP requests or wrong attempts |

## Authentication (public)

| Method and path | Body | Result |
|---|---|---|
| `POST /auth/register` | `email, username, password, confirmPassword, phoneNumber, role, invitationCode` (code only for `MANAGER`) | 201, the new user |
| `POST /auth/login` | `username, password, role` | Employee: `{otpRequired:false, token, user}`. Manager: `{otpRequired:true, challengeToken}` and a code is emailed |
| `POST /auth/verify-manager-otp` | `challengeToken, otp` | `{token, user}` |
| `POST /auth/forgot-password` | `identifier` (email or username) | Always 200, so account existence is not revealed |
| `POST /auth/verify-reset-otp` | `identifier, otp` | `{resetToken}` (single use, 10 minutes) |
| `POST /auth/reset-password` | `resetToken, newPassword, confirmPassword` | 200. Signs out all older sessions |

Rules: password 8-72 characters with a letter and a number; username 3-30 of letters, digits, `.` `_`; phone 10-15 digits with optional `+`. Codes are 6 digits, valid 5 minutes, 5 wrong attempts allowed, 60 seconds between codes, 5 codes per hour. Only the newest code works.

## Employee (role EMPLOYEE)

| Method and path | Notes |
|---|---|
| `GET /employee/dashboard` | `total, completed, inProgress, notStarted, overdue` |
| `GET /employee/projects` | Only projects assigned to the caller |
| `GET /employee/projects/{id}` | Full details of one assigned project |
| `PATCH /employee/projects/{id}/status` | Body `{ "status": "NOT_STARTED" \| "IN_PROGRESS" \| "COMPLETED" }`. Any other field is ignored |

## Manager (role MANAGER)

| Method and path | Notes |
|---|---|
| `GET /manager/dashboard` | Project counts plus `totalEmployees` |
| `GET /manager/employees` | Approved employees, for the assignment dropdown |
| `GET /manager/progress` | Per employee: counts, `completionPercent`, `lastUpdated`, projects (this manager's only) |
| `GET /manager/projects` | Optional `search, status, priority, employeeId, overdue=true` |
| `POST /manager/projects` | `projectName, description, assignedEmployeeId, startDate, deadline, priority`. Status starts as `NOT_STARTED` |
| `GET /manager/projects/{id}` | Own projects only |
| `PUT /manager/projects/{id}` | Same body as create. Status is never changed |
| `DELETE /manager/projects/{id}` | Own projects only |

`overdue` is computed (deadline passed and not completed) in the `APP_TIMEZONE` zone. It is not stored.

## Other

`GET /users/me` returns the signed-in user.
