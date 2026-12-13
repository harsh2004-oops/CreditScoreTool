import React, { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';
import ScoreCard from './ScoreCard.jsx';
import HistoryChart from './HistoryChart.jsx';
import CalculationForm from './CalculationForm.jsx';
import Notifications from './Notifications.jsx';
import Reports from './Reports.jsx';

export default function Dashboard({ session, onLogout }) {
  const isOfficer = session.role === 'OFFICER';
  const [targetId, setTargetId] = useState(session.userId);
  const [lookupId, setLookupId] = useState('');
  const [latest, setLatest] = useState(null);
  const [history, setHistory] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [error, setError] = useState('');

  const fetchLatest = useCallback(async (id) => {
    try {
      return await api.latestScore(id);
    } catch (e) {
      if (e.status === 404) return null; // no score calculated yet
      throw e;
    }
  }, []);

  const loadAll = useCallback(async () => {
    setError('');
    try {
      const [l, h, n] = await Promise.all([
        fetchLatest(targetId),
        api.scoreHistory(targetId),
        api.notifications(targetId),
      ]);
      setLatest(l);
      setHistory(h);
      setNotifications(n);
    } catch (e) {
      if (e.status === 401) onLogout(); // token expired
      else setError(e.message);
    }
  }, [targetId, fetchLatest, onLogout]);

  useEffect(() => { loadAll(); }, [loadAll]);

  // The score is calculated asynchronously (Kafka), so wait until a newer one appears.
  const waitForNewScore = async () => {
    const previousId = latest?.id;
    for (let i = 0; i < 20; i++) {
      await new Promise((r) => setTimeout(r, 1000));
      const current = await fetchLatest(targetId);
      if (current && current.id !== previousId) {
        await loadAll();
        return;
      }
    }
    await loadAll();
    throw new Error('The score is taking longer than expected. Check that the Kafka and scoring services are running.');
  };

  const lookup = (e) => {
    e.preventDefault();
    const id = Number(lookupId);
    if (id > 0) setTargetId(id);
  };

  return (
    <div className="page">
      <header className="topbar">
        <div className="brand">Credit Score Tool</div>
        <div className="user">
          <span>{session.username} <span className="role">{session.role}</span></span>
          <button className="link" onClick={onLogout}>Log out</button>
        </div>
      </header>

      <main className="content">
        {isOfficer && (
          <section className="card officer">
            <form onSubmit={lookup} className="inline">
              <label className="inline">
                Viewing customer ID
                <input type="number" min="1" placeholder={String(targetId)} value={lookupId} onChange={(e) => setLookupId(e.target.value)} />
              </label>
              <button className="primary small-btn">Load</button>
              <span className="muted small">Currently showing user #{targetId}</span>
            </form>
          </section>
        )}

        {error && <div className="alert error">{error}</div>}

        <div className="grid">
          <ScoreCard score={latest} />
          <Notifications userId={targetId} items={notifications} onChanged={loadAll} />
        </div>
        <HistoryChart history={history} />
        <CalculationForm targetUserId={targetId} onSubmitted={waitForNewScore} />
        <Reports key={targetId} userId={targetId} />
      </main>
    </div>
  );
}
