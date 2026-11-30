import React, { useEffect, useState } from 'react';
import { getCategories } from '../../services/categoryService';
import { updateJob } from '../../services/jobService';
import { resolveSkillIds } from '../../services/skillService';
import '../../styles/JobForms.css';

const today = () => new Date().toISOString().slice(0, 10);

export default function JobEditForm({ job, onCancel, onSaved, onError }) {
  const [categories, setCategories] = useState([]);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [form, setForm] = useState({
    title: job.title || '',
    categoryId: String(job.categoryId || ''),
    budget: String(job.budget ?? ''),
    paymentType: job.paymentType || 'FIXED',
    workMode: job.workMode || 'REMOTE',
    location: job.location || '',
    deadline: job.deadline || '',
    summary: job.summary || '',
    description: job.description || '',
    responsibilities: job.responsibilities || '',
    durationValue: job.durationValue ? String(job.durationValue) : '',
    durationUnit: job.durationUnit || 'WEEKS',
    tags: (job.tags || []).join(', '),
  });

  useEffect(() => {
    getCategories().then(setCategories).catch((e) => setError(e.message));
  }, []);

  const set = (field) => (e) => setForm((current) => ({ ...current, [field]: e.target.value }));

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
      await updateJob(job.id, {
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
      onSaved();
    } catch (e) {
      setError(e.message);
      onError(e.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <form className="jf-form jf-edit" onSubmit={submit}>
      <div className="jf-edit-head">
        <div>
          <h3>Edit job post</h3>
          <p>Changes are saved to your UniWorks job listing.</p>
        </div>
        <button type="button" className="jf-btn jf-btn-text" onClick={onCancel}>Cancel</button>
      </div>

      {error && <div className="jf-error">{error}</div>}

      <label>
        Job Title
        <input required maxLength="150" value={form.title} onChange={set('title')} />
      </label>

      <div className="jf-grid">
        <label>
          Category
          <select required value={form.categoryId} onChange={set('categoryId')}>
            {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
        </label>
        <label>
          Deadline
          <input required type="date" min={today()} value={form.deadline} onChange={set('deadline')} />
        </label>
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
          Location
          <input maxLength="150" value={form.location} onChange={set('location')} />
        </label>
        <label>
          Duration
          <input type="number" min="1" step="1" value={form.durationValue} onChange={set('durationValue')} placeholder="Optional" />
        </label>
        <label>
          Duration Unit
          <select disabled={!form.durationValue} value={form.durationUnit} onChange={set('durationUnit')}>
            <option value="HOURS">Hours</option>
            <option value="DAYS">Days</option>
            <option value="WEEKS">Weeks</option>
            <option value="MONTHS">Months</option>
          </select>
        </label>
      </div>

      <label>
        Short Summary
        <input maxLength="500" value={form.summary} onChange={set('summary')} />
      </label>
      <label>
        Description
        <textarea required rows="5" value={form.description} onChange={set('description')} />
      </label>
      <label>
        Responsibilities
        <textarea rows="3" value={form.responsibilities} onChange={set('responsibilities')} />
      </label>
      <label>
        Skills / Tags
        <input value={form.tags} onChange={set('tags')} placeholder="React, CSS, Figma" />
        <small>Separate skills with commas.</small>
      </label>

      <div className="jf-actions">
        <button type="button" className="jf-btn jf-btn-ghost" onClick={onCancel}>Discard changes</button>
        <button type="submit" className="jf-btn jf-btn-gold" disabled={busy}>{busy ? 'Saving…' : 'Save Changes'}</button>
      </div>
    </form>
  );
}
