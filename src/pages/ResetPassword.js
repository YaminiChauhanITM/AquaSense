import React, { useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { resetPassword } from '../api';

export default function ResetPassword() {
  const [searchParams] = useSearchParams();
  const [newPassword, setNewPassword] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const token = searchParams.get('token') || '';

  const submit = async (event) => {
    event.preventDefault();
    setLoading(true);
    setMessage('');
    setError('');
    try {
      await resetPassword(token, newPassword);
      setMessage('Your password has been reset. You can now sign in.');
    } catch (exception) {
      setError(exception.response?.data?.message || 'Password reset failed. Request a new reset link.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-card">
      <h1>Choose a new password</h1>
      {!token && <p className="aqua-error">This reset link is invalid or incomplete.</p>}
      {token && <form onSubmit={submit}>
        <label htmlFor="new-password">New password</label>
        <input id="new-password" type="password" minLength="8" value={newPassword}
          onChange={(event) => setNewPassword(event.target.value)} required />
        {error && <p className="aqua-error">{error}</p>}
        {message && <p className="aqua-message">{message}</p>}
        {!message && <button className="primary-button" disabled={loading}>{loading ? 'Saving...' : 'Reset password'}</button>}
      </form>}
      <Link to="/Login">Return to sign in</Link>
    </div>
  );
}
