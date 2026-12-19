import { useEffect, useState } from 'react';
import StatusBadge, { PriorityBadge, STATUSES, statusLabel } from '../components/StatusBadge.jsx';
import { Alert, Spinner, fmtDate, fmtDateTime } from '../components/ui.jsx';
import { employee, errorMessage } from '../services/api.js';

export default function EmployeeProjects() {
  const [projects, setProjects] = useState(null);
  const [message, setMessage] = useState('');
  const [notice, setNotice] = useState('');
  const [savingId, setSavingId] = useState(null);

  useEffect(() => {
    employee.projects().then(setProjects).catch((e) => { setProjects([]); setMessage(errorMessage(e)); });
  }, []);

  const change = async (project, status) => {
    if (status === project.status) return;
    setSavingId(project.id);
    setMessage('');
    setNotice('');
    try {
      const updated = await employee.updateStatus(project.id, status);
      setProjects((list) => list.map((p) => (p.id === updated.id ? updated : p)));
      setNotice(`"${updated.projectName}" is now ${statusLabel(updated.status).toLowerCase()}.`);
    } catch (e) {
      setMessage(errorMessage(e));
    }
    setSavingId(null);
  };

  if (!projects) return <Spinner />;

  return (
    <>
      <h1>My projects</h1>
      <Alert>{message}</Alert>
      <Alert kind="success">{notice}</Alert>
      {projects.length === 0 && <div className="card"><p className="muted">No projects have been assigned to you yet.</p></div>}
      <div className="cards">
        {projects.map((p) => (
          <article key={p.id} className="card project-card">
            <div className="row between">
              <h3>{p.projectName}</h3>
              <PriorityBadge priority={p.priority} />
            </div>
            <p>{p.description}</p>
            <dl>
              <div><dt>Project ID</dt><dd>#{p.id}</dd></div>
              <div><dt>Manager</dt><dd>{p.managerName}</dd></div>
              <div><dt>Start</dt><dd>{fmtDate(p.startDate)}</dd></div>
              <div><dt>Deadline</dt><dd>{fmtDate(p.deadline)}</dd></div>
              <div><dt>Last updated</dt><dd>{fmtDateTime(p.updatedAt)}</dd></div>
              <div><dt>Status</dt><dd><StatusBadge status={p.status} overdue={p.overdue} /></dd></div>
            </dl>
            <label className="field">
              <span>Update completion status</span>
              <select value={p.status} disabled={savingId === p.id} onChange={(e) => change(p, e.target.value)}>
                {STATUSES.map((s) => <option key={s} value={s}>{statusLabel(s)}</option>)}
              </select>
            </label>
          </article>
        ))}
      </div>
    </>
  );
}
