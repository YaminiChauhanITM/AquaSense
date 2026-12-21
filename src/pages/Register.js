import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../AuthContext';

export default function Register() {
  const [form, setForm] = useState({ username: '', fullName: '', email: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { register } = useAuth();
  const navigate = useNavigate();

  const submit = async (event) => {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      await register(form);
      navigate('/citizen');
    } catch (exception) {
      setError(exception.response?.data?.message || 'Registration failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-card">
      <h1>Create citizen account</h1>
      <form onSubmit={submit}>
        <label htmlFor="register-username">Username</label>
        <input id="register-username" name="username" autoComplete="username" value={form.username} onChange={(event) => setForm({...form, username: event.target.value})} required />
        <label htmlFor="register-full-name">Full name</label>
        <input id="register-full-name" name="fullName" autoComplete="name" value={form.fullName} onChange={(event) => setForm({...form, fullName: event.target.value})} />
        <label htmlFor="register-email">Email</label>
        <input id="register-email" name="email" autoComplete="email" type="email" value={form.email} onChange={(event) => setForm({...form, email: event.target.value})} />
        <label htmlFor="register-password">Password</label>
        <input id="register-password" name="password" type="password" autoComplete="new-password" minLength={8} value={form.password} onChange={(event) => setForm({...form, password: event.target.value})} required />
        {error && <p className="aqua-error">{error}</p>}
        <button className="primary-button" disabled={loading}>{loading ? 'Creating account...' : 'Register'}</button>
      </form>
      <Link to="/Login">Already have an account?</Link>
    </div>
  );
}
