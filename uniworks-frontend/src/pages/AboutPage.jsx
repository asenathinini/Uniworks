import React from 'react';
import { Link } from 'react-router-dom';
import logoMark from '../assets/logo-mark.png';
import '../styles/About.css';

const steps = [
  {
    title: 'Create your free account',
    text: 'Sign up as a student or as a client in minutes. Students build a profile that shows their skills and past work.',
  },
  {
    title: 'Find or post work',
    text: 'Clients post projects and browse student talent. Students apply to jobs that match their skills and availability.',
  },
  {
    title: 'Collaborate and deliver',
    text: 'Agree the details, do great work and build a portfolio of real projects that opens doors after graduation.',
  },
];

const audiences = [
  {
    icon: '🎓',
    title: 'Students',
    text: 'Gain real project experience, build portfolio proof, and earn flexible income while finishing your degree.',
  },
  {
    icon: '💼',
    title: 'Small businesses',
    text: 'Access motivated, affordable tech and creative talent ready to scale your projects without corporate bloat.',
  },
  {
    icon: '🏛️',
    title: 'University organisations',
    text: 'Collaborate with verified student creators for campus events, branding, software tools, and design work.',
  },
];

const values = [
  { icon: '✓', title: 'Verified CPUT students', text: 'Every talent profile belongs to a real student from our campus community.' },
  { icon: '0', title: 'Free to join', text: 'Creating an account costs nothing, so talent and opportunity can find each other.' },
  { icon: '↗', title: 'Mobile-first and simple', text: 'Designed to work smoothly on a phone, because that is where students are.' },
  { icon: '★', title: 'Proudly South African', text: 'Made for students, by students, to grow local talent and local businesses.' },
];

const partners = [
  { type: 'Academic department', name: 'CPUT Faculty of Informatics & Design' },
  { type: 'Academic department', name: 'CPUT Computer Science & Software Development' },
  { type: 'Student guild', name: 'Developer Student Clubs & Tech Societies' },
  { type: 'Student guild', name: 'Creative & Design Student Union' },
];

export default function About() {
  return (
    <div className="about-container">
      {/* ---------- Hero ---------- */}
      <section className="ab-hero">
        <div className="ab-inner ab-hero-grid">
          <div className="ab-hero-copy">
            <span className="ab-eyebrow">About UniWorks</span>
            <h1>
              Empowering the next generation of <span className="ab-hl">freelancers.</span>
            </h1>
            <p className="ab-lead">
              UniWorks connects ambitious university students with businesses and organisations, so they can build real-world
              experience and launch their careers.
            </p>
            <div className="ab-actions">
              <Link to="/signup" className="ab-btn ab-btn-gold">Join UniWorks free <span aria-hidden="true">↗</span></Link>
              <Link to="/jobs" className="ab-btn ab-btn-ghost">Browse jobs</Link>
            </div>
          </div>

          <div className="ab-visual" aria-hidden="true">
            <div className="ab-visual-ring" />
            <div className="ab-visual-card">
              <img src={logoMark} alt="" />
            </div>
            <div className="ab-note ab-note-top"><i className="ab-dot" /> Verified CPUT students</div>
            <div className="ab-note ab-note-bottom"><b>✦</b> Free to join</div>
          </div>
        </div>
      </section>

      {/* ---------- Challenge and solution ---------- */}
      <section className="ab-section">
        <div className="ab-inner">
          <div className="ab-head">
            <span className="ab-kicker">Why we exist</span>
            <h2>Talent is everywhere. Opportunity is not.</h2>
          </div>

          <div className="ab-two">
            <article className="ab-card ab-problem">
              <span className="ab-badge">The challenge</span>
              <strong className="ab-big">79%</strong>
              <p>of university students report finding freelance opportunities difficult while studying.</p>
            </article>

            <article className="ab-card ab-solution">
              <span className="ab-badge ab-badge-gold">Our solution</span>
              <strong className="ab-big ab-big-brand">UniWorks</strong>
              <p>Closes the gap by matching student skills with local businesses, university bodies and project needs.</p>
            </article>
          </div>
        </div>
      </section>

      {/* ---------- Mission and vision ---------- */}
      <section className="ab-section ab-tint">
        <div className="ab-inner ab-mission">
          <div className="ab-mission-copy">
            <span className="ab-kicker">Mission &amp; vision</span>
            <h2>Built to turn student skills into real careers.</h2>
            <p>
              We believe a degree is only part of the story. Real projects, real clients and real feedback are what turn
              knowledge into confidence, and UniWorks makes them easy to reach.
            </p>
          </div>

          <div className="ab-mission-cards">
            <article className="ab-card ab-mini">
              <span className="ab-mini-label">Our mission</span>
              <p>To connect ambitious CPUT students with businesses and organisations, so every student can gain experience and earn while they study.</p>
            </article>
            <article className="ab-card ab-mini">
              <span className="ab-mini-label">Our vision</span>
              <p>A campus community where student talent is easy to find, easy to trust and fairly rewarded.</p>
            </article>
          </div>
        </div>
      </section>

      {/* ---------- How it works ---------- */}
      <section className="ab-section">
        <div className="ab-inner">
          <div className="ab-head ab-head-center">
            <span className="ab-kicker">How it works</span>
            <h2>From sign-up to finished project in three steps.</h2>
          </div>

          <div className="ab-steps">
            {steps.map((step, i) => (
              <article className="ab-card ab-step" key={step.title}>
                <span className="ab-step-num">{i + 1}</span>
                <h3>{step.title}</h3>
                <p>{step.text}</p>
              </article>
            ))}
          </div>
        </div>
      </section>

      {/* ---------- Who we empower ---------- */}
      <section className="ab-section ab-tint">
        <div className="ab-inner">
          <div className="ab-head ab-head-center">
            <span className="ab-kicker">Who we empower</span>
            <h2>A thriving ecosystem across university communities.</h2>
          </div>

          <div className="ab-three">
            {audiences.map((a) => (
              <article className="ab-card ab-audience" key={a.title}>
                <span className="ab-icon">{a.icon}</span>
                <h3>{a.title}</h3>
                <p>{a.text}</p>
              </article>
            ))}
          </div>
        </div>
      </section>

      {/* ---------- Values ---------- */}
      <section className="ab-section">
        <div className="ab-inner">
          <div className="ab-head ab-head-center">
            <span className="ab-kicker">Why UniWorks</span>
            <h2>What you can count on.</h2>
          </div>

          <div className="ab-four">
            {values.map((v) => (
              <article className="ab-value" key={v.title}>
                <span className="ab-value-icon">{v.icon}</span>
                <div>
                  <h3>{v.title}</h3>
                  <p>{v.text}</p>
                </div>
              </article>
            ))}
          </div>
        </div>
      </section>

      {/* ---------- Partners ---------- */}
      <section className="ab-section ab-tint">
        <div className="ab-inner">
          <div className="ab-head ab-head-center">
            <span className="ab-kicker">Our partners</span>
            <h2>Supported by trusted campus departments and student societies.</h2>
          </div>

          <div className="ab-four">
            {partners.map((p) => (
              <article className="ab-card ab-partner" key={p.name}>
                <span className="ab-partner-type">{p.type}</span>
                <h3>{p.name}</h3>
              </article>
            ))}
          </div>
        </div>
      </section>

      {/* ---------- Call to action ---------- */}
      <section className="ab-cta-wrap">
        <div className="ab-cta">
          <div className="ab-cta-text">
            <span className="ab-cta-eyebrow">Your next move starts here</span>
            <h2>Be part of the UniWorks community</h2>
            <p>Whether you are a student ready to earn or a business looking for fresh talent, there is a place for you here.</p>
            <div className="ab-actions">
              <Link to="/signup" className="ab-btn ab-btn-gold">Create your free account <span aria-hidden="true">↗</span></Link>
              <Link to="/jobs" className="ab-btn ab-btn-ghost-light">Explore jobs</Link>
            </div>
          </div>
          <div className="ab-cta-badge" aria-hidden="true">
            <img src={logoMark} alt="" />
          </div>
        </div>
      </section>
    </div>
  );
}