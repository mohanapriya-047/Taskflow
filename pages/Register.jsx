import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import AuthCard from '../components/AuthCard.jsx';
import { Alert, Field } from '../components/ui.jsx';
import { auth, errorMessage, fieldErrors } from '../services/api.js';

const EMAIL = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;

export default function Register() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: '', username: '', password: '', confirmPassword: '', phoneNumber: '', role: 'EMPLOYEE', invitationCode: '' });
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }));

  const validate = () => {
    const e = {};
    if (!EMAIL.test(form.email.trim())) e.email = 'Enter a valid email address';
    if (!/^[A-Za-z0-9_.]{3,30}$/.test(form.username)) e.username = 'Use 3-30 letters, digits, dots or underscores';
    if (form.password.length < 8 || !/[A-Za-z]/.test(form.password) || !/[0-9]/.test(form.password)) e.password = 'Use at least 8 characters with a letter and a number';
    if (form.password !== form.confirmPassword) e.confirmPassword = 'Passwords do not match';
    if (!/^\+?[0-9]{10,15}$/.test(form.phoneNumber)) e.phoneNumber = 'Enter 10-15 digits, optionally starting with +';
    if (form.role === 'MANAGER' && !form.invitationCode.trim()) e.invitationCode = 'Manager accounts need an invitation code';
    return e;
  };

  const submit = async (ev) => {
    ev.preventDefault();
    const found = validate();
    setErrors(found);
    setMessage('');
    if (Object.keys(found).length) return;
    setBusy(true);
    try {
      await auth.register({ ...form, email: form.email.trim(), invitationCode: form.role === 'MANAGER' ? form.invitationCode.trim() : '' });
      navigate('/login', { state: { notice: 'Registration successful. Please sign in.' } });
    } catch (err) {
      setErrors(fieldErrors(err));
      setMessage(errorMessage(err));
      setBusy(false);
    }
  };

  return (
    <AuthCard title="Create your account" subtitle="Join TaskFlow to manage and track projects."
      footer={<>Already registered? <Link to="/login">Sign in</Link></>}>
      <form onSubmit={submit} noValidate>
        <Alert>{message}</Alert>
        <Field label="Email address" error={errors.email}><input type="email" autoComplete="email" value={form.email} onChange={set('email')} /></Field>
        <Field label="Username" error={errors.username}><input autoComplete="username" value={form.username} onChange={set('username')} /></Field>
        <Field label="Phone number" error={errors.phoneNumber}><input type="tel" autoComplete="tel" value={form.phoneNumber} onChange={set('phoneNumber')} /></Field>
        <Field label="Password" error={errors.password}><input type="password" autoComplete="new-password" value={form.password} onChange={set('password')} /></Field>
        <Field label="Confirm password" error={errors.confirmPassword}><input type="password" autoComplete="new-password" value={form.confirmPassword} onChange={set('confirmPassword')} /></Field>
        <Field label="Role" error={errors.role}>
          <select value={form.role} onChange={set('role')}>
            <option value="EMPLOYEE">Employee</option>
            <option value="MANAGER">Manager (invitation required)</option>
          </select>
        </Field>
        {form.role === 'MANAGER' && (
          <Field label="Manager invitation code" error={errors.invitationCode}>
            <input value={form.invitationCode} onChange={set('invitationCode')} autoComplete="off" />
          </Field>
        )}
        <button className="btn primary block" disabled={busy}>{busy ? 'Creating account…' : 'Register'}</button>
      </form>
    </AuthCard>
  );
}
