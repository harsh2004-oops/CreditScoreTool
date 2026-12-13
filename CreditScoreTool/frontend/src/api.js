// All HTTP calls go through the API gateway (default http://localhost:8080).
const BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080';
const SESSION_KEY = 'cs_session';

export function getSession() {
  try {
    return JSON.parse(localStorage.getItem(SESSION_KEY));
  } catch {
    return null;
  }
}
export function saveSession(session) {
  localStorage.setItem(SESSION_KEY, JSON.stringify(session));
}
export function clearSession() {
  localStorage.removeItem(SESSION_KEY);
}

async function send(path, { method = 'GET', body, blob = false } = {}) {
  const headers = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  const session = getSession();
  if (session?.token) headers.Authorization = `Bearer ${session.token}`;

  let res;
  try {
    res = await fetch(BASE + path, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new Error('Cannot reach the server. Is the API gateway running on ' + BASE + '?');
  }

  if (!res.ok) {
    let message = `Request failed (${res.status})`;
    try {
      const data = await res.json();
      if (data.message) message = data.message;
    } catch { /* body was not JSON */ }
    const error = new Error(message);
    error.status = res.status;
    throw error;
  }
  if (blob) return res.blob();
  if (res.status === 204) return null;
  return res.json();
}

export const api = {
  register: (username, email, password) =>
    send('/api/users/register', { method: 'POST', body: { username, email, password } }),
  login: (username, password) =>
    send('/api/users/login', { method: 'POST', body: { username, password } }),

  latestScore: (userId) => send(`/api/scores/${userId}/latest`),
  scoreHistory: (userId) => send(`/api/scores/${userId}/history`),
  notifications: (userId) => send(`/api/scores/${userId}/notifications`),
  markNotificationsRead: (userId) => send(`/api/scores/${userId}/notifications/read`, { method: 'PUT' }),

  submitFinancialData: (userId, payload) =>
    send('/api/data/financial', { method: 'POST', body: { source: 'MANUAL', userId, payload } }),

  requestReport: (userId, format) =>
    send(`/api/reports?userId=${userId}&format=${format}`, { method: 'POST' }),
  listReports: (userId) => send(`/api/reports?userId=${userId}`),
  downloadReport: (id) => send(`/api/reports/${id}/download`, { blob: true }),
};
