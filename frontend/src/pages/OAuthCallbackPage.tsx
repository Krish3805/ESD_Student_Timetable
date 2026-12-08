import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export const OAuthCallbackPage: React.FC = () => {
  const { applyToken } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const hash = window.location.hash;
    const params = new URLSearchParams(hash.startsWith('#') ? hash.slice(1) : hash);
    const token = params.get('token');

    if (!token) {
      setError('Missing authentication token in OAuth callback.');
      return;
    }

    applyToken(token).then((profile) => {
      if (!profile) {
        navigate('/login?error=OAUTH_FAILURE', { replace: true });
        return;
      }
      navigate(profile.role === 'ADMIN' ? '/admin' : '/student/timetable', { replace: true });
    });
  }, [applyToken, navigate]);

  return (
    <div className="centered-screen">
      {error ? (
        <div className="card error-hero-card">
          <h3>OAuth Callback Error</h3>
          <p className="muted-text">{error}</p>
        </div>
      ) : (
        <>
          <div className="spinner" />
          <p className="muted-text">Completing Google OAuth login and loading your timetable...</p>
        </>
      )}
    </div>
  );
};
