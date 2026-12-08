import React, { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { AlertTriangle, CalendarDays, ShieldCheck, GraduationCap, ArrowRight } from 'lucide-react';
import { API_BASE_URL, apiFetch } from '../api/client';
import { useAuth } from '../context/AuthContext';
import type { AuthStatusResponse } from '../types/erp';

const OAUTH_ERROR_MESSAGES: Record<string, string> = {
  UNREGISTERED_EMAIL: 'This Google account is not registered in the Student TimeTable ERP directory. Please ask an Admin to provision your email.',
  ACCOUNT_DISABLED: 'Your ERP user account has been deactivated by an administrator.',
  EMAIL_NOT_VERIFIED: 'Google did not report a verified email address for this account.',
  STUDENT_PROFILE_MISSING: 'Your STUDENT role account is missing a linked Student profile in the database.',
  OAUTH_NOT_CONFIGURED: 'Google OAuth2 client credentials are not configured yet on the backend (.env).',
  OAUTH_FAILURE: 'Google authentication failed or was cancelled. Please try again.',
};

export const LoginPage: React.FC = () => {
  const { user, loading, authError } = useAuth();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const [status, setStatus] = useState<AuthStatusResponse | null>(null);

  const errorCode = searchParams.get('error');
  const rejectedEmail = searchParams.get('email');

  useEffect(() => {
    if (!loading && user) {
      navigate(user.role === 'ADMIN' ? '/admin' : '/student/timetable', { replace: true });
    }
  }, [loading, user, navigate]);

  useEffect(() => {
    apiFetch<AuthStatusResponse>('/api/auth/status')
      .then(setStatus)
      .catch(() => setStatus(null));
  }, []);

  const handleGoogleSignIn = () => {
    window.location.href = `${API_BASE_URL}/oauth2/authorization/google`;
  };

  const bannerMessage = errorCode
    ? `${OAUTH_ERROR_MESSAGES[errorCode] ?? 'Authentication error occurred.'}${rejectedEmail ? ` (${rejectedEmail})` : ''}`
    : authError;

  return (
    <div className="login-page">
      <div className="login-shell">
        <section className="login-hero">
          <div className="hero-badge">
            <CalendarDays size={18} />
            <span>CSE513B · Academic ERP · Slice 1.4</span>
          </div>
          <h1>Student TimeTable & Course Portal</h1>
          <p className="hero-copy">
            View your personalized weekly academic timetable built from your selected courses, including
            faculty instructors, room numbers, building locations, and track specializations.
          </p>

          <div className="role-cards-grid">
            <div className="role-info-card">
              <div className="role-info-header">
                <GraduationCap size={18} className="text-indigo" />
                <strong>Student (Normal User)</strong>
              </div>
              <p>Inspect your weekly timetable, filter by specialization or day, and explore detailed course syllabi, faculty, and room allocations.</p>
              <code>kirshades@gmail.com</code>
            </div>

            <div className="role-info-card">
              <div className="role-info-header">
                <ShieldCheck size={18} className="text-teal" />
                <strong>Admin</strong>
              </div>
              <p>Inspect any student&apos;s timetable, manage course enrollments with clash &amp; capacity guards, manage schedules/rooms, and administer RBAC users.</p>
              <code>vaghasiyakrish63@gmail.com</code>
            </div>
          </div>
        </section>

        <section className="login-card-panel">
          <div className="login-card">
            <h2>Sign in with Google</h2>
            <p className="muted-text">
              Use your authorized Google account. Role-Based Access Control routes you automatically to your Student or Admin workspace.
            </p>

            {bannerMessage && (
              <div className="alert alert-error">
                <AlertTriangle size={18} />
                <div>
                  <strong>{errorCode ?? 'AUTH_ERROR'}:</strong> {bannerMessage}
                </div>
              </div>
            )}

            {status && !status.googleOAuthConfigured && (
              <div className="alert alert-warning">
                <AlertTriangle size={18} />
                <div>
                  <strong>OAuth Setup Needed:</strong> {status.message}
                </div>
              </div>
            )}

            <button type="button" className="btn btn-google" onClick={handleGoogleSignIn}>
              <svg width="20" height="20" viewBox="0 0 24 24" aria-hidden="true">
                <path fill="#4285F4" d="M23.745 12.27c0-.7-.06-1.4-.19-2.07H12v4.51h6.6c-.29 1.52-1.14 2.82-2.4 3.68v3.05h3.88c2.27-2.09 3.665-5.17 3.665-9.17Z" />
                <path fill="#34A853" d="M12 24c3.24 0 5.95-1.08 7.93-2.91l-3.88-3.05c-1.08.72-2.45 1.16-4.05 1.16-3.12 0-5.77-2.11-6.72-4.96H1.29v3.14C3.26 21.3 7.31 24 12 24Z" />
                <path fill="#FBBC05" d="M5.28 14.24c-.24-.72-.38-1.49-.38-2.24s.14-1.52.38-2.24V6.62H1.29C.47 8.24 0 10.06 0 12s.47 3.76 1.29 5.38l3.99-3.14Z" />
                <path fill="#EA4335" d="M12 4.75c1.77 0 3.35.61 4.6 1.8l3.42-3.42C17.95 1.19 15.24 0 12 0 7.31 0 3.26 2.7 1.29 6.62l3.99 3.14c.95-2.85 3.6-4.96 6.72-4.96Z" />
              </svg>
              <span>Continue with Google</span>
              <ArrowRight size={16} />
            </button>

            <div className="login-footnote">
              Google account chooser is prompted on every sign-in so you can switch cleanly between Admin and Student accounts.
            </div>
          </div>
        </section>
      </div>
    </div>
  );
};
