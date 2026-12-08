import axios from 'axios';

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
export const TOKEN_STORAGE_KEY = 'academic_erp_jwt';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: { 'Content-Type': 'application/json' }
});

apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_STORAGE_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      const path = window.location.pathname;
      if (path !== '/login' && path !== '/oauth2/callback') {
        localStorage.removeItem(TOKEN_STORAGE_KEY);
        window.location.href = '/login?error=Session+expired.+Please+sign+in+again.';
      }
    }
    return Promise.reject(error);
  }
);

export const getGoogleLoginUrl = () => `${API_BASE_URL}/oauth2/authorization/google`;

export const getCurrentUser = async () => (await apiClient.get('/api/auth/me')).data;

export const getOAuthConfigStatus = async () => (await apiClient.get('/api/auth/config-status')).data;

export const logoutUser = async () => (await apiClient.post('/api/auth/logout')).data;

export const getAllCourses = async () => (await apiClient.get('/api/courses')).data;

export const getAllSpecialisations = async () => (await apiClient.get('/api/specialisations')).data;

export const createCourse = async (payload) => (await apiClient.post('/api/courses', payload)).data;

export const deleteCourse = async (courseId) =>
  (await apiClient.delete(`/api/courses/${courseId}`)).data;

export default apiClient;
