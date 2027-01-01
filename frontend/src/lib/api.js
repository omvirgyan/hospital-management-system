const API_ROOT = import.meta.env.VITE_API_BASE_URL || '';
let accessToken = null;
let refreshPromise = null;

export class ApiError extends Error {
  constructor(message, status, payload) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.payload = payload;
  }
}

export function getRefreshToken() {
  return sessionStorage.getItem('astercare.refresh');
}

export function storeTokens(tokens) {
  accessToken = tokens?.accessToken || null;
  if (tokens?.refreshToken) sessionStorage.setItem('astercare.refresh', tokens.refreshToken);
  if (tokens?.accessToken) sessionStorage.setItem('astercare.access', tokens.accessToken);
}

export function clearTokens() {
  accessToken = null;
  sessionStorage.removeItem('astercare.access');
  sessionStorage.removeItem('astercare.refresh');
}

function currentAccessToken() {
  accessToken ||= sessionStorage.getItem('astercare.access');
  return accessToken;
}

async function refreshSession() {
  const refreshToken = getRefreshToken();
  if (!refreshToken) throw new ApiError('Your session has ended. Please sign in again.', 401);
  if (!refreshPromise) {
    refreshPromise = fetch(`${API_ROOT}/api/v1/auth/refresh`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
      body: JSON.stringify({ refreshToken }),
    }).then(async (response) => {
      const body = response.status === 204 ? null : await response.json().catch(() => null);
      if (!response.ok) throw new ApiError(body?.message || 'Your session has ended. Please sign in again.', response.status, body);
      storeTokens(body);
      return body;
    }).finally(() => { refreshPromise = null; });
  }
  return refreshPromise;
}

async function request(path, options = {}, retry = true) {
  const headers = new Headers(options.headers || {});
  headers.set('Accept', 'application/json');
  if (!(options.body instanceof FormData) && options.body !== undefined) headers.set('Content-Type', 'application/json');
  const token = currentAccessToken();
  if (token) headers.set('Authorization', `Bearer ${token}`);
  let response;
  try {
    response = await fetch(`${API_ROOT}${path}`, { ...options, headers });
  } catch {
    throw new ApiError('Can’t reach the hospital server. Check that the backend is running on port 8080.', 0);
  }
  if (response.status === 401 && retry && !path.endsWith('/auth/login') && !path.endsWith('/auth/refresh')) {
    try {
      await refreshSession();
      return request(path, options, false);
    } catch (error) {
      clearTokens();
      throw error;
    }
  }
  const contentType = response.headers.get('content-type') || '';
  const body = response.status === 204 ? null : contentType.includes('application/json')
    ? await response.json().catch(() => null)
    : await response.blob();
  if (!response.ok) {
    const detail = body?.details && typeof body.details === 'object' ? Object.values(body.details).join(' ') : '';
    const unavailable = response.status === 500 && body instanceof Blob && body.size === 0 && path.startsWith('/api/');
    const message = unavailable ? 'Cannot reach the hospital API. Start the Spring Boot backend on port 8080 and try again.' : body?.message || body?.error || `Request failed (${response.status})`;
    throw new ApiError([message, detail].filter(Boolean).join(': '), response.status, body);
  }
  return body;
}

const json = (method, data) => ({ method, ...(data === undefined ? {} : { body: JSON.stringify(data) }) });

export const api = {
  get: (path) => request(path),
  post: (path, data) => request(path, data instanceof FormData ? { method: 'POST', body: data } : json('POST', data)),
  put: (path, data) => request(path, json('PUT', data)),
  patch: (path, data) => request(path, data === undefined ? { method: 'PATCH' } : json('PATCH', data)),
  delete: (path) => request(path, { method: 'DELETE' }),
  download: (path) => request(path),
  login: (data) => request('/api/v1/auth/login', json('POST', data), false),
  register: (data) => request('/api/v1/auth/register', json('POST', data), false),
  me: () => request('/api/v1/auth/me'),
  refresh: refreshSession,
};

export const query = (values = {}) => {
  const params = new URLSearchParams();
  Object.entries(values).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') params.set(key, String(value));
  });
  const encoded = params.toString();
  return encoded ? `?${encoded}` : '';
};
