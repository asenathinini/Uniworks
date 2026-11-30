import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { getStudents } from '../services/userService';
import { useAuth } from '../components/context/AuthContext';
import StudentCard from '../components/shared/StudentCard';
import '../styles/Home.css';

const STEPS = [
    { n: '01', title: 'Create your profile', text: 'Join with your CPUT student email or create a client account. Set up your profile and show the community what you can do.' },
    { n: '02', title: 'Find the right match', text: 'Students discover projects and apply. Clients share a brief, explore talent and choose the right person for the job.' },
    { n: '03', title: 'Make it happen', text: 'Collaborate, deliver great work and build a reputation with every completed project.' },
];

const CATEGORY_TILES = [
    { icon: '✳', name: 'Design & Branding', text: 'UI/UX, branding and visual identities', image: 'https://images.unsplash.com/photo-1561070791-2526d30994b5?auto=format&fit=crop&w=900&q=85' },
    { icon: '</>', name: 'Programming', text: 'Websites, apps and digital solutions', image: 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?auto=format&fit=crop&w=900&q=85' },
    { icon: '▤', name: 'Tutoring', text: 'Academic support and practical learning', image: 'https://images.unsplash.com/photo-1434030216411-0b793f4b4173?auto=format&fit=crop&w=900&q=85' },
    { icon: '✎', name: 'Writing & Editing', text: 'Copywriting, editing and proofreading', image: 'https://images.unsplash.com/photo-1455390582262-044cdead277a?auto=format&fit=crop&w=900&q=85' },
    { icon: '◎', name: 'Photography', text: 'Events, portraits and product content', image: 'https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&w=900&q=85' },
    { icon: '◉', name: 'Marketing', text: 'Social media, SEO and campaigns', image: 'https://images.unsplash.com/photo-1460925895917-afdab827c52f?auto=format&fit=crop&w=900&q=85' },
];

const VALUES = [
    { icon: '◇', name: 'Trust', text: 'Verified student profiles and transparent reviews help every connection start with confidence.' },
    { icon: '↗', name: 'Opportunity', text: 'Real projects give students a chance to earn, learn and put their skills into practice.' },
    { icon: '✦', name: 'Growth', text: 'Every project can become experience, a stronger portfolio and a new professional connection.' },
];

export default function HomePage() {
    const [mode, setMode] = useState('HIRE');
    const [students, setStudents] = useState([]);
    const [error, setError] = useState('');
    const { currentUser } = useAuth();
    const nav = useNavigate();

    useEffect(() => {
        if (!currentUser) {
            setStudents([]);
            setError('');
            return;
        }
        getStudents({ size: 4, sort: 'rating' })
            .then((page) => setStudents(page.items || []))
            .catch((e) => setError(e.message || 'Students could not be loaded. Please try again.'));
    }, [currentUser]);

    const hire = mode === 'HIRE';

    return (
        <main className="home-container">
            <section className="hero-section">
                <img className="hero-bg" src="https://images.unsplash.com/photo-1521737711867-e3b97375f902?auto=format&fit=crop&w=2000&q=85" alt="" />
                <div className="hero-overlay" />
                <div className="hero-grid">
                    <div className="hero-content">
                        <span className="hero-badge"><span className="badge-spark">✦</span> THE CAMPUS TALENT MARKETPLACE</span>
                        <h1>{hire ? <>Great work starts with <span className="hl">great people.</span></> : <>Your skills deserve <span className="hl">the spotlight.</span></>}</h1>
                        <p>{hire
                            ? 'Meet talented CPUT students ready to bring fresh thinking, creativity and energy to your next project.'
                            : 'Find meaningful freelance projects, earn while you learn and turn the work you do today into your future portfolio.'}</p>

                        <div className="hero-toggle-buttons" role="tablist" aria-label="Choose how to use UniWorks">
                            <button type="button" role="tab" aria-selected={hire} className={`toggle-btn ${hire ? 'active-mode' : ''}`} onClick={() => setMode('HIRE')}>I want to hire</button>
                            <button type="button" role="tab" aria-selected={!hire} className={`toggle-btn ${!hire ? 'active-mode' : ''}`} onClick={() => setMode('WORK')}>I want to work</button>
                        </div>

                        <div className="hero-cta-row">
                            {hire
                                ? <button className="btn-black" onClick={() => nav('/categories')}>Explore student talent <span>↗</span></button>
                                : <button className="btn-black" onClick={() => nav('/jobs')}>Explore opportunities <span>↗</span></button>}
                            {!currentUser && <button className="btn-outline" onClick={() => nav('/signup')}>Join UniWorks</button>}
                        </div>
                        <div className="hero-proof"><span className="proof-check">✓</span> Free to join <i /> <span className="proof-check">✓</span> Built for the CPUT community <i /> <span className="proof-check">✓</span> Real-world experience</div>
                    </div>

                    <div className="hero-notes">
                        <div className="floating-note"><span className="note-icon purple-note">↗</span><span><strong>Skills in action</strong><small>Real projects. Real growth.</small></span></div>
                        <div className="floating-note"><span className="online-dot" /><span><strong>Campus connected</strong><small>Made for the CPUT community</small></span></div>
                    </div>
                </div>
                <div className="hero-bottom-line"><span>CREATE</span><b>·</b><span>COLLABORATE</span><b>·</b><span>GROW</span></div>
            </section>

            <section className="strip" aria-label="UniWorks benefits">
                <div className="strip-inner">
                    <div><strong>01</strong><span>Student-powered talent</span></div>
                    <div><strong>02</strong><span>Opportunities that matter</span></div>
                    <div><strong>03</strong><span>Skills beyond the classroom</span></div>
                    <div><strong>04</strong><span>A stronger campus community</span></div>
                </div>
            </section>

            <section className="main-content-section">
                <div className="content-container">
                    {hire ? <>
                        <div className="section-heading-row">
                            <div className="section-title-wrapper section-title-left">
                                <span className="eyebrow">THE PEOPLE BEHIND THE POSSIBILITIES</span>
                                <h2>Meet your next<br /><em>creative partner.</em></h2>
                                <p>Discover student freelancers bringing fresh ideas and valuable skills to every brief.</p>
                            </div>
                            <span className="heading-side-note">GOOD IDEAS<br />START HERE <b>↘</b></span>
                        </div>
                        {!currentUser ? <div className="signin-cta">
                            <div className="signin-icon">✦</div>
                            <div><span className="eyebrow">A community of emerging talent</span><h3>Get to know the people behind the skills.</h3><p>Sign in or create an account to explore student profiles, post a project and connect with talent.</p></div>
                            <button className="btn-black" onClick={() => nav('/login')}>Sign in to explore <span>↗</span></button>
                        </div> : <>
                            {error && <div className="auth-error">{error}</div>}
                            <div className="cards-grid">{students.map(s => <StudentCard key={s.id} student={s} />)}</div>
                            {!students.length && !error && <div className="empty-state">No student profiles are available yet. Check back soon.</div>}
                            {students.length > 0 && <div className="see-more-wrapper"><button className="btn-outline" onClick={() => nav('/categories')}>Discover more talent <span>↗</span></button></div>}
                        </>}
                    </> : <div className="work-cta">
                        <div><span className="eyebrow">YOUR NEXT CHAPTER STARTS HERE</span><h2>Make your skills<br /><em>work for you.</em></h2><p>Explore current client projects, apply for work and start building experience that goes beyond your studies.</p><button className="btn-black" onClick={() => nav('/jobs')}>Browse open jobs <span>↗</span></button></div>
                        <img src="https://images.unsplash.com/photo-1522202176988-66273c2fd55f?auto=format&fit=crop&w=900&q=85" alt="" onError={(e) => { e.currentTarget.style.display = 'none'; }} />
                    </div>}
                </div>
            </section>

            <section className="section section-white categories-section">
                <div className="content-container">
                    <div className="section-title-wrapper">
                        <span className="eyebrow">A WORLD OF STUDENT SKILLS</span>
                        <h2>What can we <em>create together?</em></h2>
                        <p>From the first sketch to the final launch, find the right skills for the job.</p>
                    </div>
                    <div className="tile-grid">
                        {CATEGORY_TILES.map((c, index) => (
                            <Link to="/categories" className="tile" key={c.name}>
                                <div className="tile-image"><img src={c.image} alt="" loading="lazy" /><span className="tile-number">0{index + 1}</span></div>
                                <div className="tile-copy"><span className="tile-icon">{c.icon}</span><h3>{c.name}</h3><p>{c.text}</p><span className="tile-arrow">Explore category ↗</span></div>
                            </Link>
                        ))}
                    </div>
                </div>
            </section>

            <section className="section section-tint">
                <div className="content-container how-container">
                    <div className="section-title-wrapper">
                        <span className="eyebrow">YOUR JOURNEY, MADE SIMPLE</span>
                        <h2>From first hello to <em>finished project.</em></h2>
                        <p>A straightforward way to connect, collaborate and move forward.</p>
                    </div>
                    <div className="steps-grid">
                        {STEPS.map(s => <div className="step-card" key={s.n}><span className="step-num">{s.n}</span><div className="step-line" /><h3>{s.title}</h3><p>{s.text}</p></div>)}
                    </div>
                </div>
            </section>

            <section className="section section-white values-section">
                <div className="content-container values-layout">
                    <div className="values-intro"><span className="eyebrow">THE UNIWORKS DIFFERENCE</span><h2>More than a marketplace. <em>A launchpad.</em></h2><p>We believe talent is everywhere. Opportunity should be, too. UniWorks brings students and clients together to make meaningful work happen.</p><Link to="/categories" className="text-link">Be part of the community ↗</Link></div>
                    <div className="values-grid">{VALUES.map(v => <div className="value-card" key={v.name}><span className="value-icon">{v.icon}</span><div><h3>{v.name}</h3><p>{v.text}</p></div></div>)}</div>
                </div>
            </section>

            <section className="cta-wrap">
                <div className="cta-banner">
                    <div className="cta-decoration">✳</div>
                    <div className="cta-text"><span className="eyebrow">YOUR NEXT MOVE STARTS HERE</span><h2>{currentUser ? 'Ready for what’s next?' : 'Big things start with one connection.'}</h2><p>{currentUser ? 'Find a project, connect with talent and keep building.' : 'Join a community where student skills meet real opportunities.'}</p><div className="cta-buttons">{currentUser ? <><button className="btn-gold" onClick={() => nav('/jobs')}>Browse jobs ↗</button><button className="cta-ghost" onClick={() => nav('/categories')}>Explore talent</button></> : <><button className="btn-gold" onClick={() => nav('/signup')}>Create your free account ↗</button><button className="cta-ghost" onClick={() => nav('/jobs')}>Explore jobs</button></>}</div></div>
                    <div className="cta-stamp"><span>UNI</span><strong>WORKS</strong><small>MAKE IT<br />HAPPEN.</small></div>
                </div>
            </section>
        </main>
    );
}
