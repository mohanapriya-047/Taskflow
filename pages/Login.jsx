import { useState } from 'react';
import { Link, useLocation, useNavigate, useSearchParams } from 'react-router-dom';
import AuthCard from '../components/AuthCard.jsx';
import { Alert, Field } from '../components/ui.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { homeFor } from '../routes/ProtectedRoute.jsx';
import { auth, errorMessage } from '../services/api.js';

export default function Login() {
  const navigate = useNavigate();
  const location = useLocation();
  const [params] = useSearchParams();
  const { signIn } = useAuth();
  const [form, setForm] = useState({ username: '', password: '', role: 'EMPLOYEE' });
  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }));
  const notice = location.state?.notice || (params.get('expired') ? 'Your session has ended. Please sign in again.' : '');

  const submit = async (ev) => {
    ev.preventDefault();
    if (!form.username.trim() || !form.password) return setMessage('Enter your username and password');
    setBusy(true);
    setMessage('');
    try {
      const result = await auth.login({ ...form, username: form.username.trim() });
      if (result.otpRequired) {
        navigate('/manager-otp', { state: { challengeToken: result.challengeToken } });
      } else {
        signIn(result.token, result.user);
        navigate(homeFor(result.user), { replace: true });
      }
    } catch (err) {
      setMessage(errorMessage(err));
      setBusy(false);
    }
  };

  return (
    <AuthCard title="Welcome back" subtitle="Sign in to continue."
      footer={<>New here? <Link to="/register">Create an account</Link></>}>
      <form onSubmit={submit} noValidate>
        <Alert kind="success">{notice}</Alert>
        <Alert>{message}</Alert>
        <Field label="Username"><input autoComplete="username" value={form.username} onChange={set('username')} /></Field>
        <Field label="Password"><input type="password" autoComplete="current-password" value={form.password} onChange={set('password')} /></Field>
        <Field label="Sign in as">
          <select value={form.role} onChange={set('role')}>
            <option value="EMPLOYEE">Employee</option>
            <option value="MANAGER">Manager</option>
          </select>
        </Field>
        <button className="btn primary block" disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</button>
        {form.role === 'EMPLOYEE' && <p className="center"><Link to="/forgot-password">Forgot password?</Link></p>}
      </form>
    </AuthCard>
  );
}
