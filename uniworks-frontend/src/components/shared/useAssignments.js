import { useCallback, useState } from 'react';
import { getAssignmentReviews, getMyAssignments } from '../../services/assignmentService';

/**
 * Loads the logged-in user's assignments and which COMPLETED ones they have already reviewed.
 * Shared by the client and student dashboards. Call reload() yourself (it throws on API errors).
 */
export default function useAssignments(userId) {
  const [assignments, setAssignments] = useState([]);
  const [reviewed, setReviewed] = useState(new Set());

  const reload = useCallback(async () => {
    const list = await getMyAssignments();
    const done = list.filter((a) => a.status === 'COMPLETED');
    const flags = await Promise.all(
      done.map(async (a) => {
        const reviews = await getAssignmentReviews(a.id);
        return [a.id, reviews.some((r) => String(r.reviewerId) === String(userId))];
      })
    );
    setAssignments(list);
    setReviewed(new Set(flags.filter(([, mine]) => mine).map(([id]) => id)));
    return list;
  }, [userId]);

  return { assignments, reviewed, reload };
}