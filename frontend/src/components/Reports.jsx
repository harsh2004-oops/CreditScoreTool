import React, { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';

export default function Reports({ userId }) {
  const [reports, setReports] = useState([]);
  const [format, setFormat] = useState('PDF');
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    try {
      setReports(await api.listReports(userId));
    } catch (e) {
      setError(e.message);
    }
  }, [userId]);

  useEffect(() => { load(); }, [load]);

  // reports are generated in the background: poll while any is still pending
  useEffect(() => {
    if (!reports.some((r) => r.status === 'PENDING')) return undefined;
    const t = setInterval(load, 2000);
    return () => clearInterval(t);
  }, [reports, load]);

  const request = async () => {
    setError('');
    try {
      await api.requestReport(userId, format);
      await load();
    } catch (e) {
      setError(e.message);
    }
  };

  const download = async (r) => {
    try {
      const blob = await api.downloadReport(r.id);
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `credit-report-${r.id}.${r.format.toLowerCase()}`;
      a.click();
      URL.revokeObjectURL(url);
    } catch (e) {
      setError(e.message);
    }
  };

  return (
    <section className="card">
      <div className="card-head">
        <h2>Reports</h2>
        <div className="inline">
          <select value={format} onChange={(e) => setFormat(e.target.value)}>
            <option value="PDF">PDF</option>
            <option value="HTML">HTML</option>
          </select>
          <button className="primary small-btn" onClick={request}>Generate</button>
        </div>
      </div>
      {error && <div className="alert error">{error}</div>}
      {reports.length === 0 ? (
        <p className="muted">No reports yet.</p>
      ) : (
        <ul className="list">
          {reports.map((r) => (
            <li key={r.id} className="row">
              <div>
                <b>#{r.id}</b> · {r.format}
                <div className="muted small">{new Date(r.createdAt).toLocaleString()}</div>
              </div>
              <div className="inline">
                <span className={`status ${r.status.toLowerCase()}`} title={r.errorMessage || ''}>{r.status}</span>
                {r.status === 'COMPLETED' && <button className="link" onClick={() => download(r)}>Download</button>}
              </div>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
