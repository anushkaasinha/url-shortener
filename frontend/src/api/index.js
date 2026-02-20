import axios from 'axios';
const api = axios.create({ baseURL: '/api', headers: { 'Content-Type': 'application/json' } });
export const urlAPI = {
  create: (data) => api.post('/urls', data),
  getAll: (params) => api.get('/urls', { params }),
  getStats: (shortCode) => api.get(`/urls/${shortCode}/stats`),
  delete: (shortCode) => api.delete(`/urls/${shortCode}`),
};
export default api;
