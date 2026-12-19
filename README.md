# TaskFlow – Full-Stack Project Management System

TaskFlow is a full-stack project management application designed to help teams organize projects, manage employees, assign tasks, and track work progress through a centralized dashboard.

## 🚀 Features

### User Authentication
- User registration and login
- JWT-based authentication
- Forgot password and password reset
- Role-based access control
- OTP verification

### Project Management
- Create and manage projects
- Assign project managers and employees
- Track project status and progress
- Organize project information

### Task Management
- Assign tasks to employees
- Set task priorities and statuses
- Monitor task progress
- Manage employee responsibilities

### Dashboard
- View project summaries
- Monitor employee progress
- Track project activities

## 🛠️ Technologies Used

| Component | Technology |
|---|---|
| Frontend | React.js, JavaScript, CSS |
| Backend | Java, Spring Boot |
| Database | MySQL |
| Authentication | Spring Security, JWT |
| Build Tool | Maven |
| Development Tools | IntelliJ IDEA, VS Code, DBeaver |
| Version Control | Git and GitHub |

## 📁 Project Structure

```text
TaskFlow/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   └── pom.xml
│
├── frontend/
│   ├── components/
│   ├── context/
│   ├── pages/
│   ├── routes/
│   ├── services/
│   └── styles/
│
├── database/
├── docs/
├── .gitignore
└── README.md
```

## ⚙️ Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/mohanapriya-047/Taskflow.git
cd Taskflow
```

### 2. Configure the Database

- Install and start MySQL.
- Create the TaskFlow database.
- Execute the SQL scripts available in the `database` folder.
- Configure your database credentials in the backend environment.

### 3. Run the Backend

```bash
cd backend
```

Configure the required environment variables, including database credentials and JWT secret.

Run the Spring Boot application using IntelliJ IDEA or Maven:

```bash
mvn spring-boot:run
```

### 4. Run the Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Open the local frontend URL displayed in the terminal.

## 🔐 Security

- JWT-based authentication
- Password encryption
- Role-based authorization
- Protected API endpoints

## 👩‍💻 Developer

**Mohana Priya**

GitHub: https://github.com/mohanapriya-047

## 📌 Project

**TaskFlow – Full-Stack Project Management System**

Built using React.js, Java Spring Boot and MySQL.

---

*TaskFlow – Plan, Manage and Achieve Together.*
