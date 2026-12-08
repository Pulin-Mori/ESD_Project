import React from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { BookOpen, GraduationCap, LogOut, PlusCircle, ShieldCheck, User } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const Navbar = () => {
  const { user, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login', { replace: true });
  };

  if (!user) {
    return null;
  }

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <div className="navbar-brand" onClick={() => navigate('/courses')} role="button" tabIndex={0}>
          <div className="brand-icon">
            <GraduationCap size={24} />
          </div>
          <div>
            <span className="brand-title">Academic-ERP</span>
            <span className="brand-subtitle">IIITB Course Management</span>
          </div>
        </div>

        <nav className="navbar-links">
          <NavLink
            to="/courses"
            end
            className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
          >
            <BookOpen size={17} />
            <span>Course Catalog</span>
          </NavLink>

          {isAdmin && (
            <NavLink
              to="/courses/new"
              className={({ isActive }) => `nav-link nav-link-primary ${isActive ? 'active' : ''}`}
            >
              <PlusCircle size={17} />
              <span>Create Course</span>
            </NavLink>
          )}
        </nav>

        <div className="navbar-user">
          <div className={`role-badge ${isAdmin ? 'role-admin' : 'role-user'}`}>
            {isAdmin ? <ShieldCheck size={14} /> : <User size={14} />}
            <span>{isAdmin ? 'ADMIN' : 'NORMAL USER'}</span>
          </div>

          <div className="user-meta">
            <span className="user-name">{user.name}</span>
            <span className="user-email">
              {user.email} {user.department ? `• ${user.department}` : ''}
            </span>
          </div>

          {user.picture && user.picture.startsWith('http') ? (
            <img
              src={user.picture}
              alt={user.name}
              className="user-avatar"
              referrerPolicy="no-referrer"
            />
          ) : (
            <div className="user-avatar-fallback">
              {(user.name || user.email || 'U').charAt(0).toUpperCase()}
            </div>
          )}

          <button type="button" className="btn-logout" onClick={handleLogout} title="Sign out">
            <LogOut size={16} />
            <span>Sign Out</span>
          </button>
        </div>
      </div>
    </header>
  );
};

export default Navbar;
