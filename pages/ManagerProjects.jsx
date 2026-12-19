import { useCallback, useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import StatusBadge, { PriorityBadge, STATUSES, statusLabel } from '../components/StatusBadge.jsx';
import { Alert, ConfirmDialog, Spinner, fmtDate, fmtDateTime } from '../components/ui.jsx';
import { errorMessage, manager } from '../services/api.js';

export default function ManagerProjects() {
  const [projects, setProjects] = useState(null);
  const [employees, setEmployees] = useState([]);
  const [filters, setFilters] = useState({ search: '', status: '', priority: '', employeeId: '', overdue: false });
  const [message, setMessage] = useState('');
  const [notice, setNotice] = useState(useLocation().state?.notice || '');
  const [toDelete, setToDelete] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const load = useCallback(() => {
    const params = {};
    Object.entries(filters).forEach(([k, v]) => { if (v !== '' && v !== false) params[k] = v; });
    return manager.projects(params).then(setProjects).catch((e) => { setProjects([]); setMessage(errorMessage(e)); });
  }, [filters]);

  useEffect(() => { manager.employees().then(setEmployees).catch(() => {}); }, []);
  // Wait briefly after typing so the backend is not hit on every key press.
  useEffect(() => { const t = setTimeout(load, 250); return () => clearTimeout(t); }, [load]);

  const set = (k) => (e) => setFilters((f) => ({ ...f, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value }));

  const remove = async () => {
    setDeleting(true);
    try {
      await manager.deleteProject(toDelete.id);
      setNotice(`"${toDelete.projectName}" was deleted.`);
      setMessage('');
      setToDelete(null);
      await load();
    } catch (e) {
      setMessage(errorMessage(e));
      setToDelete(null);
    }
    setDeleting(false);
  };

  return (
    <>
      <div className="row between wrap"><h1>Projects</h1><Link className="btn primary" to="/manager/projects/new">Add project</Link></div>
      <Alert kind="success">{notice}</Alert>
      <Alert>{message}</Alert>
      <div className="card filters">
        <input placeholder="Search name, description or employee" value={filters.search} onChange={set('search')} />
        <select value={filters.status} onChange={set('status')}>
          <option value="">All statuses</option>
          {STATUSES.map((s) => <option key={s} value={s}>{statusLabel(s)}</option>)}
        </select>
        <select value={filters.priority} onChange={set('priority')}>
          <option value="">All priorities</option>
          <option value="LOW">Low</option><option value="MEDIUM">Medium</option><option value="HIGH">High</option>
        </select>
        <select value={filters.employeeId} onChange={set('employeeId')}>
          <option value="">All employees</option>
          {employees.map((e) => <option key={e.id} value={e.id}>{e.username}</option>)}
        </select>
        <label className="check"><input type="checkbox" checked={filters.overdue} onChange={set('overdue')} /> Overdue only</label>
      </div>
      {!projects ? <Spinner /> : (
        <div className="card">
          {projects.length === 0 ? <p className="muted">No projects match.</p> : (
            <div className="table-wrap">
              <table>
                <thead><tr><th>ID</th><th>Project</th><th>Description</th><th>Employee</th><th>Start</th><th>Deadline</th><th>Priority</th><th>Status</th><th>Last updated</th><th /></tr></thead>
                <tbody>
                  {projects.map((p) => (
                    <tr key={p.id}>
                      <td>#{p.id}</td><td><strong>{p.projectName}</strong></td><td className="desc">{p.description}</td>
                      <td>{p.assignedEmployeeName}</td><td>{fmtDate(p.startDate)}</td><td>{fmtDate(p.deadline)}</td>
                      <td><PriorityBadge priority={p.priority} /></td>
                      <td><StatusBadge status={p.status} overdue={p.overdue} /></td>
                      <td>{fmtDateTime(p.updatedAt)}</td>
                      <td className="actions">
                        <Link className="btn small ghost" to={`/manager/projects/${p.id}/edit`}>Edit</Link>
                        <button className="btn small danger-ghost" onClick={() => setToDelete(p)}>Delete</button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
      {toDelete && (
        <ConfirmDialog title="Delete project?" confirmLabel="Delete" busy={deleting}
          message={`"${toDelete.projectName}" will be permanently deleted. This cannot be undone.`}
          onConfirm={remove} onCancel={() => setToDelete(null)} />
      )}
    </>
  );
}
