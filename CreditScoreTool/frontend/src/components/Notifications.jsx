import React from 'react';
import { api } from '../api.js';

export default function Notifications({ userId, items, onChanged }) {
  const unread = items.filter((n) => !n.seen).length;

  const markRead = async () => {
    await api.markNotificationsRead(userId);
    onChanged();
  };

  return (
    <section className="card">
      <div className="card-head">
        <h2>Alerts {unread > 0 && <span className="count">{unread}</span>}</h2>
        {unread > 0 && <button className="link" onClick={markRead}>Mark all as read</button>}
      </div>
      {items.length === 0 ? (
        <p className="muted">You will be notified when your score changes by 20 points or more.</p>
      ) : (
        <ul className="list">
          {items.map((n) => (
            <li key={n.id} className={n.seen ? '' : 'unread'}>
              <div>{n.message}</div>
              <div className="muted small">{new Date(n.createdAt).toLocaleString()}</div>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
