import React from 'react';
import { CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';

export default function HistoryChart({ history }) {
  const data = (history || []).map((h) => ({
    label: new Date(h.calculatedAt).toLocaleDateString(undefined, { month: 'short', day: 'numeric' }),
    time: new Date(h.calculatedAt).toLocaleString(),
    score: h.score,
  }));

  return (
    <section className="card">
      <h2>Score history</h2>
      {data.length === 0 ? (
        <p className="muted">History appears here after the first calculation.</p>
      ) : (
        <div style={{ width: '100%', height: 280 }}>
          <ResponsiveContainer>
            <LineChart data={data} margin={{ top: 10, right: 20, bottom: 0, left: 0 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
              <XAxis dataKey="label" />
              <YAxis domain={[300, 850]} />
              <Tooltip labelFormatter={(_, payload) => payload?.[0]?.payload?.time} />
              <Line type="monotone" dataKey="score" stroke="#2563eb" strokeWidth={3} dot={{ r: 4 }} />
            </LineChart>
          </ResponsiveContainer>
        </div>
      )}
    </section>
  );
}
