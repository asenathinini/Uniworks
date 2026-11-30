import React from 'react';
import { imgUrl } from '../../services/api';
import '../../styles/ProfileCircle.css';

export default function ProfileCircle({ user, onClick }) {
  const imageUrl = imgUrl(user?.avatar || user?.profileImage);
  const name = user?.name || 'User';

  return (
    <div
      className="profile-avatar-circle"
      onClick={onClick}
      title="Edit profile"
      role="button"
      tabIndex={0}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault();
          onClick?.();
        }
      }}
    >
      {imageUrl ? (
        <img src={imageUrl} alt={name} />
      ) : (
        <span>{name.charAt(0).toUpperCase()}</span>
      )}
    </div>
  );
}
