import React, { useCallback, useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { changeJobStatus, deleteJob, getClientJobsPage, getJobApplications } from '../../services/jobService';
import { acceptApplication, rejectApplication } from '../../services/applicationService';
import { cancelAssignment, completeAssignment } from '../../services/assignmentService';
import { redirectToPayFast } from '../../services/paymentService';
import { useAuth } from '../context/AuthContext';
import ReviewForm from '../shared/ReviewForm';
import JobEditForm from './JobEditForm';
import useAssignments from '../shared/useAssignments';
import '../../styles/ClientDashboard.css';
import '../../styles/Extras.css';

const statusClass = (s) => `status ${String(s).toLowerCase()}`;

export default function ClientDashboard() {
  const { currentUser } = useAuth();
  const navigate = useNavigate();
  const [jobs, setJobs] = useState([]);
  const [jobsTotal, setJobsTotal] = useState(0);
  const [jobsPage, setJobsPage] = useState(0);
  const [jobsTotalPages, setJobsTotalPages] = useState(0);
  const jobsPageSize = 10;
  const [apps, setApps] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const [reviewing, setReviewing] = useState(null);
  const [editingJob, setEditingJob] = useState(null);
  const { assignments, reviewed, reload: reloadAssignments } = useAssignments(currentUser.id);

  const load = useCallback(async () => {
    try {
      const result = await getClientJobsPage(currentUser.id, { page: jobsPage, size: jobsPageSize });
      if (result.totalPages > 0 && jobsPage >= result.totalPages) {
        setJobsPage(result.totalPages - 1);
        return;
      }
      if (result.totalPages === 0 && jobsPage !== 0) {
        setJobsPage(0);
        return;
      }
      const jobList = result.items;
      const appLists = await Promise.all(jobList.map((j) => getJobApplications(j.id)));
      setJobs(jobList);
      setJobsTotal(result.totalItems || 0);
      setJobsTotalPages(result.totalPages || 0);
      setApps(appLists.flat());
      await reloadAssignments();
      setError('');
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, [currentUser.id, reloadAssignments, jobsPage]);

  useEffect(() => {
    load();
  }, [load]);

  // Runs an action, then refreshes everything so statuses stay in sync.
  const run = async (action) => {
    setError('');
    try {
      await action();
      await load();
    } catch (e) {
      setError(e.message);
    }
  };

  const startPayment = async (assignmentId, purpose) => {
    setError('');
    try {
      await redirectToPayFast({ assignmentId, purpose });
    } catch (e) {
      setError(e.message || 'Could not start the payment. Please try again.');
    }
  };

  const jobById = (id) => jobs.find((j) => j.id === id);

  if (loading) return <div className="page-loading">Loading your dashboard…</div>;

  return (
    <div className="dashboard-page">
      <div className="dashboard-head">
        <div>
          <span className="hero-badge">Client Area</span>
          <h1>Welcome, {currentUser.name}</h1>
          <p>Manage your job posts, review applications and track the work.</p>
        </div>
        <button className="btn-black" onClick={() => navigate('/post-job')}>+ Post a Job</button>
      </div>

      {error && <div className="auth-error">{error}</div>}

      <div className="stats-grid">
        <div><strong>{jobsTotal}</strong><span>Jobs Posted</span></div>
        <div><strong>{apps.length}</strong><span>Applications on this page</span></div>
        <div><strong>{assignments.filter((a) => a.status === 'IN_PROGRESS').length}</strong><span>Work In Progress</span></div>
      </div>

      <section className="dashboard-section">
        <h2>Your Jobs</h2>
        {jobs.map((job) => (
          <div className="dashboard-job-wrapper" key={job.id}>
          <div className="dashboard-job">
            <div>
              <h3>{job.title}</h3>
              <p>R {job.budget.toLocaleString()} · <span className={statusClass(job.status)}>{job.status.replace('_', ' ')}</span></p>
            </div>
            <div className="application-actions">
              <span>{job.applicationCount} applicant{job.applicationCount === 1 ? '' : 's'}</span>
              {job.status === 'OPEN' && (
                <>
                  <button className="btn-outline-small" onClick={() => setEditingJob(editingJob === job.id ? null : job.id)}>Edit</button>
                  <button className="btn-outline-small" onClick={() => run(() => changeJobStatus(job.id, 'CLOSED'))}>Close</button>
                </>
              )}
              {job.status === 'CLOSED' && (
                <button className="btn-outline-small" onClick={() => run(() => changeJobStatus(job.id, 'OPEN'))}>Reopen</button>
              )}
              {(job.status === 'OPEN' || job.status === 'CLOSED') && (
                <button className="btn-danger-small" onClick={() => {
                  const message = job.applicationCount > 0
                    ? 'This job has applications. It will be cancelled, not deleted. Continue?'
                    : 'Delete this job permanently? This cannot be undone.';
                  if (window.confirm(message)) run(() => job.applicationCount > 0 ? changeJobStatus(job.id, 'CANCELLED') : deleteJob(job.id));
                }}> {job.applicationCount > 0 ? 'Cancel' : 'Delete'} </button>
              )}
            </div>
          </div>
          {editingJob === job.id && job.status === 'OPEN' && (
            <JobEditForm
              job={job}
              onCancel={() => setEditingJob(null)}
              onSaved={() => { setEditingJob(null); load(); }}
              onError={(message) => setError(message)}
            />
          )}
        </div>
        ))}
        {!jobs.length && <div className="empty-state">You have not posted any jobs yet.</div>}
        {jobsTotalPages > 1 && (
          <div className="pagination-controls" aria-label="Your job pages">
            <button className="btn-outline-small" disabled={jobsPage <= 0} onClick={() => setJobsPage((p) => Math.max(0, p - 1))}>Previous</button>
            <span>Page {jobsPage + 1} of {jobsTotalPages}</span>
            <button className="btn-outline-small" disabled={jobsPage + 1 >= jobsTotalPages} onClick={() => setJobsPage((p) => Math.min(jobsTotalPages - 1, p + 1))}>Next</button>
          </div>
        )}
      </section>

      <section className="dashboard-section">
        <h2>Applications</h2>
        {apps.map((a) => {
          const job = jobById(a.jobId);
          const canDecide = a.status === 'PENDING' && job?.status === 'OPEN';
          return (
            <div className="application-row" key={a.id}>
              <div>
                <h3><Link to={`/profile/${a.studentId}`}>{a.studentName}</Link></h3>
                <p>{a.jobTitle} · proposes R {a.proposedRate.toLocaleString()}</p>
                <small>{a.coverLetter}</small>
              </div>
              <div className="application-actions">
                <span className={statusClass(a.status)}>{a.status}</span>
                {canDecide && (
                  <>
                    <button className="btn-outline-small" onClick={() => run(() => rejectApplication(a.id))}>Reject</button>
                    <button className="btn-black-small" onClick={() => run(() => acceptApplication(a.id))}>Accept</button>
                  </>
                )}
              </div>
            </div>
          );
        })}
        {!apps.length && <div className="empty-state">No applications yet.</div>}
      </section>

      <section className="dashboard-section">
        <h2>Active &amp; Past Work</h2>
        {assignments.map((a) => (
          <div key={a.id}>
            <div className="application-row">
              <div>
                <h3>{a.jobTitle}</h3>
                <p>
                  <Link to={`/profile/${a.studentId}`}>{a.studentName}</Link> · agreed R {a.agreedRate.toLocaleString()}
                </p>
              </div>
              <div className="application-actions">
                <span className={statusClass(a.status)}>{a.status.replace('_', ' ')}</span>
                {a.status === 'PENDING_PAYMENT' && (
                  <>
                    <button className="btn-outline-small" onClick={() => run(() => cancelAssignment(a.id))}>Cancel acceptance</button>
                    <button className="btn-black-small" onClick={() => startPayment(a.id, 'ACCEPTANCE_FEE')}>Pay acceptance fee</button>
                  </>
                )}
                {a.status === 'IN_PROGRESS' && (
                  <>
                    <button className="btn-outline-small" onClick={() => run(() => cancelAssignment(a.id))}>Cancel</button>
                    <button className="btn-black-small" onClick={() => run(() => completeAssignment(a.id))}>Mark as done</button>
                  </>
                )}
                {a.status === 'AWAITING_COMPLETION_PAYMENT' && (
                  <button className="btn-black-small" onClick={() => startPayment(a.id, 'COMPLETION_FEE')}>Pay completion fee</button>
                )}
                {a.status === 'COMPLETED' && reviewed.has(a.id) && <span className="status accepted">Reviewed ✓</span>}
                {a.status === 'COMPLETED' && !reviewed.has(a.id) && (
                  <button className="btn-black-small" onClick={() => setReviewing(reviewing === a.id ? null : a.id)}>Leave review</button>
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
        {!assignments.length && <div className="empty-state">Accept an application to start a piece of work.</div>}
      </section>
    </div>
  );
}
