import React, { useState } from 'react';
import { api } from '../api.js';

const FIELDS = [
  { name: 'monthlyIncome', label: 'Monthly income', step: '0.01' },
  { name: 'totalDebt', label: 'Total debt', step: '0.01' },
  { name: 'creditLimit', label: 'Total credit limit', step: '0.01' },
  { name: 'creditUsed', label: 'Credit currently used', step: '0.01' },
  { name: 'onTimePayments', label: 'On-time payments', step: '1' },
  { name: 'latePayments', label: 'Late payments', step: '1' },
  { name: 'accountAgeMonths', label: 'Oldest account age (months)', step: '1' },
  { name: 'hardInquiries', label: 'Hard inquiries (last 2 years)', step: '1' },
];

const SAMPLE = {
  monthlyIncome: 4500, totalDebt: 12000, creditLimit: 15000, creditUsed: 4500,
  onTimePayments: 40, latePayments: 2, accountAgeMonths: 60, hardInquiries: 1,
};

export default function CalculationForm({ targetUserId, onSubmitted }) {
  const [values, setValues] = useState(SAMPLE);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState(null);

  const set = (name) => (e) => setValues({ ...values, [name]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setBusy(true);
    setMessage(null);
    try {
      const payload = Object.fromEntries(FIELDS.map((f) => [f.name, Number(values[f.name])]));
      await api.submitFinancialData(targetUserId, payload);
      setMessage({ type: 'ok', text: 'Submitted. Calculating your score…' });
      await onSubmitted();
      setMessage({ type: 'ok', text: 'Score updated.' });
    } catch (err) {
      setMessage({ type: 'error', text: err.message });
    } finally {
      setBusy(false);
    }
  };

  return (
    <section className="card">
      <h2>Calculate a new score</h2>
      <form onSubmit={submit} className="grid-form">
        {FIELDS.map((f) => (
          <label key={f.name}>
            {f.label}
            <input type="number" min="0" step={f.step} required value={values[f.name]} onChange={set(f.name)} />
          </label>
        ))}
        <div className="form-actions">
          <button className="primary" disabled={busy}>{busy ? 'Calculating…' : 'Calculate score'}</button>
        </div>
      </form>
      {message && <div className={`alert ${message.type}`}>{message.text}</div>}
    </section>
  );
}
