import React from 'react';
import { useNavigate } from 'react-router-dom';
import '../../styles/TalentCard.css';

/** One student in a grid of talent cards (Home page and Talent page). */
export default function StudentCard({ student: s }) {
  const nav = useNavigate();
  return (
    <article className="talent-card">
      <div className="card-image-wrapper">
        {s.avatar ? (
          <img src={s.avatar} alt={s.name} loading="lazy" decoding="async" />
        ) : (
          <div className="talent-initial">{s.name?.charAt(0)}</div>
        )}
        <span className="category-badge">{s.categories[0]?.categoryName || 'Student'}</span>
      </div>
      <div className="card-body">
        <div className="card-header-row">
          <h3>{s.name}</h3>
          <span className="rating-badge">{s.reviewCount > 0 ? `${s.rating} ★` : 'New'}</span>
        </div>
        <p className="card-subtitle">{s.skills[0]?.skillName || s.course}</p>
        <button className="btn-outline" onClick={() => nav(`/profile/${s.id}`)}>View Profile</button>
      </div>
    </article>
  );
}
