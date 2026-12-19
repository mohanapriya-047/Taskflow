# TaskFlow test cases

Automated: `cd backend && mvn test` (uses an in-memory H2 database and a mocked mailer; no email is sent).
It covers rows marked **A**. Run the rest by hand.

## Setup for manual tests
1. Follow README.md to start MySQL, backend and frontend.
2. Create a manager invitation (README, step 3) for an email you can read.

## Employee
| # | Steps | Expected | |
|---|---|---|---|
| E1 | Register with valid details, role Employee | Redirect to login with a success message | A |
| E2 | Register again with the same username or email | Field error "already registered / taken" | A |
| E3 | Register with bad email, short password, mismatched confirm, phone `12` | Each field shows its own error, nothing is saved | A |
| E4 | Sign in as Employee | Employee dashboard, welcome message with your username | A |
| E5 | Sign in with the Manager role selected using an employee account | "Invalid username, password or role" | A |
| E6 | Open My projects before any assignment | Empty-state message | |
| E7 | After a manager assigns a project, change its status to In progress, then Completed | Badge, counts and Last updated change; refresh keeps them | A |
| E8 | Call `PATCH /employee/projects/{id}/status` with extra fields (name, priority) | Only status changes | A |
| E9 | Employee calls any `/manager/...` API | 403 | A |
| E10 | Employee requests or updates a project assigned to someone else | 404 | A |
| E11 | Forgot password: enter username, enter emailed code, set new password | Back to login; new password works, old one fails | A |
| E12 | Reuse the same reset token, or an old session token after reset | 400 for the token, 401 for the old session | A |
| E13 | Log out, then press the browser Back button | Redirected to login | |

## Manager
| # | Steps | Expected | |
|---|---|---|---|
| M1 | Register as Manager with no code, a wrong code, or a code for another email | 403 "valid manager invitation required" | A |
| M2 | Register with a valid code | Success. Reusing the code fails | A |
| M3 | Sign in as Manager | Redirect to OTP page, email arrives, **no token yet** | A |
| M4 | Enter a wrong code 5 times, then the right one | Wrong codes rejected, then "too many attempts" | A |
| M5 | Wait 5 minutes and enter the code | "invalid or has expired" | A |
| M6 | Enter the correct code | Manager dashboard | A |
| M7 | Reuse the same code | Rejected | A |
| M8 | Add a project (all fields) | Appears in Projects with status Not started | A |
| M9 | Add with deadline before start date | Error on Deadline | |
| M10 | Search, filter by status, priority, employee, overdue | List narrows correctly | A |
| M11 | Edit name, description, employee, dates, priority | Saved; status unchanged | A |
| M12 | Delete, then Cancel in the dialog | Project stays | |
| M13 | Delete, then Delete in the dialog | Project removed | A |
| M14 | Employee progress page | Per-employee counts, percent bar, overdue count | A |
| M15 | Manager B opens, edits or deletes manager A's project | 404 | A |
| M16 | Project past its deadline and not completed | Red "Overdue" badge | A |
