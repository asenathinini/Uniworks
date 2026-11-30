import api, { qs } from './api';

export const getAdminDashboard = () => api('/admin/dashboard');
export const getAdminUsers = ({ q = '', page = 0, size = 20 } = {}) => api(`/admin/users${qs({ q, page, size })}`);
export const suspendUser = (id) => api(`/admin/users/${id}/suspend`, { method: 'PUT' });
export const reactivateUser = (id) => api(`/admin/users/${id}/reactivate`, { method: 'PUT' });
export const getAdminJobs = ({ page = 0, size = 20 } = {}) => api(`/admin/jobs${qs({ page, size })}`);
export const closeAdminJob = (id) => api(`/admin/jobs/${id}/close`, { method: 'PUT' });
export const getAdminReviews = () => api('/admin/reviews');
export const deleteAdminReview = (id) => api(`/admin/reviews/${id}`, { method: 'DELETE' });
export const getAdminPayments = ({ page = 0, size = 20 } = {}) => api(`/admin/payments${qs({ page, size })}`);
export const getAdminCategories = () => api('/category');
export const saveAdminCategory = (id, payload) => api(id ? `/category/${id}` : '/category', { method: id ? 'PUT' : 'POST', body: payload });
export const deleteAdminCategory = (id) => api(`/category/${id}`, { method: 'DELETE' });
export const getAdminSkills = () => api('/skill');
export const saveAdminSkill = (id, payload) => api(id ? `/skill/${id}` : '/skill', { method: id ? 'PUT' : 'POST', body: payload });
export const deleteAdminSkill = (id) => api(`/skill/${id}`, { method: 'DELETE' });
