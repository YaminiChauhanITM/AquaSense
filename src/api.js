import axios from 'axios';

const API_URL = `${process.env.REACT_APP_API_URL || 'http://localhost:8081'}/api`;

export const api = axios.create({
  baseURL: API_URL,
  withCredentials: true,
});

let accessToken = null;
let refreshPromise = null;

export const setAccessToken = (token) => { accessToken = token; };
export const getAccessToken = () => accessToken;

api.interceptors.request.use(async (config) => {
  config.headers = config.headers || {};
  if (accessToken) config.headers.Authorization = `Bearer ${accessToken}`;
  if (config.url === '/auth/refresh' || config.url === '/auth/logout') {
    const csrfCookie = document.cookie.split('; ').find(row => row.startsWith('XSRF-TOKEN='));
    if (csrfCookie) {
      config.headers['X-XSRF-TOKEN'] = decodeURIComponent(csrfCookie.split('=')[1]);
    } else {
      const { data } = await api.get('/auth/csrf');
      config.headers['X-XSRF-TOKEN'] = data.csrfToken;
    }
  }
  return config;
});

export const refreshOnUnauthorized = async (error) => {
  const request = error.config;
  const authRequest = request?.url?.startsWith('/auth/');

  if (error.response?.status !== 401 || !request || request._retry || authRequest) {
    return Promise.reject(error);
  }

  request._retry = true;
  if (!refreshPromise) {
    refreshPromise = api.post('/auth/refresh')
      .then(({ data }) => {
        setAccessToken(data.accessToken);
        return data.accessToken;
      })
      .catch((refreshError) => {
        setAccessToken(null);
        if (typeof window !== 'undefined') {
          window.dispatchEvent(new Event('aquasense:session-expired'));
        }
        throw refreshError;
      })
      .finally(() => {
        refreshPromise = null;
      });
  }

  try {
    const token = await refreshPromise;
    request.headers = request.headers || {};
    request.headers.Authorization = `Bearer ${token}`;
    return api(request);
  } catch (refreshError) {
    return Promise.reject(refreshError);
  }
};

api.interceptors.response.use((response) => response, refreshOnUnauthorized);

export const register = (request) => api.post('/auth/register', request);
export const login = (request) => api.post('/auth/login', request);
export const logout = () => api.post('/auth/logout');
export const refreshSession = () => api.post('/auth/refresh');
export const getCurrentUser = () => api.get('/auth/me');
export const forgotPassword = (username) => api.post('/auth/forgot-password', { username });
export const resetPassword = (token, newPassword) => api.post('/auth/reset-password', { token, newPassword });
export const getDemoAdminSetupStatus = () => api.get('/demo-admin/setup');
export const createDemoAdmin = (request) => api.post('/demo-admin/setup', request);

export const getAllUsers = () => api.get('/users');
export const createUser = (user) => api.post('/users', user);
export const getUserById = (id) => api.get(`/users/${id}`);
export const updateUser = (id, user) => api.put(`/users/${id}`, user);
export const deleteUser = (id) => api.delete(`/users/${id}`);

export const getAllComplaints = () => api.get('/complaints/getAll');
export const createComplaint = (complaint) => api.post('/complaints/add', complaint);
export const getComplaintById = (id) => api.get(`/complaints/${id}`);
export const updateComplaint = (id, complaint) => api.put(`/complaints/${id}`, complaint);
export const deleteComplaint = (id) => api.delete(`/complaints/${id}`);