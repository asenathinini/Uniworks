import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { createJob } from '../../services/jobService';
import { getCategories } from '../../services/categoryService';
import { resolveSkillIds } from '../../services/skillService';
import '../../styles/JobForms.css';

const today = () => new Date().toISOString().slice(0, 10);

export default function PostJob() {
  const navigate = useNavigate();
  const [categories, setCategories] = useState([]);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [form, setForm] = useState({
    title: '',
    categoryId: '',
    budget: '',
    paymentType: 'FIXED',
    workMode: 'REMOTE',
    location: '',
    deadline: '',
    summary: '',
    description: '',
    responsibilities: '',
    durationValue: '',
    durationUnit: 'WEEKS',
    tags: '',
  });

  useEffect(() => {
    getCategories()
      .then((list) => {
        setCategories(list);
        if (list.length) setForm((f) => ({ ...f, categoryId: String(list[0].id) }));
      })
      .catch((e) => setError(e.message));
  }, []);

  const set = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    if (!form.categoryId) {
      setError('Please choose a category.');
      return;
    }
    setBusy(true);
    try {
      const skillIds = await resolveSkillIds(form.tags.split(','));
      await createJob({
        categoryId: Number(form.categoryId),
        jobTitle: form.title.trim(),
        summary: form.summary.trim() || undefined,
        description: form.description.trim(),
        responsibilities: form.responsibilities.trim() || undefined,
        durationValue: form.durationValue ? Number(form.durationValue) : undefined,
        durationUnit: form.durationValue ? form.durationUnit : undefined,
        budget: Number(form.budget),
        paymentType: form.paymentType,
        workMode: form.workMode,
        location: form.location.trim() || undefined,
        deadline: form.deadline,
        skillIds,
      });
      navigate('/client-dashboard');
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="pj-page">
      <div className="pj-card">
        <button type="button" className="jf-btn jf-btn-text pj-back" onClick={() => navigate(-1)}>← Back</button>
        <span className="pj-eyebrow">New listing</span>
        <h1>Post a new job</h1>
        <p className="pj-lead">Tell student freelancers what you need and what the project pays.</p>
        {error && <div className="jf-error" style={{ marginBottom: 22 }}>{error}</div>}

        <form className="jf-form" onSubmit={submit}>
          {/* ---------- 1. Basics ---------- */}
          <div className="jf-section">
            <div className="jf-section-head">
              <h2><span className="jf-section-num">1</span>The basics</h2>
            </div>
            <label>
              Job Title
              <input required maxLength="150" value={form.title} onChange={set('title')} placeholder="e.g. Build a React landing page" />
            </label>
            <div className="jf-grid">
              <label>
                Category
                <select required value={form.categoryId} onChange={set('categoryId')}>
                  {!categories.length && <option value="">No categories available</option>}
                  {categories.map((c) => (
                    <option key={c.id} value={c.id}>{c.name}</option>
                  ))}
                </select>
              </label>
              <label>
                Application Deadline
                <input required type="date" min={today()} value={form.deadline} onChange={set('deadline')} />
              </label>
            </div>
          </div>

          {/* ---------- 2. Pay and logistics ---------- */}
          <div className="jf-section">
            <div className="jf-section-head">
              <h2><span className="jf-section-num">2</span>Pay and logistics</h2>
            </div>
            <div className="jf-grid">
              <label>
                Budget (R)
                <input required type="number" min="1" step="0.01" value={form.budget} onChange={set('budget')} />
              </label>
              <label>
                Payment Type
                <select value={form.paymentType} onChange={set('paymentType')}>
                  <option value="FIXED">Fixed Price</option>
                  <option value="HOURLY">Hourly</option>
                </select>
              </label>
              <label>
                Work Mode
                <select value={form.workMode} onChange={set('workMode')}>
                  <option value="REMOTE">Remote</option>
                  <option value="PHYSICAL">In person</option>
                </select>
              </label>
              <label>
                Location (optional)
                <input maxLength="150" value={form.location} onChange={set('location')} placeholder="e.g. Cape Town" />
              </label>
              <label>
                Project Duration (optional)
                <input type="number" min="1" step="1" value={form.durationValue} onChange={set('durationValue')} placeholder="e.g. 3" />
              </label>
              <label>
                Duration Unit
                <select value={form.durationUnit} onChange={set('durationUnit')} disabled={!form.durationValue}>
                  <option value="HOURS">Hours</option>
                  <option value="DAYS">Days</option>
                  <option value="WEEKS">Weeks</option>
                  <option value="MONTHS">Months</option>
                </select>
              </label>
            </div>
          </div>

          {/* ---------- 3. Details ---------- */}
          <div className="jf-section">
            <div className="jf-section-head">
              <h2><span className="jf-section-num">3</span>Project details</h2>
            </div>
            <label>
              Short Summary (optional)
              <input maxLength="500" value={form.summary} onChange={set('summary')} placeholder="One line shown on the job card" />
            </label>
            <label>
              Description
              <textarea required rows="6" value={form.description} onChange={set('description')} placeholder="Describe the work, deliverables and expectations…" />
            </label>
            <label>
              Responsibilities (optional)
              <textarea rows="4" value={form.responsibilities} onChange={set('responsibilities')} placeholder="What will the student be expected to do and deliver?" />
              <small>For example: audit the current pages, fix mobile layouts and document your changes.</small>
            </label>
          </div>

          {/* ---------- 4. Skills ---------- */}
          <div className="jf-section">
            <div className="jf-section-head">
              <h2><span className="jf-section-num">4</span>Skills needed</h2>
            </div>
            <label>
              Skills / Tags
              <input value={form.tags} onChange={set('tags')} placeholder="React, CSS, Figma" />
              <small>Separate skills with commas. New skills are added automatically.</small>
            </label>
          </div>

          <div className="jf-actions">
            <button type="button" className="jf-btn jf-btn-text" onClick={() => navigate(-1)}>Cancel</button>
            <button className="jf-btn jf-btn-gold" type="submit" disabled={busy}>{busy ? 'Publishing…' : 'Publish Job'}</button>
          </div>
        </form>
      </div>
    </div>
  );
}
