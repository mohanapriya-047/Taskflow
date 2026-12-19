import { useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import AuthCard from '../components/AuthCard.jsx';
import { Alert, Field } from '../components/ui.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { auth, errorMessage } from '../services/api.js';

export default function ManagerOTP() {
  const navigate = useNavigate();
  const challengeToken = useLocation().state?.challengeToken;
  const { signIn } = useAuth();
  const [otp, setOtp] = useState('');
  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);

  if (!challengeToken) return <Navigate to="/login" replace />;

  const submit = async (ev) => {
    ev.preventDefault();
    if (!/^[0-9]{6}$/.test(otp)) return setMessage('Enter the 6-digit code');
    setBusy(true);
    setMessage('');
    try {
      const result = await auth.verifyManagerOtp({ challengeToken, otp });
      signIn(result.token, result.user);
      navigate('/manager', { replace: true });
    } catch (err) {
      setMessage(errorMessage(err));
      setOtp('');
      setBusy(false);
    }
  };

  return (
    <AuthCard title="Verify it's you" subtitle="We emailed a 6-digit code to your registered address. It expires in 5 minutes."
      footer={<Link to="/login">Back to sign in (sends a new code)</Link>}>
      <form onSubmit={submit} noValidate>
        <Alert>{message}</Alert>
        <Field label="Verification code">
          <input className="otp-input" inputMode="numeric" autoComplete="one-time-code" maxLength={6} autoFocus
            value={otp} onChange={(e) => setOtp(e.target.value.replace(/\D/g, ''))} />
        </Field>
        <button className="btn primary block" disabled={busy}>{busy ? 'Verifying…' : 'Verify and continue'}</button>
      </form>
    </AuthCard>
  );
}
