import React from 'react';
import { CalendarDays, LogOut, ShieldCheck, GraduationCap } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

export const Navbar: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleSignOut = () => {
    logout();
    navigate('/login', { replace: true });
  };

  return (
    <header className="topbar no-print">
      <div className="topbar-inner">
        <div className="brand-group" onClick={() => navigate(user?.role === 'ADMIN' ? '/admin' : '/student/timetable')}>
          <div className="brand-icon">
            <CalendarDays size={20} />
          </div>
          <div>
            <div className="brand-title">Academic ERP · Student TimeTable</div>
            <div className="brand-subtitle">IIIT Bangalore · Slice 1.4</div>
          </div>
        </div>

        {user && (
          <div className="user-actions">
            <div className="user-chip">
              <span className={`role-badge ${user.role === 'ADMIN' ? 'role-admin' : 'role-student'}`}>
                {user.role === 'ADMIN' ? <ShieldCheck size={13} /> : <GraduationCap size={13} />}
                {user.role}
              </span>
              <div className="user-meta">
                <span className="user-name">{user.fullName}</span>
                <span className="user-email">
                  {user.email}
                  {user.rollNumber ? ` · ${user.rollNumber}` : ''}
                </span>
              </div>
            </div>
            <button type="button" className="btn btn-outline-light btn-sm" onClick={handleSignOut}>
              <LogOut size={15} />
              Sign Out
            </button>
          </div>
        )}
      </div>
    </header>
  );
};
