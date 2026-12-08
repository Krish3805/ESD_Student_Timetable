import React from 'react';
import { Navigate, Link } from 'react-router-dom';
import { ShieldAlert } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import type { Role } from '../types/erp';
import { Navbar } from './Navbar';

interface ProtectedRouteProps {
  allowedRoles: Role[];
  children: React.ReactNode;
}

export const ProtectedRoute: React.FC<ProtectedRouteProps> = ({ allowedRoles, children }) => {
  const { user, loading } = useAuth();

  if (loading) {
    return (
      <div className="centered-screen">
        <div className="spinner" />
        <p className="muted-text">Verifying Google OAuth session...</p>
      </div>
    );
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (!allowedRoles.includes(user.role)) {
    const homeRoute = user.role === 'ADMIN' ? '/admin' : '/student/timetable';
    return (
      <div className="page-shell">
        <Navbar />
        <main className="main-container">
          <div className="card error-hero-card">
            <ShieldAlert size={42} className="text-danger" />
            <h2>403 — Role Access Restricted</h2>
            <p className="muted-text">
              Your authenticated Google account (<strong>{user.email}</strong>) has role{' '}
              <code>{user.role}</code>, which is not authorized for this route (requires{' '}
              <code>{allowedRoles.join(' or ')}</code>).
            </p>
            <Link to={homeRoute} className="btn btn-primary">
              Return to My Portal
            </Link>
          </div>
        </main>
      </div>
    );
  }

  return <>{children}</>;
};
