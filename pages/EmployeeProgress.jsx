import { useEffect, useState } from 'react';
import StatusBadge from '../components/StatusBadge.jsx';
import { Alert, Spinner, fmtDate, fmtDateTime } from '../components/ui.jsx';
import { errorMessage, manager } from '../services/api.js';

export default function EmployeeProgress() {
  const [rows, setRows] = useState(null);
  const [message, setMessage] = useState('');
  const [openId, setOpenId] = useState(null);

  useEffect(() => {
    manager.progress().then(setRows).catch((e) => { setRows([]); setMessage(errorMessage(e)); });
  }, []);

  if (!rows) return <Spinner />;

  return (
    <>
      <h1>Employee progress</h1>
      <p className="muted">Read-only view of the projects you assigned. Only employees change status.</p>
      <Alert>{message}</Alert>
      {rows.length === 0 && !message && <div className="card"><p className="muted">No employees have registered yet.</p></div>}
      {rows.map((r) => (
        <section key={r.employeeId} className="card">
          <div className="row between wrap">
            <div><h2>{r.employeeName}</h2>
              <p className="muted">{r.assigned} assigned · {r.completed} completed · {r.pending} pending{r.overdue > 0 && <> · <span className="text-red">{r.overdue} overdue</span></>} · last update {fmtDateTime(r.lastUpdated)}</p></div>
            <div className="progress-side">
              <div className="bar" aria-label={`${r.completionPercent}% complete`}><div style={{ width: `${r.completionPercent}%` }} /></div>
              <small>{r.completionPercent}% complete</small>
            </div>
          </div>
          {r.projects.length > 0 && (
            <>
              <button className="link" onClick={() => setOpenId(openId === r.employeeId ? null : r.employeeId)}>
                {openId === r.employeeId ? 'Hide projects' : 'Show projects'}
              </button>
              {openId === r.employeeId && (
                <div className="table-wrap">
                  <table>
                    <thead><tr><th>Project</th><th>Deadline</th><th>Status</th><th>Last updated</th></tr></thead>
                    <tbody>
                      {r.projects.map((p) => (
                        <tr key={p.id}><td>{p.projectName}</td><td>{fmtDate(p.deadline)}</td>
                          <td><StatusBadge status={p.status} overdue={p.overdue} /></td><td>{fmtDateTime(p.updatedAt)}</td></tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </>
          )}
        </section>
      ))}
    </>
  );
}
