import { useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import AuthCard from '../components/AuthCard.jsx';
import { Alert, Field } from '../components/ui.jsx';
import { auth, errorMessage, fieldErrors } from '../services/api.js';

export default function ResetPassword() {
  const navigate = useNavigate();
  const resetToken = useLocation().state?.resetToken;
  const [form, setForm] = useState({ newPassword: '', confirmPassword: '' });
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);

  if (!resetToken) return <Navigate to="/forgot-password" replace />;
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }));

  const submit = async (ev) => {
    ev.preventDefault();
    const found = {};
    if (form.newPassword.length < 8 || !/[A-Za-z]/.test(form.newPassword) || !/[0-9]/.test(form.newPassword)) found.newPassword = 'Use at least 8 characters with a letter and a number';
    if (form.newPassword !== form.confirmPassword) found.confirmPassword = 'Passwords do not match';
    setErrors(found);
    setMessage('');
    if (Object.keys(found).length) return;
    setBusy(true);
    try {
      await auth.resetPassword({ resetToken, ...form });
      navigate('/login', { replace: true, state: { notice: 'Password updated. Please sign in.' } });
    } catch (err) {
      setErrors(fieldErrors(err));
      setMessage(errorMessage(err));
      setBusy(false);
    }
  };

  return (
    <AuthCard title="Choose a new password" footer={<Link to="/login">Back to sign in</Link>}>
      <form onSubmit={submit} noValidate>
        <Alert>{message}</Alert>
        <Field label="New password" error={errors.newPassword}><input type="password" autoComplete="new-password" value={form.newPassword} onChange={set('newPassword')} /></Field>
        <Field label="Confirm new password" error={errors.confirmPassword}><input type="password" autoComplete="new-password" value={form.confirmPassword} onChange={set('confirmPassword')} /></Field>
        <button className="btn primary block" disabled={busy}>{busy ? 'Saving…' : 'Update password'}</button>
      </form>
    </AuthCard>
  );
}
