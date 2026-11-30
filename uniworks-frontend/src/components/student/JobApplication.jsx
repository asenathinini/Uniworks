import React, { useCallback, useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { getJobsPage } from '../../services/jobService';
import { getCategories } from '../../services/categoryService';
import { createApplication, getMyApplications } from '../../services/applicationService';
import { useAuth } from '../context/AuthContext';
import '../../styles/JobForms.css';
import '../../styles/JobsBoard.css';

export default function JobApplication() {
  const { currentUser } = useAuth();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  const [jobs, setJobs] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalJobs, setTotalJobs] = useState(0);
  const pageSize = 12;
  const [categories, setCategories] = useState([]);
  const [appliedIds, setAppliedIds] = useState(new Set());
  const [query, setQuery] = useState('');
  const [search, setSearch] = useState('');
  const [categoryId, setCategoryId] = useState(searchParams.get('category') || '');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selected, setSelected] = useState(null);
  const [coverLetter, setCoverLetter] = useState('');
  const [rate, setRate] = useState('');
  const [applying, setApplying] = useState(false);

  // Wait 300ms after typing before asking the server.
  useEffect(() => {
    const t = setTimeout(() => setSearch(query), 300);
    return () => clearTimeout(t);
  }, [query]);

  useEffect(() => {
    getCategories().then(setCategories).catch(() => {});
  }, []);

  const loadJobs = useCallback(async () => {
    setLoading(true);
    try {
      const result = await getJobsPage({ q: search.trim(), categoryId, page, size: pageSize });
      setJobs(result.items);
      setTotalPages(result.totalPages || 0);
      setTotalJobs(result.totalItems || 0);
      setError('');
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, [search, categoryId, page]);

  useEffect(() => {
    loadJobs();
  }, [loadJobs]);

  useEffect(() => {
    setPage(0);
  }, [search, categoryId]);

  const loadApplied = useCallback(async () => {
    if (currentUser?.role !== 'STUDENT') {
      setAppliedIds(new Set());
      return;
    }
    try {
      setAppliedIds(new Set((await getMyApplications()).map((a) => a.jobId)));
    } catch {
      /* the job list still works without this */
    }
  }, [currentUser?.id, currentUser?.role]);

  useEffect(() => {
    loadApplied();
  }, [loadApplied]);

  const openJob = (job) => {
    setSelected(job);
    setCoverLetter('');
    setRate(String(job.budget));
    setError('');
  };

  const submitApplication = async (e) => {
    e.preventDefault();
    if (!currentUser) {
      navigate('/login');
      return;
    }
    if (currentUser.role !== 'STUDENT') {
      setError('Only student accounts can apply for jobs.');
      return;
    }
    setApplying(true);
    setError('');
    try {
      await createApplication({ jobId: selected.id, coverLetter: coverLetter.trim(), proposedRate: rate });
      await loadApplied();
      setSelected(null);
    } catch (err) {
      setError(err.message);
    } finally {
      setApplying(false);
    }
  };

  const applied = (job) => appliedIds.has(job.id);

  return (
    <div className="jb-page">
      {/* ---------- Header ---------- */}
      <section className="jb-hero">
        <div className="jb-hero-inner">
          <div>
            <span className="jb-eyebrow">UniWorks Marketplace</span>
            <h1>Find student opportunities</h1>
            <p>Browse projects posted by clients and apply for work that matches your skills.</p>
          </div>
          {currentUser?.role === 'CLIENT' && (
            <button className="jf-btn jf-btn-gold" onClick={() => navigate('/post-job')}>
              Post a Job <span aria-hidden="true">↗</span>
            </button>
          )}
        </div>
      </section>

      <div className="jb-main">
        {/* ---------- Search and filter ---------- */}
        <div className="jb-toolbar">
          <input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Search jobs…" aria-label="Search jobs" />
          <select value={categoryId} onChange={(e) => setCategoryId(e.target.value)} aria-label="Filter by category">
            <option value="">All categories</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>{c.name}</option>
            ))}
          </select>
        </div>

        {error && !selected && <div className="jf-error" style={{ marginTop: 18 }}>{error}</div>}

        <div className="jb-count">{totalJobs} {totalJobs === 1 ? 'job' : 'jobs'} found</div>

        {/* ---------- Job list ---------- */}
        {loading ? (
          <div className="jb-loading">Loading jobs…</div>
        ) : (
          <div className="jb-list">
            {jobs.map((job) => (
              <article className="jb-card" key={job.id}>
                <div className="jb-card-top">
                  <div>
                    <span className="jb-type">{job.type}{job.category ? ` · ${job.category}` : ''}</span>
                    <h2>{job.title}</h2>
                    <p className="jb-meta">{job.client} · {job.posted}{job.duration ? ` · ${job.duration}` : ''}</p>
                  </div>
                  <strong className="jb-budget">R {job.budget.toLocaleString()}</strong>
                </div>
                <p className="jb-summary">{job.summary || job.description}</p>
                <div className="jb-tags">
                  {job.tags.map((t) => (
                    <span className="jb-tag" key={t}>{t}</span>
                  ))}
                </div>
                <div className="jb-actions">
                  <button className="jf-btn jf-btn-ghost" onClick={() => openJob(job)}>View Details</button>
                  <button className="jf-btn jf-btn-dark" disabled={applied(job)} onClick={() => openJob(job)}>
                    {applied(job) ? 'Applied' : 'Apply Now'}
                  </button>
                </div>
              </article>
            ))}
            {!jobs.length && <div className="jb-empty">No open jobs match your search.</div>}
          </div>
        )}

        {/* ---------- Pagination ---------- */}
        {!loading && totalPages > 1 && (
          <div className="jb-pagination" aria-label="Job pages">
            <button className="jf-btn jf-btn-ghost" disabled={page <= 0} onClick={() => setPage((p) => Math.max(0, p - 1))}>Previous</button>
            <span>Page {page + 1} of {totalPages}</span>
            <button className="jf-btn jf-btn-ghost" disabled={page + 1 >= totalPages} onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}>Next</button>
          </div>
        )}
      </div>

      {/* ---------- Job details and apply ---------- */}
      {selected && (
        <div className="jb-backdrop" onClick={() => setSelected(null)}>
          <div className="jb-modal" role="dialog" aria-modal="true" aria-label={selected.title} onClick={(e) => e.stopPropagation()}>
            <button type="button" className="jb-close" aria-label="Close" onClick={() => setSelected(null)}>×</button>
            <span className="jb-type">{selected.type}</span>
            <h2>{selected.title}</h2>
            <p>{selected.description}</p>
            {selected.responsibilities && (
              <>
                <h3 className="jb-block-title">Responsibilities</h3>
                <p>{selected.responsibilities}</p>
              </>
            )}

            <dl className="jb-facts">
              <div className="jb-fact"><dt>Budget</dt><dd>R {selected.budget.toLocaleString()}</dd></div>
              {selected.duration && <div className="jb-fact"><dt>Duration</dt><dd>{selected.duration}</dd></div>}
              <div className="jb-fact">
                <dt>Work mode</dt>
                <dd>{selected.workMode === 'REMOTE' ? 'Remote' : 'In person'}{selected.location ? ` · ${selected.location}` : ''}</dd>
              </div>
              <div className="jb-fact"><dt>Apply by</dt><dd>{selected.deadline}</dd></div>
            </dl>

            <div className="jb-tags">
              {selected.tags.map((t) => (
                <span className="jb-tag" key={t}>{t}</span>
              ))}
            </div>

            <div className="jb-apply">
              {applied(selected) ? (
                <button className="jf-btn jf-btn-dark" disabled>Already Applied</button>
              ) : !currentUser ? (
                <button className="jf-btn jf-btn-dark" onClick={() => navigate('/login')}>Sign in to apply</button>
              ) : currentUser.role !== 'STUDENT' ? (
                <p className="jb-note">Only student accounts can apply for jobs.</p>
              ) : (
                <form className="jf-form" onSubmit={submitApplication}>
                  {error && <div className="jf-error">{error}</div>}
                  <label>
                    Cover letter
                    <textarea required rows="4" value={coverLetter} onChange={(e) => setCoverLetter(e.target.value)} placeholder="Why are you a good fit for this job?" />
                  </label>
                  <label>
                    Your proposed rate (R)
                    <input required type="number" min="1" step="0.01" value={rate} onChange={(e) => setRate(e.target.value)} />
                  </label>
                  <button className="jf-btn jf-btn-gold jf-btn-block" type="submit" disabled={applying}>{applying ? 'Submitting…' : 'Submit Application'}</button>
                </form>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}