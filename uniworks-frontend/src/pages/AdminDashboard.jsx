import React, { useCallback, useEffect, useMemo, useState } from 'react';
import '../styles/AdminDashboard.css';
import {
  closeAdminJob, deleteAdminCategory, deleteAdminReview, deleteAdminSkill,
  getAdminCategories, getAdminDashboard, getAdminJobs, getAdminPayments,
  getAdminReviews, getAdminSkills, getAdminUsers, reactivateUser,
  saveAdminCategory, saveAdminSkill, suspendUser,
} from '../services/adminService';

const sections = [
  ['overview', 'Overview'], ['users', 'Users'], ['jobs', 'Jobs'],
  ['reviews', 'Reviews'], ['payments', 'Payments'], ['catalogue', 'Categories & Skills'],
];
const money = (value) => new Intl.NumberFormat('en-ZA', { style: 'currency', currency: 'ZAR', maximumFractionDigits: 2 }).format(Number(value || 0));
const date = (value) => value ? new Date(value).toLocaleDateString('en-ZA') : '—';
const titleCase = (value) => String(value || '').replaceAll('_', ' ').toLowerCase().replace(/\b\w/g, (m) => m.toUpperCase());

function Pager({ page, data, onChange }) {
  const totalPages = data?.totalPages || 0;
  if (totalPages <= 1) return null;
  return <div className="admin-pager"><span>Page {page + 1} of {totalPages} · {data.totalItems || 0} records</span><div><button disabled={page <= 0} onClick={() => onChange(page - 1)}>Previous</button><button disabled={page + 1 >= totalPages} onClick={() => onChange(page + 1)}>Next</button></div></div>;
}

function Empty({ children = 'No records found.' }) { return <div className="admin-empty">{children}</div>; }
function ErrorBox({ message }) { return message ? <div className="admin-error" role="alert">{message}</div> : null; }

export default function AdminDashboard() {
  const [section, setSection] = useState('overview');
  const [stats, setStats] = useState(null);
  const [users, setUsers] = useState({ items: [], totalPages: 0, totalItems: 0 });
  const [jobs, setJobs] = useState({ items: [], totalPages: 0, totalItems: 0 });
  const [payments, setPayments] = useState({ items: [], totalPages: 0, totalItems: 0 });
  const [reviews, setReviews] = useState([]);
  const [categories, setCategories] = useState([]);
  const [skills, setSkills] = useState([]);
  const [userPage, setUserPage] = useState(0);
  const [jobPage, setJobPage] = useState(0);
  const [paymentPage, setPaymentPage] = useState(0);
  const [query, setQuery] = useState('');
  const [appliedQuery, setAppliedQuery] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [catalogueType, setCatalogueType] = useState('categories');
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState({ name: '', description: '' });

  const load = useCallback(async (target = section) => {
    setLoading(true); setError(''); setNotice('');
    try {
      if (target === 'overview') setStats(await getAdminDashboard());
      if (target === 'users') setUsers(await getAdminUsers({ q: appliedQuery, page: userPage, size: 20 }));
      if (target === 'jobs') setJobs(await getAdminJobs({ page: jobPage, size: 20 }));
      if (target === 'reviews') setReviews(await getAdminReviews());
      if (target === 'payments') setPayments(await getAdminPayments({ page: paymentPage, size: 20 }));
      if (target === 'catalogue') {
        const [categoryData, skillData] = await Promise.all([getAdminCategories(), getAdminSkills()]);
        setCategories(categoryData); setSkills(skillData);
      }
    } catch (e) { setError(e.message || 'Could not load admin data.'); }
    finally { setLoading(false); }
  }, [section, appliedQuery, userPage, jobPage, paymentPage]);

  useEffect(() => { load(section); }, [load, section]);

  const perform = async (action, successMessage, reload = section) => {
    setError(''); setNotice('');
    try { await action(); setNotice(successMessage); await load(reload); }
    catch (e) { setError(e.message || 'The action could not be completed.'); }
  };

  const statsCards = useMemo(() => stats ? [
    ['Total users', stats.totalUsers], ['Students', stats.students], ['Clients', stats.clients],
    ['Suspended users', stats.suspendedUsers], ['Total jobs', stats.totalJobs], ['Open jobs', stats.openJobs],
    ['In progress', stats.inProgressJobs], ['Completed jobs', stats.completedJobs], ['Cancelled jobs', stats.cancelledJobs],
    ['Paid payments', stats.paidPayments], ['Pending payments', stats.pendingPayments], ['Revenue', money(stats.revenue)],
  ] : [], [stats]);

  const startEdit = (item, type) => { setEditing({ id: item?.categoryId ?? item?.skillId ?? null, type }); setForm({ name: item?.categoryName ?? item?.skillName ?? '', description: item?.description || '' }); };
  const saveCatalogueItem = async (event) => {
    event.preventDefault();
    if (!form.name.trim()) { setError('Enter a name first.'); return; }
    const isCategory = catalogueType === 'categories';
    await perform(() => isCategory ? saveAdminCategory(editing?.type === 'categories' ? editing.id : null, { name: form.name.trim(), description: form.description.trim() }) : saveAdminSkill(editing?.type === 'skills' ? editing.id : null, { name: form.name.trim(), description: form.description.trim() }), `${isCategory ? 'Category' : 'Skill'} saved successfully.`, 'catalogue');
    setEditing(null); setForm({ name: '', description: '' });
  };

  return <div className="admin-page">
    <div className="admin-heading"><div><span className="admin-eyebrow">UNIWORKS CONTROL CENTRE</span><h1>Admin dashboard</h1><p>Monitor activity and manage the student freelance marketplace.</p></div><button className="admin-refresh" onClick={() => load()} disabled={loading}>{loading ? 'Refreshing…' : '↻ Refresh data'}</button></div>
    <ErrorBox message={error}/><div className="admin-notice" aria-live="polite">{notice}</div>
    <div className="admin-layout">
      <aside className="admin-sidebar" aria-label="Admin sections">{sections.map(([id, label]) => <button key={id} className={section === id ? 'selected' : ''} onClick={() => { setSection(id); setError(''); setNotice(''); }}>{label}</button>)}</aside>
      <section className="admin-content">
        {loading && <div className="admin-loading">Loading data…</div>}
        {section === 'overview' && <>
          <div className="admin-section-title"><div><h2>Platform overview</h2><p>Live figures returned by your backend.</p></div></div>
          {statsCards.length ? <div className="admin-stat-grid">{statsCards.map(([label, value]) => <article className="admin-stat-card" key={label}><span>{label}</span><strong>{value ?? 0}</strong></article>)}</div> : !loading && <Empty>Statistics are not available yet.</Empty>}
        </>}
        {section === 'users' && <>
          <div className="admin-section-title"><div><h2>User management</h2><p>Suspend or reactivate non-admin accounts.</p></div></div>
          <form className="admin-search" onSubmit={(e) => { e.preventDefault(); setUserPage(0); setAppliedQuery(query.trim()); }}><input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Search by name or email" aria-label="Search users"/><button type="submit">Search</button>{appliedQuery && <button type="button" className="admin-secondary" onClick={() => { setQuery(''); setAppliedQuery(''); setUserPage(0); }}>Clear</button>}</form>
          <div className="admin-table-wrap"><table><thead><tr><th>User</th><th>Role</th><th>Joined</th><th>Status</th><th>Action</th></tr></thead><tbody>{users.items.map((u) => <tr key={u.id}><td><strong>{u.fullName}</strong><small>{u.email}</small></td><td>{titleCase(u.role)}</td><td>{date(u.createdAt)}</td><td><span className={`admin-badge ${u.suspended ? 'danger' : 'good'}`}>{u.suspended ? 'Suspended' : 'Active'}</span></td><td>{u.role === 'ADMIN' ? <span className="admin-muted">Protected</span> : u.suspended ? <button className="admin-action" onClick={() => perform(() => reactivateUser(u.id), 'User reactivated.', 'users')}>Reactivate</button> : <button className="admin-action danger" onClick={() => window.confirm(`Suspend ${u.fullName}?`) && perform(() => suspendUser(u.id), 'User suspended.', 'users')}>Suspend</button>}</td></tr>)}</tbody></table>{!loading && !users.items.length && <Empty>No users match this search.</Empty>}</div><Pager page={userPage} data={users} onChange={setUserPage}/>
        </>}
        {section === 'jobs' && <>
          <div className="admin-section-title"><div><h2>Job moderation</h2><p>Close jobs that should no longer receive activity.</p></div></div>
          <div className="admin-table-wrap"><table><thead><tr><th>Job</th><th>Client</th><th>Budget</th><th>Status</th><th>Posted</th><th>Action</th></tr></thead><tbody>{jobs.items.map((j) => <tr key={j.jobId}><td><strong>{j.title}</strong><small>Job #{j.jobId}</small></td><td>{j.client}</td><td>{money(j.budget)}</td><td><span className="admin-badge">{titleCase(j.status)}</span></td><td>{date(j.createdAt)}</td><td>{['CLOSED', 'CANCELLED', 'COMPLETED'].includes(j.status) ? <span className="admin-muted">No action</span> : <button className="admin-action danger" onClick={() => window.confirm(`Close “${j.title}”?`) && perform(() => closeAdminJob(j.jobId), 'Job closed.', 'jobs')}>Close job</button>}</td></tr>)}</tbody></table>{!loading && !jobs.items.length && <Empty>No jobs found.</Empty>}</div><Pager page={jobPage} data={jobs} onChange={setJobPage}/>
        </>}
        {section === 'reviews' && <>
          <div className="admin-section-title"><div><h2>Review moderation</h2><p>Review the latest 100 reviews and remove inappropriate content.</p></div></div>
          <div className="admin-review-list">{reviews.map((r) => <article className="admin-review" key={r.reviewId}><div className="admin-review-top"><div><strong>{r.reviewer}</strong><span className="admin-stars">{'★'.repeat(Math.max(0, Math.min(5, Number(r.rating) || 0)))}{'☆'.repeat(5 - Math.max(0, Math.min(5, Number(r.rating) || 0)))}</span></div><small>{date(r.createdAt)}</small></div><p>{r.comment || 'No written comment.'}</p><button className="admin-action danger" onClick={() => window.confirm('Delete this review? This cannot be undone.') && perform(() => deleteAdminReview(r.reviewId), 'Review deleted.', 'reviews')}>Delete review</button></article>)}{!loading && !reviews.length && <Empty>No reviews found.</Empty>}</div>
        </>}
        {section === 'payments' && <>
          <div className="admin-section-title"><div><h2>Payments</h2><p>View payment records and their current statuses.</p></div></div>
          <div className="admin-table-wrap"><table><thead><tr><th>Reference</th><th>Assignment</th><th>Purpose</th><th>Amount</th><th>Status</th><th>Created</th><th>Paid</th></tr></thead><tbody>{payments.items.map((p) => <tr key={p.paymentId}><td><strong>{p.reference}</strong></td><td>{p.assignmentId ? `#${p.assignmentId}` : '—'}</td><td>{titleCase(p.purpose)}</td><td>{money(p.amount)}</td><td><span className={`admin-badge ${p.status === 'PAID' ? 'good' : p.status === 'PENDING' ? 'warning' : ''}`}>{titleCase(p.status)}</span></td><td>{date(p.createdAt)}</td><td>{date(p.paidAt)}</td></tr>)}</tbody></table>{!loading && !payments.items.length && <Empty>No payment records found.</Empty>}</div><Pager page={paymentPage} data={payments} onChange={setPaymentPage}/>
        </>}
        {section === 'catalogue' && <>
          <div className="admin-section-title"><div><h2>Categories & skills</h2><p>Add, rename or remove catalogue items. Removing an item in use may be rejected by the backend.</p></div></div>
          <div className="admin-catalogue-tabs"><button className={catalogueType === 'categories' ? 'active' : ''} onClick={() => { setCatalogueType('categories'); setEditing(null); setForm({ name: '', description: '' }); }}>Categories ({categories.length})</button><button className={catalogueType === 'skills' ? 'active' : ''} onClick={() => { setCatalogueType('skills'); setEditing(null); setForm({ name: '', description: '' }); }}>Skills ({skills.length})</button></div>
          <form className="admin-catalogue-form" onSubmit={saveCatalogueItem}><h3>{editing && editing.type === catalogueType ? 'Edit item' : `Add ${catalogueType === 'categories' ? 'category' : 'skill'}`}</h3><label>Name<input value={form.name} maxLength={100} onChange={(e) => setForm({ ...form, name: e.target.value })} required/></label><label>Description (optional)<textarea value={form.description} maxLength={500} rows={3} onChange={(e) => setForm({ ...form, description: e.target.value })}/></label><div className="admin-form-actions"><button type="submit" disabled={loading}>{editing && editing.type === catalogueType ? 'Save changes' : 'Add item'}</button>{editing && <button type="button" className="admin-secondary" onClick={() => { setEditing(null); setForm({ name: '', description: '' }); }}>Cancel edit</button>}</div></form>
          <div className="admin-catalogue-list">{(catalogueType === 'categories' ? categories : skills).map((item) => { const id = catalogueType === 'categories' ? item.categoryId : item.skillId; const name = catalogueType === 'categories' ? item.categoryName : item.skillName; return <article key={id}><div><strong>{name}</strong><p>{item.description || 'No description provided.'}</p></div><div className="admin-catalogue-actions"><button className="admin-action" onClick={() => startEdit(item, catalogueType)}>Edit</button><button className="admin-action danger" onClick={() => window.confirm(`Delete “${name}”?`) && perform(() => catalogueType === 'categories' ? deleteAdminCategory(id) : deleteAdminSkill(id), 'Item deleted.', 'catalogue')}>Delete</button></div></article>; })}{!loading && !(catalogueType === 'categories' ? categories : skills).length && <Empty>No items in this catalogue.</Empty>}</div>
        </>}
      </section>
    </div>
  </div>;
}
