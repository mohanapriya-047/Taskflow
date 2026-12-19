import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import StatusBadge, { PriorityBadge } from '../components/StatusBadge.jsx';
import { Alert, Spinner, StatCard, fmtDate, fmtDateTime } from '../components/ui.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { employee, errorMessage } from '../services/api.js';

export default function EmployeeDashboard() {
  const { user } = useAuth();
  const [stats, setStats] = useState(null);
  const [projects, setProjects] = useState(null);
  const [message, setMessage] = useState('');

  useEffect(() => {
    Promise.all([employee.dashboard(), employee.projects()])
      .then(([s, p]) => { setStats(s); setProjects(p); })
      .catch((e) => setMessage(errorMessage(e)));
  }, []);

  if (message) return <Alert>{message}</Alert>;
  if (!stats) return <Spinner />;

  return (
    <>
      <h1>Welcome, {user.username}</h1>
      <div className="stats">
        <StatCard label="Assigned projects" value={stats.total} />
        <StatCard label="Completed" value={stats.completed} tone="green" />
        <StatCard label="In progress" value={stats.inProgress} tone="blue" />
        <StatCard label="Not started" value={stats.notStarted} tone="grey" />
      </div>
      <div className="card">
        <div className="row between"><h2>Your projects</h2><Link to="/employee/projects" className="btn primary">Update status</Link></div>
        {projects.length === 0 ? <p className="muted">No projects have been assigned to you yet.</p> : (
          <div className="table-wrap">
            <table>
              <thead><tr><th>ID</th><th>Project</th><th>Description</th><th>Manager</th><th>Start</th><th>Deadline</th><th>Priority</th><th>Status</th><th>Last updated</th></tr></thead>
              <tbody>
                {projects.map((p) => (
                  <tr key={p.id}>
                    <td>#{p.id}</td><td><strong>{p.projectName}</strong></td>
                    <td className="desc">{p.description}</td><td>{p.managerName}</td>
                    <td>{fmtDate(p.startDate)}</td><td>{fmtDate(p.deadline)}</td>
                    <td><PriorityBadge priority={p.priority} /></td>
                    <td><StatusBadge status={p.status} overdue={p.overdue} /></td>
                    <td>{fmtDateTime(p.updatedAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </>
  );
}
