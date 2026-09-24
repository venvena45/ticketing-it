import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:3000/api'
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Response interceptor to unwrap data if response has standard success/data envelope
api.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      if (!window.location.pathname.includes('/login')) {
        localStorage.removeItem('token');
        localStorage.removeItem('medit_admin_user');
      }
    }
    return Promise.reject(error);
  }
);

// Auth
export const login = (email, password) => api.post('/auth/login', { email, password });
export const getMe = () => api.get('/auth/me');
export const updateProfile = (data) => api.put('/auth/profile', data);
export const changePassword = (data) => api.put('/auth/change-password', data);

// Dashboard
export const getDashboard = () => api.get('/dashboard');

// Tickets
export const getTickets = (params) => api.get('/tickets', { params });
export const getTicket = (id) => api.get(`/tickets/${id}`);
export const createTicket = (data) => api.post('/tickets', data);
export const updateTicket = (id, data) => api.patch(`/tickets/${id}`, data);
export const deleteTicket = (id) => api.delete(`/tickets/${id}`);
export const addComment = (ticketId, body) => api.post(`/tickets/${ticketId}/comments`, { body });
export const getComments = (ticketId) => api.get(`/tickets/${ticketId}/comments`);
export const uploadAttachment = (ticketId, file) => {
  const formData = new FormData();
  formData.append('file', file);
  return api.post(`/tickets/${ticketId}/attachments`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  });
};

// Users
export const getUsers = (role) => api.get('/users', { params: { role } });
export const getTechnicians = () => api.get('/users', { params: { role: 'TECHNICIAN' } });
export const createUser = (data) => api.post('/users', data);
export const updateUser = (id, data) => api.patch(`/users/${id}`, data);
export const deleteUser = (id) => api.delete(`/users/${id}`);
export const resetUserPassword = (id) => api.post(`/users/${id}/reset-password`);

// Master Data
export const getDepartments = () => api.get('/master/departments');
export const createDepartment = (data) => api.post('/master/departments', data);
export const deleteDepartment = (id) => api.delete(`/master/departments/${id}`);
export const getCategories = () => api.get('/master/categories');
export const createCategory = (data) => api.post('/master/categories', data);
export const deleteCategory = (id) => api.delete(`/master/categories/${id}`);

// Settings
export const getSettings = () => api.get('/settings');
export const updateSettings = (data) => api.put('/settings', data);

// Notifications & Activity
export const getNotifications = () => api.get('/notifications');
export const markNotificationRead = (id) => api.patch(`/notifications/${id}/read`);
export const markAllNotificationsRead = () => api.patch('/notifications/read-all');
export const getActivityLogs = () => api.get('/activity');

export default api;
