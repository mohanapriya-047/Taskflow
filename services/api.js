import axios from 'axios';

const STORAGE_KEY = 'taskflow.session';

export const session = {
  load() {
    try { return JSON.parse(sessionStorage.getItem(STORAGE_KEY)); } catch { return null; }
  },
  save(value) {
    try { sessionStorage.setItem(STORAGE_KEY, JSON.stringify(value)); } catch { /* storage blocked */ }
  },
  clear() {
    try { sessionStorage.removeItem(STORAGE_KEY); } catch { /* storage blocked */ }
  },
};

const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api' });

api.interceptors.request.use((config) => {
  const s = session.load();
  if (s?.token) config.headers.Authorization = `Bearer ${s.token}`;
  return config;
});

// An expired or cancelled token on a protected call sends the person back to sign in.
api.interceptors.response.use(
  (r) => r,
  (error) => {
    const url = error.config?.url || '';
    if (error.response?.status === 401 && !url.startsWith('/auth/') && session.load()) {
      session.clear();
      window.location.assign('/login?expired=1');
    }
    return Promise.reject(error);
  }
);

export function errorMessage(error) {
  return error.response?.data?.message || (error.response ? 'Something went wrong' : 'Cannot reach the server. Check that the backend is running.');
}

export function fieldErrors(error) {
  return error.response?.data?.errors || {};
}

export const unwrap = (promise) => promise.then((r) => r.data.data);

export const auth = {
  register: (body) => api.post('/auth/register', body).then((r) => r.data),
  login: (body) => unwrap(api.post('/auth/login', body)),
  verifyManagerOtp: (body) => unwrap(api.post('/auth/verify-manager-otp', body)),
  forgotPassword: (body) => api.post('/auth/forgot-password', body).then((r) => r.data),
  verifyResetOtp: (body) => unwrap(api.post('/auth/verify-reset-otp', body)),
  resetPassword: (body) => api.post('/auth/reset-password', body).then((r) => r.data),
};

export const employee = {
  dashboard: () => unwrap(api.get('/employee/dashboard')),
  projects: () => unwrap(api.get('/employee/projects')),
  updateStatus: (id, status) => unwrap(api.patch(`/employee/projects/${id}/status`, { status })),
};

export const manager = {
  dashboard: () => unwrap(api.get('/manager/dashboard')),
  employees: () => unwrap(api.get('/manager/employees')),
  progress: () => unwrap(api.get('/manager/progress')),
  projects: (params) => unwrap(api.get('/manager/projects', { params })),
  project: (id) => unwrap(api.get(`/manager/projects/${id}`)),
  createProject: (body) => unwrap(api.post('/manager/projects', body)),
  updateProject: (id, body) => unwrap(api.put(`/manager/projects/${id}`, body)),
  deleteProject: (id) => api.delete(`/manager/projects/${id}`),
};
