import React, { useState } from 'react';
import AuthPage from './components/AuthPage.jsx';
import Dashboard from './components/Dashboard.jsx';
import { clearSession, getSession, saveSession } from './api.js';

export default function App() {
  const [session, setSession] = useState(getSession());

  const handleLogin = (s) => {
    saveSession(s);
    setSession(s);
  };
  const handleLogout = () => {
    clearSession();
    setSession(null);
  };

  return session ? (
    <Dashboard session={session} onLogout={handleLogout} />
  ) : (
    <AuthPage onLogin={handleLogin} />
  );
}
