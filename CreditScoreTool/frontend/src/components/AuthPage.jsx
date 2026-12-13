import React, { useState } from 'react';
import { api } from '../api.js';

export default function AuthPage({ onLogin }) {
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState({ username: '', email: '', password: '' });
  const [error, setError] = useState('');
  const [info, setInfo] = useState('');
  const [busy, setBusy] = useState(false);

  const set = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  const login = async (username, password) => {
    const res = await api.login(username, password);
    onLogin({
      token: res.token,
      userId: res.userId,
      username: res.username,
      role: res.role,
    });
  };

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    setInfo('');
    setBusy(true);
    try {
      if (mode === 'register') {
        await api.register(form.username, form.email, form.password);
        await login(form.username, form.password); // sign the new user straight in
      } else {
        await login(form.username, form.password);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  const switchMode = (next) => {
    setMode(next);
    setError('');
    setInfo('');
  };

  return (
    <div className="auth-wrap">
      <div className="auth-card">
        <h1>Credit Score Tool</h1>
        <p className="muted">Check, track and understand your credit score.</p>

        <div className="tabs">
          <button className={mode === 'login' ? 'tab active' : 'tab'} onClick={() => switchMode('login')} type="button">
            Log in
          </button>
          <button className={mode === 'register' ? 'tab active' : 'tab'} onClick={() => switchMode('register')} type="button">
            Register
          </button>
        </div>

        <form onSubmit={submit}>
          <label>
            Username
            <input value={form.username} onChange={set('username')} required minLength={3} autoComplete="username" />
          </label>
          {mode === 'register' && (
            <label>
              Email
              <input type="email" value={form.email} onChange={set('email')} required autoComplete="email" />
            </label>
          )}
          <label>
            Password
            <input
              type="password"
              value={form.password}
              onChange={set('password')}
              required
              minLength={mode === 'register' ? 8 : 1}
              autoComplete={mode === 'register' ? 'new-password' : 'current-password'}
            />
          </label>
          {mode === 'register' && <p className="hint">At least 8 characters.</p>}

          {error && <div className="alert error">{error}</div>}
          {info && <div className="alert ok">{info}</div>}

          <button className="primary" disabled={busy}>
            {busy ? 'Please wait…' : mode === 'login' ? 'Log in' : 'Create account'}
          </button>
        </form>

        <p className="hint demo">Demo bank officer: <b>officer</b> / <b>Officer@123</b></p>
      </div>
    </div>
  );
}
