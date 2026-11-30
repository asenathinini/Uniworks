import api from './api';

export const normalizeReview = (r) => ({
  id: r.reviewId,
  assignmentId: r.assignmentId,
  reviewerId: r.reviewerId,
  reviewerName: r.reviewerName,
  rating: r.rating,
  comment: r.comment,
  createdAt: r.createdAt,
});

/** Either party can review the other once, after the assignment is COMPLETED. */
export const createReview = async ({ assignmentId, rating, comment }) =>
  normalizeReview(await api('/review', { method: 'POST', body: { assignmentId, rating, comment } }));

/** Reviews received by a student or client. */
export const getReviewsFor = async (role, id) =>
  (await api(`/${role === 'CLIENT' ? 'client' : 'student'}/${id}/reviews`)).map(normalizeReview);
