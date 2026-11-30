import React, { useEffect, useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { getCategories } from '../services/categoryService';
import { getStudents } from '../services/userService';
import { useAuth } from '../components/context/AuthContext';
import StudentCard from '../components/shared/StudentCard';
import '../styles/Home.css';
import '../styles/Extras.css';
import '../styles/CategoriesPage.css';
import '../styles/PageDesign.css';

const PAGE_SIZE = 12;
const IMG = (id, w = 900) => `https://images.unsplash.com/${id}?auto=format&fit=crop&w=${w}&q=85`;

// [description, photo, icon] for the standard categories; anything else gets the fallback.
const DESIGN = ['UI/UX, branding and visual identities', 'photo-1561070791-2526d30994b5', '✳'];
const WRITING = ['Copywriting, editing and proofreading', 'photo-1455390582262-044cdead277a', '✎'];
const info = {
  Programming: ['Websites, apps and digital solutions', 'photo-1517694712202-14dd9538aa97', '</>'],
  Design: DESIGN,
  'Design & Branding': DESIGN,
  Writing: WRITING,
  'Writing & Editing': WRITING,
  Photography: ['Events, portraits and product content', 'photo-1516035069371-29a1b244cc32', '◎'],
  Marketing: ['Social media, SEO and campaigns', 'photo-1460925895917-afdab827c52f', '◉'],
  Tutoring: ['Academic support and practical learning', 'photo-1434030216411-0b793f4b4173', '▤'],
};
const fallback = ['Freelance services from university students', 'photo-1522202176988-66273c2fd55f', '✦'];
const infoFor = (c) => info[c.name] || [c.description || fallback[0], fallback[1], fallback[2]];

export default function CategoriesPage() {
  const { currentUser } = useAuth();
  const navigate = useNavigate();
  const listRef = useRef(null);

  const [categories, setCategories] = useState([]);
  const [selectedId, setSelectedId] = useState(null);               // category card that was clicked
  const [studentCategoryId, setStudentCategoryId] = useState(null); // category the student list is filtered by
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [students, setStudents] = useState([]);
  const [query, setQuery] = useState('');
  const [search, setSearch] = useState('');
  const [sort, setSort] = useState('rating');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loadingStudents, setLoadingStudents] = useState(false);
  const [studentError, setStudentError] = useState('');

  useEffect(() => {
    getCategories()
      .then(setCategories)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  // Wait 300ms after typing before asking the server.
  useEffect(() => {
    const t = setTimeout(() => setSearch(query), 300);
    return () => clearTimeout(t);
  }, [query]);

  // The student list needs a login on the backend. Reload from the first page whenever a filter changes.
  useEffect(() => {
    if (!currentUser) {
      setStudents([]);
      return undefined;
    }
    let cancelled = false;
    setLoadingStudents(true);
    getStudents({ q: search.trim(), categoryId: studentCategoryId, sort, page: 0, size: PAGE_SIZE })
      .then((data) => {
        if (cancelled) return;
        setStudents(data.items);
        setPage(0);
        setTotalPages(data.totalPages);
        setStudentError('');
      })
      .catch((e) => !cancelled && setStudentError(e.message))
      .finally(() => !cancelled && setLoadingStudents(false));
    return () => {
      cancelled = true;
    };
  }, [currentUser?.id, search, studentCategoryId, sort]);

  const loadMore = async () => {
    setLoadingStudents(true);
    try {
      const data = await getStudents({ q: search.trim(), categoryId: studentCategoryId, sort, page: page + 1, size: PAGE_SIZE });
      setStudents((prev) => [...prev, ...data.items]);
      setPage(page + 1);
      setTotalPages(data.totalPages);
    } catch (e) {
      setStudentError(e.message);
    } finally {
      setLoadingStudents(false);
    }
  };

  const showStudentsOf = (category) => {
    setStudentCategoryId(category.id);
    // wait for the list heading to update, then bring the list into view
    setTimeout(() => listRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' }), 50);
  };

  const clearFilters = () => {
    setQuery('');
    setSearch('');
    setStudentCategoryId(null);
  };

  const selected = categories.find((c) => c.id === selectedId);
  const filterCategory = categories.find((c) => c.id === studentCategoryId);
  const filtering = Boolean(filterCategory || search);

  return (
    <main className="home-container categories-page">
      {/* Hero */}
      <section className="hero-section page-hero">
        <img className="hero-bg" src={IMG('photo-1522202176988-66273c2fd55f', 2000)} alt="" />
        <div className="hero-overlay" />
        <div className="hero-grid">
          <div className="hero-content">
            <nav className="crumbs" aria-label="Breadcrumb">
              <Link to="/">Home</Link><span aria-hidden="true">/</span><span aria-current="page">Categories</span>
            </nav>
            <span className="hero-badge"><span className="badge-spark">✦</span> THE UNIWORKS MARKETPLACE</span>
            <h1>Find the right <span className="hl">skills.</span></h1>
            <p>Explore student talent by category and connect with people ready to bring your ideas to life.</p>
            <div className="hero-cta-row">
              <button className="btn-black" onClick={() => listRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' })}>Browse all students <span>↓</span></button>
              <button className="btn-outline" onClick={() => navigate('/jobs')}>See open jobs</button>
            </div>
          </div>
        </div>
      </section>

      {/* Category tiles */}
      <section className="section section-white categories-section">
        <div className="content-container">
          <div className="section-title-wrapper">
            <span className="eyebrow">BROWSE BY CATEGORY</span>
            <h2>Pick a field, <em>meet the talent.</em></h2>
            <p>Choose a category to see the students behind it and the projects they can take on.</p>
          </div>

          {error && <div className="auth-error">{error}</div>}
          {!loading && !categories.length && !error && <div className="empty-state">No categories have been added yet.</div>}

          <div className="tile-grid">
            {loading && [0, 1, 2].map((i) => <div className="skeleton skeleton-tile" key={i} aria-hidden="true" />)}
            {categories.map((c, index) => {
              const [text, photo, icon] = infoFor(c);
              const active = selectedId === c.id;
              return (
                <button
                  type="button"
                  key={c.id}
                  className={`tile tile-btn ${active ? 'active' : ''}`}
                  aria-pressed={active}
                  onClick={() => setSelectedId(active ? null : c.id)}
                >
                  <div className="tile-image">
                    <img src={IMG(photo, 700)} alt="" loading="lazy" decoding="async" />
                    <span className="tile-number">{String(index + 1).padStart(2, '0')}</span>
                  </div>
                  <div className="tile-copy">
                    <span className="tile-icon">{icon}</span>
                    <h3>{c.name}</h3>
                    <p>{text}</p>
                    <span className="tile-arrow">{active ? 'Selected ✓' : 'Explore category ↗'}</span>
                  </div>
                </button>
              );
            })}
          </div>

          {selected && (
            <div className="selected-panel">
              <div>
                <span className="eyebrow">YOUR NEXT STEP</span>
                <h3>Explore {selected.name}</h3>
                <p>Connect with students or browse projects in this category.</p>
              </div>
              <div className="panel-actions">
                <button className="btn-black" onClick={() => showStudentsOf(selected)}>See students <span>↗</span></button>
                <button className="btn-outline" onClick={() => navigate(`/jobs?category=${selected.id}`)}>See jobs</button>
              </div>
            </div>
          )}
        </div>
      </section>

      {/* Student directory */}
      <section className="section section-tint talent-section" ref={listRef}>
        <div className="content-container">
          <div className="section-heading-row">
            <div className="section-title-wrapper section-title-left">
              <span className="eyebrow">THE PEOPLE BEHIND THE SKILLS</span>
              <h2>{filterCategory ? <>Students in <em>{filterCategory.name}</em></> : <>All <em>students</em></>}</h2>
              <p>Search by name, course or bio, then open a profile to see their work and reviews.</p>
            </div>
            {filterCategory && <button className="link-button" onClick={() => setStudentCategoryId(null)}>Show all students ↺</button>}
          </div>

          {!currentUser ? (
            <div className="signin-cta">
              <div className="signin-icon">✦</div>
              <div>
                <span className="eyebrow">A community of emerging talent</span>
                <h3>Sign in to meet our student freelancers</h3>
                <p>Create a free account to browse profiles, post jobs and hire.</p>
              </div>
              <button className="btn-black" onClick={() => navigate('/login')}>Sign in / Register <span>↗</span></button>
            </div>
          ) : (
            <>
              <div className="talent-toolbar">
                <label className="search-field">
                  <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" aria-hidden="true"><circle cx="11" cy="11" r="7" /><path d="m20 20-3.5-3.5" /></svg>
                  <input
                    type="search"
                    placeholder="Search by name, course or bio"
                    aria-label="Search students"
                    value={query}
                    onChange={(e) => setQuery(e.target.value)}
                  />
                </label>
                <select value={sort} onChange={(e) => setSort(e.target.value)} aria-label="Sort students">
                  <option value="rating">Top rated</option>
                  <option value="newest">Newest</option>
                </select>
              </div>

              {categories.length > 0 && (
                <div className="chip-row" role="group" aria-label="Filter by category">
                  <button type="button" className={`chip ${!studentCategoryId ? 'on' : ''}`} aria-pressed={!studentCategoryId} onClick={() => setStudentCategoryId(null)}>All</button>
                  {categories.map((c) => (
                    <button
                      type="button"
                      key={c.id}
                      className={`chip ${studentCategoryId === c.id ? 'on' : ''}`}
                      aria-pressed={studentCategoryId === c.id}
                      onClick={() => setStudentCategoryId(studentCategoryId === c.id ? null : c.id)}
                    >
                      {c.name}
                    </button>
                  ))}
                </div>
              )}

              {studentError && <div className="auth-error">{studentError}</div>}

              <div className="cards-grid" aria-busy={loadingStudents}>
                {students.map((s) => <StudentCard key={s.id} student={s} />)}
                {loadingStudents && !students.length && [0, 1, 2, 3].map((i) => <div className="skeleton skeleton-card" key={i} aria-hidden="true" />)}
              </div>

              {!loadingStudents && !students.length && !studentError && (
                <div className="empty-state">
                  <strong>{filtering ? 'No students match these filters yet.' : 'No students have joined yet.'}</strong>
                  <p>{filtering ? 'Try a different search or category.' : 'Check back soon.'}</p>
                  {filtering && <button className="btn-outline" onClick={clearFilters}>Clear filters</button>}
                </div>
              )}

              {students.length > 0 && page + 1 < totalPages && (
                <div className="see-more-wrapper">
                  <button className="btn-black" onClick={loadMore} disabled={loadingStudents}>
                    {loadingStudents ? 'Loading…' : <>Load more students <span>↓</span></>}
                  </button>
                </div>
              )}
            </>
          )}
        </div>
      </section>

      {/* Closing CTA, same banner as the homepage */}
      <section className="cta-wrap">
        <div className="cta-banner">
          <div className="cta-decoration">✳</div>
          <div className="cta-text">
            <span className="eyebrow">YOUR NEXT MOVE STARTS HERE</span>
            <h2>{currentUser ? 'Have a project in mind?' : 'Big things start with one connection.'}</h2>
            <p>{currentUser ? 'Browse open jobs or reach out to a student whose work you like.' : 'Join a community where student skills meet real opportunities.'}</p>
            <div className="cta-buttons">
              {currentUser
                ? <><button className="btn-gold" onClick={() => navigate('/jobs')}>Browse jobs ↗</button><button className="cta-ghost" onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })}>Back to categories</button></>
                : <><button className="btn-gold" onClick={() => navigate('/signup')}>Create your free account ↗</button><button className="cta-ghost" onClick={() => navigate('/jobs')}>Explore jobs</button></>}
            </div>
          </div>
          <div className="cta-stamp"><span>UNI</span><strong>WORKS</strong><small>MAKE IT<br />HAPPEN.</small></div>
        </div>
      </section>
    </main>
  );
}
