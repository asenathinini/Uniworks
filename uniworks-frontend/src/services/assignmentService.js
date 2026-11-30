import api from './api';
import { normalizeReview } from './reviewService';

export const normalizeAssignment = (a) => ({
  id: a.assignmentId,
  applicationId: a.applicationId,
  jobId: a.jobId,
  jobTitle: a.jobTitle,
  clientId: a.clientId,
  clientName: a.clientName,
  studentId: a.studentId,
  studentName: a.studentName,
  agreedRate: Number(a.agreedRate),
  status: a.status,
  assignedAt: a.assignedAt,
  completedAt: a.completedAt,
});

/** Student: work they were hired for. Client: work they hired for. */
export const getMyAssignments = async () => (await api('/job-assignment/mine')).map(normalizeAssignment);

export const completeAssignment = async (id) => normalizeAssignment(await api(`/job-assignment/${id}/complete`, { method: 'PUT' }));
export const cancelAssignment = async (id) => normalizeAssignment(await api(`/job-assignment/${id}/cancel`, { method: 'PUT' }));

export const getAssignmentReviews = async (id) => (await api(`/job-assignment/${id}/reviews`)).map(normalizeReview);
