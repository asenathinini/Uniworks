const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/uniworks').replace(/\/$/, '');
const API_ORIGIN = new URL(API_BASE_URL).origin; // http://localhost:8081
const TOKEN_KEY = 'uniworks_token';

export const imgUrl = (p) => (!p ? '' : /^https?:\/\//.test(p) ? p : `${API_ORIGIN}${p}`);
export const getToken = () => localStorage.getItem(TOKEN_KEY);
export const setToken = (token) => (token ? localStorage.setItem(TOKEN_KEY, token) : localStorage.removeItem(TOKEN_KEY));

export class ApiError extends Error {
  constructor(message, status, fieldErrors) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors || null;
  }
}

/** Builds "?a=1&b=2", skipping empty values. */
export const qs = (params = {}) => {
  const p = new URLSearchParams();
  Object.entries(params).forEach(([k, v]) => {
    if (v !== undefined && v !== null && v !== '') p.append(k, v);
  });
  const s = p.toString();
  return s ? `?${s}` : '';
};

/**
 * Calls the UniWorks backend. Sends the bearer token when logged in.
 * Throws ApiError (with .status) using the backend's `message` / `fieldErrors`.
 */
export default async function api(endpoint, { method = 'GET', body, auth = true } = {}) {
  const headers = {};
  const token = getToken();
  const isForm = body instanceof FormData;
  if (body !== undefined && !isForm) headers['Content-Type'] = 'application/json';
  if (auth && token) headers.Authorization = `Bearer ${token}`;

  let response;
  try {
    response = await fetch(`${API_BASE_URL}${endpoint}`, {
      method,
      headers,
      body: body === undefined ? undefined : isForm ? body : JSON.stringify(body),
    });
  } catch {
    throw new ApiError('Cannot reach the server. Is the backend running on port 8081?', 0);
  }

  if (response.status === 204) return null;

  const text = await response.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = text;
  }

  if (!response.ok) {
    // An expired/invalid token on a protected call: tell the app to log out.
    if (response.status === 401 && auth && token) window.dispatchEvent(new Event('uniworks:unauthorized'));
    const fields = data?.fieldErrors
      ? Object.entries(data.fieldErrors).map(([f, m]) => `${f}: ${m}`).join('; ')
      : '';
    const message = fields
      ? `${data.message}: ${fields}`
      : data?.message || (typeof data === 'string' && data) || `Request failed (${response.status})`;
    throw new ApiError(message, response.status, data?.fieldErrors);
  }
  return data;
}

