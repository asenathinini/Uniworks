import api, { qs } from './api';
import { normalizeApplication } from './applicationService';

const TYPE_LABEL = { FIXED: 'Fixed Price', HOURLY: 'Hourly' };
const UNIT_LABEL = { HOURS: 'hour', DAYS: 'day', WEEKS: 'week', MONTHS: 'month' };

/** 3 + WEEKS -> "3 weeks"; empty when the job has no duration. */
export const durationLabel = (value, unit) =>
  value && unit ? `${value} ${UNIT_LABEL[unit] || String(unit).toLowerCase()}${Number(value) === 1 ? '' : 's'}` : '';

export const timeAgo = (iso) => {
  if (!iso) return '';
  const minutes = Math.max(0, Math.floor((Date.now() - new Date(iso).getTime()) / 60000));
  if (minutes < 1) return 'Just now';
  if (minutes < 60) return `${minutes} min ago`;
  const hours = Math.floor(minutes / 60);
  if (hours < 24) return `${hours} hour${hours === 1 ? '' : 's'} ago`;
  const days = Math.floor(hours / 24);
  return `${days} day${days === 1 ? '' : 's'} ago`;
};

export const normalizeJob = (j) => ({
  id: j.jobId,
  reference: j.jobReference,
  title: j.jobTitle,
  summary: j.summary,
  description: j.description,
  responsibilities: j.responsibilities,
  durationValue: j.durationValue,
  durationUnit: j.durationUnit,
  duration: durationLabel(j.durationValue, j.durationUnit),
  budget: Number(j.budget),
  paymentType: j.paymentType,
  type: TYPE_LABEL[j.paymentType] || j.paymentType,
  workMode: j.workMode,
  location: j.location,
  deadline: j.deadline,
  status: j.status,
  clientId: j.clientId,
  clientName: j.clientName,
  client: j.companyName || j.clientName,
  categoryId: j.categoryId,
  category: j.categoryName,
  tags: (j.skills || []).map((s) => s.skillName),
  applicationCount: j.applicationCount,
  posted: timeAgo(j.createdAt),
});

/** Public job board (OPEN jobs by default). Filters: q, categoryId, workMode, status, clientId. */
export const getJobsPage = async ({ q, categoryId, workMode, status, clientId, page = 0, size = 12 } = {}) => {
  const data = await api(`/job${qs({ q, categoryId, workMode, status, clientId, page, size })}`, { auth: false });
  return { ...data, items: (data.items || []).map(normalizeJob) };
};

export const getJobs = async (filters = {}) => (await getJobsPage({ ...filters, size: filters.size || 50 })).items;

export const getJobById = async (id) => normalizeJob(await api(`/job/${id}`, { auth: false }));

/** All jobs of one client, any status. */
export const getClientJobsPage = async (clientId, { page = 0, size = 10, status } = {}) => {
  const data = await api(`/client/${clientId}/jobs${qs({ page, size, status })}`);
  return { ...data, items: (data.items || []).map(normalizeJob) };
};

export const getClientJobs = async (clientId) => (await getClientJobsPage(clientId, { size: 50 })).items;

export const createJob = async (job) => normalizeJob(await api('/job', { method: 'POST', body: job }));

export const updateJob = async (id, job) =>
  normalizeJob(await api(`/job/${id}`, { method: 'PUT', body: job }));

export const deleteJob = async (id) => api(`/job/${id}`, { method: 'DELETE' });

export const changeJobStatus = async (id, status) =>
  normalizeJob(await api(`/job/${id}/status`, { method: 'PUT', body: { status } }));

/** Applications for one job (owning client only). */
export const getJobApplications = async (jobId) =>
  (await api(`/job/${jobId}/applications`)).map(normalizeApplication);
