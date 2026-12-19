# TaskFlow – Project Management and Employee Progress Tracking

React + Vite frontend, Spring Boot 3.5 (Java 21) backend, MySQL 8.

```
TaskFlow/
  backend/    Spring Boot API (open this folder in IntelliJ IDEA)
  frontend/   React app (open this folder in VS Code or Cursor)
  database/   schema.sql and the manager invitation script
  docs/       API.md and TEST_CASES.md
```

## 1. Database
Install MySQL 8, then:

```sql
-- as root, in MySQL Workbench or the mysql command line
CREATE USER 'taskflow'@'localhost' IDENTIFIED BY 'choose-a-password';
```
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p -e "GRANT SELECT, INSERT, UPDATE, DELETE ON taskflow.* TO 'taskflow'@'localhost';"
```

`schema.sql` creates the `taskflow` database and the tables `users`, `projects`, `otp_verification` and `manager_invitations`. Hibernate is set to `ddl-auto=none`, so it never alters your schema.

## 2. Backend (IntelliJ IDEA)
1. Open the `backend` folder as a Maven project. Set the Project SDK to Java 21.
2. Set environment variables in **Run > Edit Configurations > TaskFlowApplication > Environment variables**:

| Variable | Required | Example / note |
|---|---|---|
| `DB_PASSWORD` | yes | the password you chose above |
| `JWT_SECRET` | yes | at least 32 random characters. Generate: `openssl rand -base64 48` |
| `DB_USERNAME` | no | default `taskflow` |
| `DB_URL` | no | default `jdbc:mysql://localhost:3306/taskflow?...` |
| `MAIL_HOST`, `MAIL_PORT` | for email | default `smtp.gmail.com`, `587` |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | for email | for Gmail use an **App Password**, not your normal password |
| `MAIL_FROM` | no | usually the same as `MAIL_USERNAME` |
| `FRONTEND_ORIGIN` | no | default `http://localhost:5173` |
| `APP_TIMEZONE` | no | default `Asia/Kolkata`; decides when a project becomes overdue |

3. Run `TaskFlowApplication`. The API listens on http://localhost:8080.
4. Or from a terminal: `cd backend && mvn spring-boot:run`. Run the tests with `mvn test`.

Without working SMTP settings, employee features work, but manager login and password reset fail with "could not send the verification email".

## 3. Create the first manager
Manager accounts need an invitation, so nobody can become a manager by choosing the role. Edit and run `database/create_manager_invitation.sql`: set the manager's email and a long random code, then give the code to that person. It works once, only for that email, for 7 days. The manager then picks **Manager** on the Register page and enters the code.

## 4. Frontend
```bash
cd frontend
npm install
npm run dev        # http://localhost:5173
```
To point at a different API, copy `.env.example` to `.env` and edit `VITE_API_URL`.

## 5. Test the full flow
Follow `docs/TEST_CASES.md`. Quick path: register an employee, register a manager with an invitation, sign in as the manager (the code arrives by email), add a project for the employee, then sign in as the employee and change its status.

## Security notes
- Passwords and OTPs are stored only as BCrypt hashes. Invitation codes, login challenge tokens and reset tokens are stored as SHA-256 hashes.
- A manager JWT is issued only after the emailed code is verified. A password reset signs out older sessions.
- Every project query includes the signed-in user's id, so other people's projects return 404.
- The JWT is kept in `sessionStorage`, so it is gone when the tab closes. For a production deployment use HTTPS and consider httpOnly cookies.
- Never commit real secrets. Put them in environment variables.
