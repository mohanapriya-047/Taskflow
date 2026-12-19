import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import AuthCard from '../components/AuthCard.jsx';
import { Alert, Field } from '../components/ui.jsx';
import { auth, errorMessage } from '../services/api.js';

export default function ForgotPassword() {
  const navigate = useNavigate();
  const [step, setStep] = useState('request');
  const [identifier, setIdentifier] = useState('');
  const [otp, setOtp] = useState('');
  const [message, setMessage] = useState('');
  const [notice, setNotice] = useState('');
  const [busy, setBusy] = useState(false);

  const request = async (ev) => {
    ev.preventDefault();
    if (!identifier.trim()) return setMessage('Enter your email or username');
    setBusy(true);
    setMessage('');
    try {
      const res = await auth.forgotPassword({ identifier: identifier.trim() });
      setNotice(res.message);
      setStep('verify');
    } catch (err) {
      setMessage(errorMessage(err));
    }
    setBusy(false);
  };

  const verify = async (ev) => {
    ev.preventDefault();
    if (!/^[0-9]{6}$/.test(otp)) return setMessage('Enter the 6-digit code');
    setBusy(true);
    setMessage('');
    try {
      const { resetToken } = await auth.verifyResetOtp({ identifier: identifier.trim(), otp });
      navigate('/reset-password', { state: { resetToken } });
    } catch (err) {
      setMessage(errorMessage(err));
      setBusy(false);
    }
  };

  return (
    <AuthCard title="Reset your password" subtitle="For employee accounts."
      footer={<Link to="/login">Back to sign in</Link>}>
      {step === 'request' ? (
        <form onSubmit={request} noValidate>
          <Alert>{message}</Alert>
          <Field label="Email or username"><input value={identifier} onChange={(e) => setIdentifier(e.target.value)} /></Field>
          <button className="btn primary block" disabled={busy}>{busy ? 'Sending…' : 'Send code'}</button>
        </form>
      ) : (
        <form onSubmit={verify} noValidate>
          <Alert kind="success">{notice}</Alert>
          <Alert>{message}</Alert>
          <Field label="6-digit code">
            <input className="otp-input" inputMode="numeric" autoComplete="one-time-code" maxLength={6} autoFocus
              value={otp} onChange={(e) => setOtp(e.target.value.replace(/\D/g, ''))} />
          </Field>
          <button className="btn primary block" disabled={busy}>{busy ? 'Verifying…' : 'Verify code'}</button>
          <p className="center"><button type="button" className="link" onClick={() => { setStep('request'); setOtp(''); setMessage(''); }}>Send a new code</button></p>
        </form>
      )}
    </AuthCard>
  );
}
