import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { manager, errorMessage, fieldErrors } from '../services/api.js';
import { Alert, Field, Spinner } from './ui.jsx';

const EMPTY = { projectName: '', description: '', assignedEmployeeId: '', startDate: '', deadline: '', priority: 'MEDIUM' };

/** Shared by AddProject and EditProject. Status is never sent: only the employee changes it. */
export default function ProjectForm({ initial, submitLabel, onSubmit }) {
  const navigate = useNavigate();
  const [form, setForm] = useState({ ...EMPTY, ...initial });
  const [employees, setEmployees] = useState(null);
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    manager.employees().then(setEmployees).catch((e) => { setEmployees([]); setMessage(errorMessage(e)); });
  }, []);

  const set = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }));

  const validate = () => {
    const e = {};
    if (!form.projectName.trim()) e.projectName = 'Project name is required';
    if (!form.description.trim()) e.description = 'Description is required';
    if (!form.assignedEmployeeId) e.assignedEmployeeId = 'Choose an employee';
    if (!form.startDate) e.startDate = 'Start date is required';
    if (!form.deadline) e.deadline = 'Deadline is required';
    else if (form.startDate && form.deadline < form.startDate) e.deadline = 'Deadline cannot be before the start date';
    return e;
  };

  const submit = async (e) => {
    e.preventDefault();
    const found = validate();
    setErrors(found);
    setMessage('');
    if (Object.keys(found).length) return;
    setBusy(true);
    try {
      await onSubmit({ ...form, assignedEmployeeId: Number(form.assignedEmployeeId) });
      navigate('/manager/projects', { state: { notice: 'Project saved' } });
    } catch (err) {
      setErrors(fieldErrors(err));
      setMessage(errorMessage(err));
      setBusy(false);
    }
  };

  if (!employees) return <Spinner />;

  return (
    <form className="card form-grid" onSubmit={submit} noValidate>
      <Alert>{message}</Alert>
      <Field label="Project name" error={errors.projectName}>
        <input value={form.projectName} onChange={set('projectName')} maxLength={150} />
      </Field>
      <Field label="Project description" error={errors.description}>
        <textarea rows={4} value={form.description} onChange={set('description')} maxLength={2000} />
      </Field>
      <Field label="Assign employee" error={errors.assignedEmployeeId}>
        <select value={form.assignedEmployeeId} onChange={set('assignedEmployeeId')}>
          <option value="">Select an employee</option>
          {employees.map((emp) => <option key={emp.id} value={emp.id}>{emp.username}</option>)}
        </select>
      </Field>
      <div className="two">
        <Field label="Start date" error={errors.startDate}>
          <input type="date" value={form.startDate} onChange={set('startDate')} />
        </Field>
        <Field label="Deadline" error={errors.deadline}>
          <input type="date" value={form.deadline} onChange={set('deadline')} />
        </Field>
      </div>
      <div className="two">
        <Field label="Priority" error={errors.priority}>
          <select value={form.priority} onChange={set('priority')}>
            <option value="LOW">Low</option>
            <option value="MEDIUM">Medium</option>
            <option value="HIGH">High</option>
          </select>
        </Field>
        <Field label="Status">
          <input value={initial?.statusLabel || 'Not started'} disabled readOnly />
        </Field>
      </div>
      {employees.length === 0 && !message && <Alert kind="info">No employees have registered yet.</Alert>}
      <div className="row end">
        <button type="button" className="btn ghost" onClick={() => navigate('/manager/projects')}>Cancel</button>
        <button className="btn primary" disabled={busy}>{busy ? 'Saving…' : submitLabel}</button>
      </div>
    </form>
  );
}
