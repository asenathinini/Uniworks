import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getMyApplications, withdrawApplication } from '../../services/applicationService';
import { cancelAssignment } from '../../services/assignmentService';
import { useAuth } from '../context/AuthContext';
import ReviewForm from '../shared/ReviewForm';
import useAssignments from '../shared/useAssignments';
import '../../styles/ClientDashboard.css';
import '../../styles/Extras.css';
import '../../styles/PageDesign.css';
import '../../styles/Home.css';

const statusClass = (s) => `status ${String(s).toLowerCase()}`;

export default function StudentDashboard() {
  const { currentUser } = useAuth();
  const [apps, setApps] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const [reviewing, setReviewing] = useState(null);
  const { assignments, reviewed, reload: reloadAssignments } = useAssignments(currentUser.id);

  const load = useCallback(async () => {
    try {
      setApps(await getMyApplications());
      await reloadAssignments();
      setError('');
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, [reloadAssignments]);

  useEffect(() => {
    load();
  }, [load]);

  const run = async (action) => {
    setError('');
    try {
      await action();
      await load();
    } catch (e) {
      setError(e.message);
    }
  };

  if (loading) return <div className="page-loading">Loading your dashboard…</div>;

  return (
    <main className="home-container uw-dashboard-page">
      <section className="uw-page-hero">
        <div className="uw-page-hero-inner">
          <span className="hero-badge">✦ STUDENT AREA</span>
          <div className="dashboard-head">
        <div>
          <h1>Welcome, <span>{currentUser.name}</span></h1>
          <p>Track your applications and the work you have been hired for.</p>
        </div>
        <Link className="btn-black" to="/jobs">Browse Jobs</Link>
          </div>
          <p className="uw-hero-subtitle">Track your applications and the work you have been hired for.</p>
        </div>
      </section>

      {error && <div className="auth-error uw-content-width">{error}</div>}

      <div className="stats-grid uw-content-width">
        <div><strong>{apps.length}</strong><span>Applications</span></div>
        <div><strong>{assignments.filter((a) => a.status === 'IN_PROGRESS').length}</strong><span>Work In Progress</span></div>
        <div><strong>{assignments.filter((a) => a.status === 'COMPLETED').length}</strong><span>Completed</span></div>
      </div>

      <section className="dashboard-section uw-content-width">
        <h2>My Applications</h2>
        {apps.map((a) => (
          <div className="application-row" key={a.id}>
            <div>
              <h3>{a.jobTitle}</h3>
              <p>{a.clientName} · you proposed R {a.proposedRate.toLocaleString()}</p>
              <small>{a.coverLetter}</small>
              {a.status === 'ACCEPTED' && <small className="application-status-note">You've been selected. The client must pay the acceptance fee before work can start.</small>}
            </div>
            <div className="application-actions">
              <span className={statusClass(a.status)}>{a.status}</span>
              {a.status === 'PENDING' && (
                <button className="btn-outline-small" onClick={() => run(() => withdrawApplication(a.id))}>Withdraw</button>
              )}
            </div>
          </div>
        ))}
        {!apps.length && <div className="empty-state">You have not applied for any jobs yet.</div>}
      </section>

      <section className="dashboard-section uw-content-width">
        <h2>My Work</h2>
        {assignments.map((a) => (
          <div key={a.id}>
            <div className="application-row">
              <div>
                <h3>{a.jobTitle}</h3>
                <p>
                  <Link to={`/profile/${a.clientId}`}>{a.clientName}</Link> · agreed R {a.agreedRate.toLocaleString()}
                </p>
              </div>
              <div className="application-actions">
                <span className={statusClass(a.status)}>{a.status.replace('_', ' ')}</span>
                {(a.status === 'PENDING_PAYMENT' || a.status === 'IN_PROGRESS') && (
                  <button className="btn-outline-small" onClick={() => run(() => cancelAssignment(a.id))}>Cancel</button>
                )}
                {a.status === 'AWAITING_COMPLETION_PAYMENT' && (
                  <small className="application-status-note">The client marked this work as done. Completion payment is pending.</small>
                )}
                {a.status === 'COMPLETED' && reviewed.has(a.id) && <span className="status accepted">Reviewed ✓</span>}
                {a.status === 'COMPLETED' && !reviewed.has(a.id) && (
                  <button className="btn-black-small" onClick={() => setReviewing(reviewing === a.id ? null : a.id)}>Review client</button>
                )}
              </div>
            </div>
            {reviewing === a.id && (
              <ReviewForm
                assignmentId={a.id}
                onCancel={() => setReviewing(null)}
                onDone={() => {
                  setReviewing(null);
                  load();
                }}
              />
            )}
          </div>
        ))}
        {!assignments.length && <div className="empty-state">When a client accepts your application it appears here.</div>}
      </section>
    </main>
  );
}