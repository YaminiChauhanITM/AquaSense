import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { forgotPassword } from '../api';

export default function ForgotPassword() {
  const [username, setUsername] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (event) => {
    event.preventDefault();
    setLoading(true);
    setMessage('');
    setError('');
    try {
      await forgotPassword(username);
      setMessage('If the account has a registered email, password reset instructions will be sent.');
    } catch (exception) {
      setError(exception.response?.data?.message || 'Password reset could not be started.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-card">
      <h1>Forgot your password?</h1>
      <form onSubmit={submit}>
        <label htmlFor="reset-username">Username</label>
        <input id="reset-username" value={username} onChange={(event) => setUsername(event.target.value)} required />
        {message && <p className="aqua-message">{message}</p>}
        {error && <p className="aqua-error">{error}</p>}
        <button className="primary-button" disabled={loading}>{loading ? 'Sending...' : 'Send reset instructions'}</button>
      </form>
      <Link to="/Login">Return to sign in</Link>
    </div>
  );
}
