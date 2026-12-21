import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext';

export default function Login() {
  const [form, setForm] = useState({ username: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();
  const { login } = useAuth();

  const submit = async (event) => {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      const user = await login(form);
      if (user.role === 'ADMIN') navigate('/admin/dashboard');
      else if (user.role === 'WATER_OFFICER') navigate('/officer');
      else navigate('/citizen');
    } catch (exception) {
      setError(exception.response?.data?.message || 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-card">
      <h1>Sign in to AquaSense</h1>
      <form onSubmit={submit}>
        <label htmlFor="login-username">Username</label>
        <input id="login-username" name="username" autoComplete="username" value={form.username} onChange={(event) => setForm({...form, username: event.target.value})} required />
        <label htmlFor="login-password">Password</label>
        <input id="login-password" name="password" type="password" autoComplete="current-password" value={form.password} onChange={(event) => setForm({...form, password: event.target.value})} required />
        {error && <p className="aqua-error">{error}</p>}
        <button className="primary-button" disabled={loading}>{loading ? 'Signing in...' : 'Sign in'}</button>
      </form>
      <Link to="/forgot-password">Forgot password?</Link>
      <Link to="/Register">Create a citizen account</Link>
      <Link to="/setup-admin">Set up the local demo Admin</Link>
    </div>
  );
}
