import React from 'react';

const COLORS = {
  EXCEPTIONAL: '#15803d',
  VERY_GOOD: '#65a30d',
  GOOD: '#ca8a04',
  FAIR: '#ea580c',
  POOR: '#dc2626',
};

export default function ScoreCard({ score }) {
  if (!score) {
    return (
      <section className="card">
        <h2>Current credit score</h2>
        <p className="muted">No score yet. Submit your financial details below to calculate one.</p>
      </section>
    );
  }

  const color = COLORS[score.rating] || '#334155';
  const pct = Math.max(0, Math.min(100, ((score.score - 300) / 550) * 100));
  const change = score.changeFromPrevious;

  return (
    <section className="card">
      <h2>Current credit score</h2>
      <div className="score-row">
        <div className="score-number" style={{ color }}>{score.score}</div>
        <div>
          <span className="badge" style={{ background: color }}>{score.rating.replace('_', ' ')}</span>
          {change !== 0 && (
            <div className={change > 0 ? 'delta up' : 'delta down'}>
              {change > 0 ? '▲ +' : '▼ '}{change} since last calculation
            </div>
          )}
          <div className="muted small">Updated {new Date(score.calculatedAt).toLocaleString()}</div>
        </div>
      </div>
      <div className="meter" aria-label="score position between 300 and 850">
        <div className="meter-fill" style={{ width: `${pct}%`, background: color }} />
      </div>
      <div className="meter-scale"><span>300</span><span>850</span></div>
    </section>
  );
}
