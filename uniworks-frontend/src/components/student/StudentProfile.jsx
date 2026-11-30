import React, { useCallback, useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { getProfile, setStudentCategories, setStudentSkills, updateClient, updateStudent, uploadProfileImage } from '../../services/userService';
import { deleteAccountRequest } from '../../services/authService';
import { imgUrl } from '../../services/api';
import { getCategories } from '../../services/categoryService';
import { getReviewsFor } from '../../services/reviewService';
import { resolveSkillIds } from '../../services/skillService';
import { useAuth } from '../context/AuthContext';
import '../../styles/StudentProfile.css';
import '../../styles/Extras.css';
import '../../styles/Home.css';
import '../../styles/PageDesign.css';

const MAX_PHOTO_BYTES = 8 * 1024 * 1024;

export default function StudentProfile() {
  const { id } = useParams();
  const { currentUser, refreshUser, logout } = useAuth();
  const navigate = useNavigate();

  const [user, setUser] = useState(null);
  const [reviews, setReviews] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(false);
  const [form, setForm] = useState({});
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [showAvatarPreview, setShowAvatarPreview] = useState(false);

  const own = !!currentUser && String(currentUser.id) === String(id);

  const load = useCallback(async () => {
    setLoading(true);

    try {
      const profile = await getProfile(id);
      setUser(profile);
      setReviews(await getReviewsFor(profile.role, profile.id));
    } catch {
      setUser(null);
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => {
    load();
  }, [load]);

  useEffect(() => {
    getCategories().then(setCategories).catch(() => {});
  }, []);

  useEffect(() => {
    setShowAvatarPreview(false);
  }, [id]);

  useEffect(() => {
    if (!showAvatarPreview) return;

    const handleEscape = (event) => {
      if (event.key === 'Escape') {
        setShowAvatarPreview(false);
      }
    };

    window.addEventListener('keydown', handleEscape);

    return () => {
      window.removeEventListener('keydown', handleEscape);
    };
  }, [showAvatarPreview]);

  const startEditing = () => {
    setForm({
      fullName: user.fullName || '',
      phone: user.phone || '',
      bio: user.bio || '',
      location: user.location || '',
      avatar: user.avatarRaw || '',
      course: user.course || '',
      institution: user.institution || '',
      company: user.company || '',
      skillsText: (user.skills || []).map((s) => s.skillName).join(', '),
      categoryIds: (user.categories || []).map((c) => c.categoryId),
    });

    setMessage('');
    setError('');
    setShowAvatarPreview(false);
    setEditing(true);
  };

  useEffect(() => {
    if (!own || !user?.needsStudyDetails || editing) return;
    setForm({
      fullName: user.fullName || '',
      phone: user.phone || '',
      bio: user.bio || '',
      location: user.location || '',
      avatar: user.avatarRaw || '',
      course: user.course || '',
      courseId: '',
      studyFieldId: '',
      residentialAreaId: '',
      streetAddress: user.streetAddress || '',
      institution: user.institution || '',
      company: user.company || '',
      skillsText: (user.skills || []).map((skill) => skill.skillName).join(', '),
      categoryIds: (user.categories || []).map((category) => category.categoryId),
    });
    setMessage('');
    setError('');
    setEditing(true);
  }, [own, user, editing]);

  const toggleCategory = (categoryId) =>
    setForm((f) => ({
      ...f,
      categoryIds: f.categoryIds.includes(categoryId)
        ? f.categoryIds.filter((c) => c !== categoryId)
        : [...f.categoryIds, categoryId],
    }));

  const save = async () => {
    setBusy(true);
    setError('');

    try {
      let updated;

      if (user.role === 'STUDENT') {
        await updateStudent(id, {
          fullName: form.fullName,
          phone: form.phone,
          bio: form.bio,
          location: form.location,
          profileImage: form.avatar,
          course: form.course,
          institution: form.institution,
        });

        const skillIds = await resolveSkillIds(form.skillsText.split(','));
        await setStudentSkills(id, skillIds);
        updated = await setStudentCategories(id, form.categoryIds);
      } else {
        updated = await updateClient(id, {
          fullName: form.fullName,
          phone: form.phone,
          bio: form.bio,
          location: form.location,
          profileImage: form.avatar,
          companyName: form.company,
        });
      }

      setUser(updated);
      setEditing(false);
      setShowAvatarPreview(false);
      setMessage('Profile updated successfully.');
      await refreshUser();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  };

  const set = (field) => (e) =>
    setForm({ ...form, [field]: e.target.value });

  const deleteAccount = async () => {
    const confirmed = window.confirm(
      'Delete your UniWorks account? You will be signed out and will no longer be able to log in. Your user record will be retained in the database, personal profile information will be anonymised, and any unfinished assignments may require administrator resolution. This action cannot be undone.'
    );

    if (!confirmed) return;

    setBusy(true);
    setError('');
    setMessage('');

    try {
      await deleteAccountRequest();
      logout();
      window.alert('Your UniWorks account has been deleted. You have been signed out.');
      navigate('/login', { replace: true });
    } catch (e) {
      setError(e.message || 'Your account could not be deleted. Please try again.');
    } finally {
      setBusy(false);
    }
  };

  const openAvatarPreview = () => {
    if (user?.avatar && !editing) {
      setShowAvatarPreview(true);
    }
  };

  const handleAvatarKeyDown = (event) => {
    if (
      user?.avatar &&
      !editing &&
      (event.key === 'Enter' || event.key === ' ')
    ) {
      event.preventDefault();
      setShowAvatarPreview(true);
    }
  };

  if (loading) return <div className="page-loading">Loading profile…</div>;
  if (!user) return <div className="page-loading">Profile not found.</div>;

  const isStudent = user.role === 'STUDENT';
  const subtitle = isStudent
    ? [user.course, user.institution].filter(Boolean).join(' · ')
    : user.company;

  return (
    <main className="home-container uw-profile-page">
      <div className="uw-profile-shell">
      <div className="uw-profile-heading">
        <span className="hero-badge">✦ UNIWORKS COMMUNITY</span>
        <h1>{own ? 'Your profile' : `${user.fullName || user.name}’s profile`}</h1>
        <p>Showcase skills, experience and the work that makes you stand out.</p>
      </div>
      <button className="btn-back" onClick={() => navigate(-1)}>
        ← Back
      </button>

      <section className="profile-card">
        <div className="profile-hero">
          <div
            className={`profile-big-avatar${
              user.avatar && !editing ? ' profile-big-avatar-clickable' : ''
            }`}
            onClick={openAvatarPreview}
            onKeyDown={handleAvatarKeyDown}
            role={user.avatar && !editing ? 'button' : undefined}
            tabIndex={user.avatar && !editing ? 0 : undefined}
            title={
              user.avatar && !editing
                ? 'View full profile picture'
                : undefined
            }
            aria-label={
              user.avatar && !editing
                ? 'View full profile picture'
                : undefined
            }
          >
            {user.avatar ? (
              <img src={user.avatar} alt={user.name} />
            ) : (
              user.name?.charAt(0)
            )}
          </div>

          <div>
            <span className="hero-badge">
              {isStudent ? 'Student Freelancer' : 'Client'}
            </span>
            <h1>{user.name}</h1>
            <p>{subtitle || 'UniWorks member'}</p>

            {user.reviewCount > 0 && (
              <span className="rating-badge">
                {user.rating} ★ ({user.reviewCount})
              </span>
            )}
          </div>

          {own && (
            <button
              className="btn-black"
              onClick={() => (editing ? setEditing(false) : startEditing())}
            >
              {editing ? 'Cancel' : 'Edit Profile'}
            </button>
          )}
        </div>

        {message && <div className="auth-success">{message}</div>}
        {error && <div className="auth-error">{error}</div>}

        {editing ? (
          <div className="profile-edit">
            <label>
              Name
              <input value={form.fullName} onChange={set('fullName')} />
            </label>

            <label>
              Phone
              <input value={form.phone} onChange={set('phone')} />
            </label>

            <label>
              Location
              <input value={form.location} onChange={set('location')} />
            </label>

            <label>
              Profile photo
              <input
                type="file"
                accept="image/jpeg,image/png"
                disabled={uploading}
                onChange={async (e) => {
                  const file = e.target.files?.[0];
                  e.target.value = '';

                  if (!file) return;

                  if (!['image/jpeg', 'image/png'].includes(file.type)) {
                    setError('Only JPEG or PNG photos are allowed.');
                    return;
                  }

                  if (file.size > MAX_PHOTO_BYTES) {
                    setError('That photo is over 8MB.');
                    return;
                  }

                  try {
                    setError('');
                    setUploading(true);
                    const url = await uploadProfileImage(file);
                    setForm((f) => ({ ...f, avatar: url }));
                  } catch (err) {
                    setError(err.message);
                  } finally {
                    setUploading(false);
                  }
                }}
              />
            </label>

            {uploading && <p>Uploading photo…</p>}

            {form.avatar && !uploading && (
              <div>
                <img
                  src={imgUrl(form.avatar)}
                  alt="Preview"
                  style={{
                    width: 96,
                    height: 96,
                    borderRadius: '50%',
                    objectFit: 'cover',
                  }}
                />
                <button
                  type="button"
                  className="btn-back"
                  onClick={() => setForm((f) => ({ ...f, avatar: '' }))}
                >
                  Remove photo
                </button>
              </div>
            )}

            {isStudent ? (
              <>
                <label>
                  Course
                  <input value={form.course} onChange={set('course')} />
                </label>

                <label>
                  Institution
                  <input
                    value={form.institution}
                    onChange={set('institution')}
                  />
                </label>

                <label>
                  Skills (comma separated)
                  <input
                    value={form.skillsText}
                    onChange={set('skillsText')}
                    placeholder="React, Python, Figma"
                  />
                </label>

                <div>
                  <strong>Categories</strong>
                  <div className="check-grid">
                    {categories.map((c) => (
                      <label key={c.id}>
                        <input
                          type="checkbox"
                          checked={form.categoryIds.includes(c.id)}
                          onChange={() => toggleCategory(c.id)}
                        />
                        {c.name}
                      </label>
                    ))}
                  </div>
                </div>
              </>
            ) : (
              <label>
                Company
                <input value={form.company} onChange={set('company')} />
              </label>
            )}

            <label>
              Bio
              <textarea rows="4" value={form.bio} onChange={set('bio')} />
            </label>

            <button
              className="btn-black"
              onClick={save}
              disabled={busy || uploading}
            >
              {busy ? 'Saving…' : 'Save Changes'}
            </button>

            {own && currentUser?.role !== 'ADMIN' && (
              <section className="delete-account-section" aria-labelledby="delete-account-heading">
                <h3 id="delete-account-heading">Delete Account</h3>
                <p>
                  Your account will be deactivated and your profile information anonymised. Your historical assignments and payment records will be retained where necessary. Any unfinished assignments may need administrator resolution.
                </p>
                <button
                  type="button"
                  className="delete-account-button"
                  onClick={deleteAccount}
                  disabled={busy || uploading}
                >
                  {busy ? 'Please wait…' : 'Delete Account'}
                </button>
              </section>
            )}
          </div>
        ) : (
          <>
            <div className="profile-grid">
              <div>
                <h3>About</h3>
                <p>
                  {user.bio ||
                    (isStudent
                      ? 'This student has not added a bio yet.'
                      : 'No description yet.')}
                </p>
                {user.location && <p>📍 {user.location}</p>}
              </div>

              <div>
                <h3>Contact</h3>
                {user.email ? (
                  <>
                    <p>{user.email}</p>
                    <p>{user.phone || 'Phone not provided'}</p>
                  </>
                ) : (
                  <p className="contact-hidden-message">
                    Contact details are shown after the client pays the acceptance fee for a job with this person.
                  </p>
                )}
              </div>
            </div>

            {isStudent && (
              <div className="profile-services">
                <h3>Skills &amp; Categories</h3>

                {(user.skills || []).map((s) => (
                  <div className="service-pill" key={`s${s.skillId}`}>
                    {s.skillName}
                  </div>
                ))}

                {(user.categories || []).map((c) => (
                  <div className="service-pill" key={`c${c.categoryId}`}>
                    {c.categoryName}
                  </div>
                ))}

                {!user.skills?.length && !user.categories?.length && (
                  <p>No skills added yet.</p>
                )}
              </div>
            )}

            <div className="profile-reviews">
              <h3>Reviews</h3>

              {reviews.map((r) => (
                <div className="review-item" key={r.id}>
                  <strong>{r.reviewerName}</strong> · {r.rating} ★
                  <p>{r.comment}</p>
                </div>
              ))}

              {!reviews.length && <p>No reviews yet.</p>}
            </div>
          </>
        )}
      </section>

      {showAvatarPreview && user.avatar && !editing && (
        <div
          className="profile-image-overlay"
          onClick={() => setShowAvatarPreview(false)}
          role="presentation"
        >
          <button
            type="button"
            className="profile-image-close"
            onClick={() => setShowAvatarPreview(false)}
            aria-label="Close profile picture preview"
          >
            ×
          </button>

          <img
            className="profile-image-preview"
            src={user.avatar}
            alt={`${user.name || 'User'}'s full profile picture`}
            onClick={(event) => event.stopPropagation()}
          />
        </div>
      )}
      </div>
    </main>
  );
}