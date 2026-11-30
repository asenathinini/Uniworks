import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import logoMark from '../../assets/logo-mark.png';
import '../../styles/Footer.css';

export default function Footer() {
  const { currentUser } = useAuth();

  return (
    <footer className="site-footer">
      <div className="footer-inner">
        <div className="footer-brand">
          <div className="footer-logo-row">
            <span className="footer-logo-badge"><img src={logoMark} alt="" /></span>
            <strong>UniWorks</strong>
          </div>
          <p>Connecting student talent with opportunities. A trusted marketplace where CPUT students showcase their skills, gain experience and earn income.</p>
        </div>

        <div className="footer-col">
          <h4>Explore</h4>
          <Link to="/jobs">Find Jobs</Link>
          <Link to="/categories">Browse Talent</Link>
          <Link to="/about">About Us</Link>
        </div>

        <div className="footer-col">
          <h4>{currentUser ? 'My Account' : 'Get Started'}</h4>
          {currentUser ? (
            <>
              <Link to={currentUser.role === 'CLIENT' ? '/client-dashboard' : '/student-dashboard'}>Dashboard</Link>
              <Link to={`/profile/${currentUser.id}`}>My Profile</Link>
            </>
          ) : (
            <>
              <Link to="/signup">Create an Account</Link>
              <Link to="/login">Sign In</Link>
            </>
          )}
        </div>

        <div className="footer-col">
          <h4>Why UniWorks</h4>
          <span>Verified CPUT students</span>
          <span>Free to join</span>
          <span>Mobile-first &amp; simple</span>
        </div>
      </div>

      <div className="footer-bottom">
        <span>© 2026 UniWorks Student Marketplace. All rights reserved.</span>
        <span>Made for students, by students · Proudly South African 🇿🇦</span>
      </div>
    </footer>
  );
}
