import React, { useState } from 'react';
import { createReview } from '../../services/reviewService';

/** Small inline form to review the other party of a COMPLETED assignment. */
export default function ReviewForm({ assignmentId, onDone, onCancel }) {
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      await createReview({ assignmentId, rating: Number(rating), comment: comment.trim() });
      onDone?.();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <form className="review-form" onSubmit={submit}>
      {error && <div className="auth-error">{error}</div>}
      <label>
        Rating
        <select value={rating} onChange={(e) => setRating(e.target.value)}>
          {[5, 4, 3, 2, 1].map((n) => (
            <option key={n} value={n}>{n} ★</option>
          ))}
        </select>
      </label>
      <label>
        Comment
        <textarea required rows="3" value={comment} onChange={(e) => setComment(e.target.value)} placeholder="How was the experience?" />
      </label>
      <div className="review-form-actions">
        <button type="button" className="btn-outline-small" onClick={onCancel}>Cancel</button>
        <button type="submit" className="btn-black-small" disabled={busy}>{busy ? 'Saving…' : 'Submit review'}</button>
      </div>
    </form>
  );
}
