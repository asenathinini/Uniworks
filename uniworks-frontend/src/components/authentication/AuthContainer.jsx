import React from 'react';
import '../../styles/Auth.css';

export default function AuthContainer({ children }) {
  return (
    <main className="auth-page">
      <div className="auth-container">
        {children}
      </div>
    </main>
  );
}