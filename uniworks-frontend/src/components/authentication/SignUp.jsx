import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import logoFull from '../../assets/logo-full.png';
import '../../styles/Auth.css';
import { getStudyFields, getCourses, getResidentialAreas } from '../../services/studyCatalogueService';

// 9 digits (first two = intake year) followed by @mycput.ac.za
const CPUT_STUDENT_EMAIL = /^\d{9}@mycput\.ac\.za$/i;

export default function SignUp() {
  const navigate = useNavigate();
  const { register } = useAuth();

  const [formData, setFormData] = useState({
    fullName: '',
    email: '',
    password: '',
    phone: '',
    role: 'STUDENT',
    courseId: '',
    studyFieldId: '',
    residentialAreaId: '',
    streetAddress: '',
    institution: 'Cape Peninsula University of Technology',
    companyName: ''
  });

  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);
  const [studyFields, setStudyFields] = useState([]);
  const [courses, setCourses] = useState([]);
  const [areas, setAreas] = useState([]);
  const [catalogueError, setCatalogueError] = useState('');

  useEffect(() => {
    Promise.all([getStudyFields(), getResidentialAreas()])
      .then(([fields, residentialAreas]) => {
        setStudyFields(fields);
        setAreas(residentialAreas);
      })
      .catch((err) => setCatalogueError(err.message));
  }, []);

  useEffect(() => {
    if (!formData.studyFieldId) {
      setCourses([]);
      return;
    }
    getCourses(formData.studyFieldId)
      .then(setCourses)
      .catch((err) => setCatalogueError(err.message));
  }, [formData.studyFieldId]);

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
      ...(e.target.name === 'studyFieldId' ? { courseId: '' } : {})
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    setError('');
    setSuccess('');

    if (formData.role === 'STUDENT' && !CPUT_STUDENT_EMAIL.test(formData.email.trim())) {
      setError('Students must sign up with their CPUT student email, e.g. 220454817@mycput.ac.za');
      return;
    }

    if (formData.password.length < 8) {
      setError('Password must be at least 8 characters.');
      return;
    }

    if (formData.password !== confirmPassword) {
      setError('Passwords do not match.');
      return;
    }

    setLoading(true);

    try {
      const isStudent = formData.role === 'STUDENT';

      const user = await register({
        fullName: formData.fullName.trim(),
        email: formData.email.trim(),
        password: formData.password,
        phone: formData.phone.trim() || undefined,
        role: formData.role,
        courseId: isStudent ? Number(formData.courseId) : undefined,
        residentialAreaId: isStudent ? Number(formData.residentialAreaId) : undefined,
        streetAddress: isStudent ? formData.streetAddress.trim() || undefined : undefined,
        institution: isStudent ? 'Cape Peninsula University of Technology' : undefined,
        companyName: !isStudent ? formData.companyName.trim() || undefined : undefined
      });

      setSuccess('Account created successfully.');

      setTimeout(() => {
        navigate(user.role === 'CLIENT' ? '/client-dashboard' : '/jobs');
      }, 800);
    } catch (err) {
      setError(
        err.message || 'Unable to create your account.'
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="auth-page">
      <div className="auth-container">
        <div className="auth-card signup-card">
          <div className="auth-header">
            <Link to="/" className="auth-logo" aria-label="UniWorks home">
              <img src={logoFull} alt="UniWorks Student Marketplace" />
            </Link>

            <h1>Create Account</h1>

            <p>
              Join UniWorks and start connecting with opportunities.
            </p>
          </div>

          <form className="auth-form" onSubmit={handleSubmit}>
            {error && (
              <div className="auth-error">
                {error}
              </div>
            )}

            {success && (
              <div className="auth-success">
                {success}
              </div>
            )}

            <div className="form-group">
              <label htmlFor="fullName">
                Full Name
              </label>

              <input
                id="fullName"
                name="fullName"
                type="text"
                value={formData.fullName}
                onChange={handleChange}
                placeholder="Enter your full name"
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="email">
                Email Address
              </label>

              <input
                id="email"
                name="email"
                type="email"
                value={formData.email}
                onChange={handleChange}
                placeholder={
                  formData.role === 'STUDENT'
                    ? 'e.g. 220454817@mycput.ac.za'
                    : 'Enter your email'
                }
                required
              />

              {formData.role === 'STUDENT' && (
                <small style={{ color: '#6b7280' }}>
                  Use your CPUT student email (student number @mycput.ac.za).
                </small>
              )}
            </div>

            <div className="form-group">
              <label htmlFor="phone">
                Phone Number
              </label>

              <input
                id="phone"
                name="phone"
                type="tel"
                value={formData.phone}
                onChange={handleChange}
                placeholder="Enter your phone number"
              />
            </div>

            <div className="form-group">
              <label htmlFor="role">
                Account Type
              </label>

              <select
                id="role"
                name="role"
                value={formData.role}
                onChange={handleChange}
              >
                <option value="STUDENT">
                  Student
                </option>

                <option value="CLIENT">
                  Client
                </option>
              </select>
            </div>

            {formData.role === 'STUDENT' ? (
              <>
                {catalogueError && <div className="auth-error">{catalogueError}</div>}

                <div className="form-group">
                  <label htmlFor="studyFieldId">CPUT Faculty / Study Field</label>
                  <select id="studyFieldId" name="studyFieldId" value={formData.studyFieldId}
                    onChange={handleChange} required>
                    <option value="">Choose your faculty</option>
                    {studyFields.map((field) => (
                      <option key={field.studyFieldId} value={field.studyFieldId}>{field.fieldName}</option>
                    ))}
                  </select>
                </div>

                <div className="form-group">
                  <label htmlFor="courseId">Course / Qualification</label>
                  <select id="courseId" name="courseId" value={formData.courseId}
                    onChange={handleChange} disabled={!formData.studyFieldId || !courses.length} required>
                    <option value="">Choose your course</option>
                    {courses.map((course) => (
                      <option key={course.courseId} value={course.courseId}>{course.courseName}</option>
                    ))}
                  </select>
                </div>

                <div className="form-group">
                  <label htmlFor="residentialAreaId">Residential Area (Cape Town)</label>
                  <select id="residentialAreaId" name="residentialAreaId" value={formData.residentialAreaId}
                    onChange={handleChange} required>
                    <option value="">Choose your residential area</option>
                    {areas.map((area) => (
                      <option key={area.areaId} value={area.areaId}>{area.areaName}</option>
                    ))}
                  </select>
                </div>

                <div className="form-group">
                  <label htmlFor="streetAddress">Street Address (optional)</label>
                  <input id="streetAddress" name="streetAddress" type="text" value={formData.streetAddress}
                    onChange={handleChange} maxLength={250} placeholder="Street address (optional)" />
                </div>
              </>
            ) : (
              <div className="form-group">
                <label htmlFor="companyName">
                  Company Name (optional)
                </label>

                <input
                  id="companyName"
                  name="companyName"
                  type="text"
                  value={formData.companyName}
                  onChange={handleChange}
                  placeholder="e.g. Campus Creative Co."
                />
              </div>
            )}

            <div className="form-group">
              <label htmlFor="password">
                Password
              </label>

              <input
                id="password"
                name="password"
                type="password"
                value={formData.password}
                onChange={handleChange}
                placeholder="At least 8 characters"
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="confirmPassword">
                Confirm Password
              </label>

              <input
                id="confirmPassword"
                name="confirmPassword"
                type="password"
                value={confirmPassword}
                onChange={(e) =>
                  setConfirmPassword(e.target.value)
                }
                placeholder="Confirm your password"
                required
              />
            </div>

            <button
              type="submit"
              className="auth-submit"
              disabled={loading}
            >
              {loading
                ? 'Creating Account...'
                : 'Create Account'}
            </button>
          </form>

          <div className="auth-footer">
            <span>Already have an account?</span>

            <Link to="/login">
              Sign in
            </Link>
          </div>
        </div>
      </div>
    </main>
  );
}