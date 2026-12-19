import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Alert, Spinner, StatCard } from '../components/ui.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { errorMessage, manager } from '../services/api.js';

export default function ManagerDashboard() {
  const { user } = useAuth();
  const [stats, setStats] = useState(null);
  const [message, setMessage] = useState('');

  useEffect(() => {
    manager.dashboard().then(setStats).catch((e) => setMessage(errorMessage(e)));
  }, []);

  if (message) return <Alert>{message}</Alert>;
  if (!stats) return <Spinner />;

  return (
    <>
      <h1>Welcome, {user.username}</h1>
      <div className="stats">
        <StatCard label="Total projects" value={stats.total} />
        <StatCard label="Completed" value={stats.completed} tone="green" />
        <StatCard label="In progress" value={stats.inProgress} tone="blue" />
        <StatCard label="Not started" value={stats.notStarted} tone="grey" />
        <StatCard label="Overdue" value={stats.overdue} tone="red" />
        <StatCard label="Total employees" value={stats.totalEmployees} />
      </div>
      <div className="card row between wrap">
        <div><h2>Keep things moving</h2><p className="muted">Assign new work or see who is behind.</p></div>
        <div className="row">
          <Link className="btn primary" to="/manager/projects/new">Add project</Link>
          <Link className="btn ghost" to="/manager/progress">View employee progress</Link>
        </div>
      </div>
    </>
  );
}
