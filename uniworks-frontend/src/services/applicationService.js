import api from './api';
import { normalizeAssignment } from './assignmentService';

export const normalizeApplication = (a) => ({
  id: a.applicationId,
  jobId: a.jobId,
  jobTitle: a.jobTitle,
  clientId: a.clientId,
  clientName: a.clientName,
  studentId: a.studentId,
  studentName: a.studentName,
  coverLetter: a.coverLetter,
  proposedRate: Number(a.proposedRate),
  status: a.status,
  appliedAt: a.appliedAt,
  assignmentId: a.assignmentId,
});

/** The logged-in student's applications. */
export const getMyApplications = async () => (await api('/application/mine')).map(normalizeApplication);

export const createApplication = async ({ jobId, coverLetter, proposedRate }) =>
  normalizeApplication(await api('/application', { method: 'POST', body: { jobId, coverLetter, proposedRate: Number(proposedRate) } }));

export const withdrawApplication = async (id) => normalizeApplication(await api(`/application/${id}/withdraw`, { method: 'PUT' }));
export const rejectApplication = async (id) => normalizeApplication(await api(`/application/${id}/reject`, { method: 'PUT' }));

/** Accepting returns the new assignment (the job becomes IN_PROGRESS, other applicants are rejected). */
export const acceptApplication = async (id) => normalizeAssignment(await api(`/application/${id}/accept`, { method: 'PUT' }));
