import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { createDemoAdmin, getDemoAdminSetupStatus } from '../api';

export default function DemoAdminSetup() {
  const [available, setAvailable] = useState(null);
  const [checking, setChecking] = useState(true);
  const [error, setError] = useState('');
  const [created, setCreated] = useState(false);
  const [loading, setLoading] = useState(false);
  const [form, setForm] = useState({ setupToken: '', username: 'admin', email: '', password: '' });

  useEffect(() => {
    getDemoAdminSetupStatus()
      .then(({ data }) => setAvailable(data.available))
      .catch(() => setError('Admin setup is available only while the isolated demo backend is running.'))
      .finally(() => setChecking(false));
  }, []);

  const submit = async (event) => {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      await createDemoAdmin(form);
      setCreated(true);
      setAvailable(false);
      setForm({ setupToken: '', username: 'admin', email: '', password: '' });
    } catch (exception) {
      setError(exception.response?.data?.message || 'Admin setup failed. Check the setup token and entered details.');
    } finally {
      setLoading(false);
    }
  };

  if (checking) return <p className="aqua-loading">Checking local demo setup...</p>;

  return (
    <section className="auth-card" aria-labelledby="demo-admin-title">
      <h1 id="demo-admin-title">Local demo Admin setup</h1>
      <p>This one-time setup is only available with the isolated H2 demo backend on this computer.</p>
      {error && <p className="aqua-error" role="alert">{error}</p>}
      {created ? (
        <div>
          <p className="aqua-message" role="status">Your Admin account was created. Sign in with your username and password.</p>
          <Link to="/Login">Go to sign in</Link>
        </div>
      ) : available === false ? (
        <div>
          <p>Admin setup is complete or unavailable. The setup endpoint can only be used once.</p>
          <Link to="/Login">Go to sign in</Link>
        </div>
      ) : available ? (
        <form onSubmit={submit}>
          <label htmlFor="setup-token">One-time setup token</label>
          <input
            id="setup-token"
            type="password"
            autoComplete="off"
            minLength="32"
            maxLength="256"
            required
            value={form.setupToken}
            onChange={(event) => setForm({ ...form, setupToken: event.target.value })}
          />
          <label htmlFor="admin-username">Username</label>
          <input
            id="admin-username"
            autoComplete="username"
            readOnly
            required
            value={form.username}
          />
          <label htmlFor="admin-email">Email</label>
          <input
            id="admin-email"
            type="email"
            autoComplete="email"
            maxLength="150"
            required
            value={form.email}
            onChange={(event) => setForm({ ...form, email: event.target.value })}
          />
          <label htmlFor="admin-password">Password (at least 12 characters)</label>
          <input
            id="admin-password"
            type="password"
            autoComplete="new-password"
            minLength="12"
            maxLength="72"
            required
            value={form.password}
            onChange={(event) => setForm({ ...form, password: event.target.value })}
          />
          <button className="primary-button" disabled={loading}>
            {loading ? 'Creating Admin...' : 'Create Admin account'}
          </button>
        </form>
      ) : (
        <p className="aqua-error">Unable to determine whether Admin setup is available.</p>
      )}
    </section>
  );
}
