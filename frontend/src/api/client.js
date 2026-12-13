import axios from 'axios';

// Mọi request đi qua API Gateway (/api/**)
const api = axios.create({ baseURL: '/api' });

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401 && !err.config.url.includes('/auth/login')) {
      localStorage.clear();
      window.location.href = '/login';
    }
    return Promise.reject(err);
  }
);

export const errorMessage = (err) =>
  err?.response?.data?.message || err?.message || 'Có lỗi xảy ra';

export const authApi = {
  login: (data) => api.post('/auth/login', data).then((r) => r.data),
  register: (data) => api.post('/auth/register', data).then((r) => r.data),
  users: () => api.get('/users').then((r) => r.data),
  toggleUser: (id) => api.patch(`/users/${id}/toggle`).then((r) => r.data),
};

export const employeeApi = {
  search: (params) => api.get('/employees', { params }).then((r) => r.data),
  get: (id) => api.get(`/employees/${id}`).then((r) => r.data),
  stats: () => api.get('/employees/stats').then((r) => r.data),
  create: (data) => api.post('/employees', data).then((r) => r.data),
  update: (id, data) => api.put(`/employees/${id}`, data).then((r) => r.data),
  remove: (id) => api.delete(`/employees/${id}`),
};

export const departmentApi = {
  list: () => api.get('/departments').then((r) => r.data),
  create: (data) => api.post('/departments', data).then((r) => r.data),
  update: (id, data) => api.put(`/departments/${id}`, data).then((r) => r.data),
  remove: (id) => api.delete(`/departments/${id}`),
  positions: () => api.get('/positions').then((r) => r.data),
};

export const attendanceApi = {
  checkIn: () => api.post('/attendances/check-in').then((r) => r.data),
  checkOut: () => api.post('/attendances/check-out').then((r) => r.data),
  history: (params) => api.get('/attendances', { params }).then((r) => r.data),
};

export const leaveApi = {
  list: () => api.get('/leaves').then((r) => r.data),
  create: (data) => api.post('/leaves', data).then((r) => r.data),
  approve: (id) => api.put(`/leaves/${id}/approve`).then((r) => r.data),
  reject: (id) => api.put(`/leaves/${id}/reject`).then((r) => r.data),
  cancel: (id) => api.put(`/leaves/${id}/cancel`).then((r) => r.data),
};

export const payrollApi = {
  calculate: (month, year) => api.post('/payroll/calculate', null, { params: { month, year } }).then((r) => r.data),
  list: (month, year) => api.get('/payroll', { params: { month, year } }).then((r) => r.data),
  mine: () => api.get('/payroll/my').then((r) => r.data),
  confirm: (id) => api.put(`/payroll/${id}/confirm`).then((r) => r.data),
  paid: (id) => api.put(`/payroll/${id}/paid`).then((r) => r.data),
};

export default api;
