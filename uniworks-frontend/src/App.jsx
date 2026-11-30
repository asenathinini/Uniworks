import React from 'react';
import { Navigate, Route, Routes, useLocation } from 'react-router-dom';
import Navbar from './components/shared/Navbar';
import Footer from './components/shared/Footer';
import HomePage from './pages/HomePage';
import CategoriesPage from './pages/CategoriesPage';
import AboutPage from './pages/AboutPage';
import Login from './components/authentication/Login';
import SignUp from './components/authentication/SignUp';
import ClientDashboard from './components/client/ClientDashboard';
import PostJob from './components/client/PostJob';
import StudentProfile from './components/student/StudentProfile';
import StudentDashboard from './components/student/StudentDashboard';
import JobApplication from './components/student/JobApplication';
import PaymentReturn from './pages/PaymentReturn';
import PaymentCancelled from './pages/PaymentCancelled';
import AdminDashboard from './pages/AdminDashboard';
import { useAuth } from './components/context/AuthContext';

function Protected({ children, role }) { const { currentUser, loading }=useAuth(); if(loading) return <div className="page-loading">Loading UniWorks…</div>; if(!currentUser) return <Navigate to="/login" replace />; if(role && currentUser.role !== role) return <Navigate to="/" replace />; return children; }
export default function App(){ const location=useLocation(); const auth=['/login','/signup'].includes(location.pathname); return <div className="app">{!auth&&<Navbar/>}<main className="app-content"><Routes>
<Route path="/" element={<HomePage/>}/><Route path="/jobs" element={<JobApplication/>}/><Route path="/categories" element={<CategoriesPage/>}/><Route path="/about" element={<AboutPage/>}/><Route path="/login" element={<Login/>}/><Route path="/signup" element={<SignUp/>}/>
<Route path="/payment/return" element={<Protected><PaymentReturn/></Protected>}/><Route path="/payment/cancelled" element={<Protected><PaymentCancelled/></Protected>}/>
<Route path="/admin-dashboard" element={<Protected role="ADMIN"><AdminDashboard/></Protected>}/><Route path="/client-dashboard" element={<Protected role="CLIENT"><ClientDashboard/></Protected>}/><Route path="/post-job" element={<Protected role="CLIENT"><PostJob/></Protected>}/><Route path="/student-dashboard" element={<Protected role="STUDENT"><StudentDashboard/></Protected>}/><Route path="/profile/:id" element={<Protected><StudentProfile/></Protected>}/><Route path="*" element={<Navigate to="/" replace/>}/>
</Routes></main>{!auth&&<Footer/>}</div>; }
