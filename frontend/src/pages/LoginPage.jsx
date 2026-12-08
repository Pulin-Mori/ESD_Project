import React, { useEffect, useState } from 'react';
import { Navigate, useSearchParams } from 'react-router-dom';
import { AlertCircle, CheckCircle2, GraduationCap, Info, Lock, ShieldCheck } from 'lucide-react';
import { getGoogleLoginUrl, getOAuthConfigStatus } from '../api';
import { useAuth } from '../context/AuthContext';

const LoginPage = () => {
  const { isAuthenticated, loading } = useAuth();
  const [searchParams] = useSearchParams();
  const [oauthConfigured, setOauthConfigured] = useState(true);

  const errorParam = searchParams.get('error');

  useEffect(() => {
    getOAuthConfigStatus()
      .then((data) => {
        if (typeof data.oauthConfigured === 'boolean') {
          setOauthConfigured(data.oauthConfigured);
        }
      })
      .catch(() => {});
  }, []);

  if (!loading && isAuthenticated) {
    return <Navigate to="/courses" replace />;
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-header">
          <div className="login-logo">
            <GraduationCap size={34} />
          </div>
          <h1>Academic-ERP Portal</h1>
          <p className="login-subtitle">Course Creation &amp; Curriculum Management Module</p>
        </div>

        {errorParam && (
          <div className="alert alert-error">
            <AlertCircle size={18} />
            <div>
              <strong>Authentication Notice</strong>
              <p>{errorParam}</p>
            </div>
          </div>
        )}

        {!oauthConfigured && (
          <div className="alert alert-warning">
            <Info size={18} />
            <div>
              <strong>Google OAuth Placeholder Detected</strong>
              <p>
                Update <code>YOUR_GOOGLE_CLIENT_ID</code> and{' '}
                <code>YOUR_GOOGLE_CLIENT_SECRET</code> in{' '}
                <code>backend/src/main/resources/application.properties</code>.
              </p>
            </div>
          </div>
        )}

        <button
          type="button"
          className="btn-google"
          onClick={() => {
            window.location.href = getGoogleLoginUrl();
          }}
        >
          <svg className="google-icon" viewBox="0 0 24 24" width="20" height="20">
            <path
              fill="#4285F4"
              d="M23.745 12.27c0-.7-.06-1.4-.19-2.07H12v4.51h6.6c-.29 1.52-1.14 2.82-2.4 3.68v3.05h3.88c2.27-2.09 3.665-5.17 3.665-9.17z"
            />
            <path
              fill="#34A853"
              d="M12 24c3.24 0 5.95-1.08 7.93-2.91l-3.88-3.05c-1.08.72-2.45 1.16-4.05 1.16-3.12 0-5.77-2.11-6.72-4.96H1.29v3.14C3.26 21.3 7.31 24 12 24z"
            />
            <path
              fill="#FBBC05"
              d="M5.28 14.24c-.24-.72-.38-1.49-.38-2.24s.14-1.52.38-2.24V6.62H1.29C.47 8.24 0 10.06 0 12s.47 3.76 1.29 5.38l3.99-3.14z"
            />
            <path
              fill="#EA4335"
              d="M12 4.75c1.77 0 3.35.61 4.6 1.8l3.42-3.42C17.95 1.19 15.24 0 12 0 7.31 0 3.26 2.7 1.29 6.62l3.99 3.14c.95-2.85 3.6-4.96 6.72-4.96z"
            />
          </svg>
          <span>Sign in with Google</span>
        </button>

        <div className="rbac-info-panel">
          <h4>
            <Lock size={15} />
            <span>Role-Based Access Control (RBAC)</span>
          </h4>
          <div className="rbac-role-row">
            <ShieldCheck size={16} className="icon-admin" />
            <div>
              <strong>ADMIN (ROLE_ADMIN)</strong>
              <p>
                Employees in the <code>Admin</code> department can create, delete, and view courses.
              </p>
            </div>
          </div>
          <div className="rbac-role-row">
            <CheckCircle2 size={16} className="icon-user" />
            <div>
              <strong>NORMAL USER (ROLE_USER)</strong>
              <p>
                Non-admin employees and other authenticated users can browse the catalog (read-only).
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
