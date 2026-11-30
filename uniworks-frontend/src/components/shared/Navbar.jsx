import React from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import ProfileCircle from './ProfileCircle';
import logoMark from '../../assets/logo-mark.png';
import '../../styles/Navbar.css';

export default function Navbar() {
  const { currentUser, logout } = useAuth();
  const navigate = useNavigate();

  return (
    <header className="home-header">
      <button className="logo-container" onClick={() => navigate('/')} aria-label="UniWorks home">
        <img className="logo-img" src={logoMark} alt="" />
        <span className="logo-words">
          <span className="logo-text">UniWorks</span>
          <span className="logo-sub">Student Marketplace</span>
        </span>
      </button>

      <nav className="home-nav">
        <NavLink to="/" end className="nav-link">Home</NavLink>
        <NavLink to="/jobs" className="nav-link">Jobs</NavLink>
        <NavLink to="/categories" className="nav-link">Talent</NavLink>
        <NavLink to="/about" className="nav-link">About</NavLink>
      </nav>

      <div className="header-actions">
        {['CLIENT', 'ADMIN'].includes(currentUser?.role) && (
          <button className="btn-outline-small" onClick={() => navigate(currentUser.role === 'ADMIN' ? '/admin-dashboard' : '/client-dashboard')}>{currentUser.role === 'ADMIN' ? 'Admin' : 'Dashboard'}</button>
        )}
        {currentUser ? (
          <div className="user-profile-menu">
            <ProfileCircle user={currentUser} onClick={() => navigate(currentUser.role === 'ADMIN' ? '/admin-dashboard' : `/profile/${currentUser.id}`)} />
            <button className="btn-outline-small" onClick={() => { logout(); navigate('/'); }}>Log Out</button>
          </div>
        ) : (
          <>
            <button className="nav-signin" onClick={() => navigate('/login')}>Sign In</button>
            <button className="btn-gold nav-cta" onClick={() => navigate('/signup')}>Join Free</button>
          </>
        )}
      </div>
    </header>
  );
}
