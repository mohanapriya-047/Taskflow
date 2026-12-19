import { Navigate, Route, Routes } from 'react-router-dom';
import ProtectedRoute, { PublicOnly } from './routes/ProtectedRoute.jsx';
import Layout from './components/Layout.jsx';
import Register from './pages/Register.jsx';
import Login from './pages/Login.jsx';
import ManagerOTP from './pages/ManagerOTP.jsx';
import ForgotPassword from './pages/ForgotPassword.jsx';
import ResetPassword from './pages/ResetPassword.jsx';
import EmployeeDashboard from './pages/EmployeeDashboard.jsx';
import EmployeeProjects from './pages/EmployeeProjects.jsx';
import ManagerDashboard from './pages/ManagerDashboard.jsx';
import ManagerProjects from './pages/ManagerProjects.jsx';
import AddProject from './pages/AddProject.jsx';
import EditProject from './pages/EditProject.jsx';
import EmployeeProgress from './pages/EmployeeProgress.jsx';

export default function App() {
  return (
    <Routes>
      <Route element={<PublicOnly />}>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/manager-otp" element={<ManagerOTP />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />
        <Route path="/reset-password" element={<ResetPassword />} />
      </Route>

      <Route element={<ProtectedRoute role="EMPLOYEE" />}>
        <Route element={<Layout />}>
          <Route path="/employee" element={<EmployeeDashboard />} />
          <Route path="/employee/projects" element={<EmployeeProjects />} />
        </Route>
      </Route>

      <Route element={<ProtectedRoute role="MANAGER" />}>
        <Route element={<Layout />}>
          <Route path="/manager" element={<ManagerDashboard />} />
          <Route path="/manager/projects" element={<ManagerProjects />} />
          <Route path="/manager/projects/new" element={<AddProject />} />
          <Route path="/manager/projects/:id/edit" element={<EditProject />} />
          <Route path="/manager/progress" element={<EmployeeProgress />} />
        </Route>
      </Route>

      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  );
}
