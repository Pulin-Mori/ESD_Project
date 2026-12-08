import React, { useEffect } from 'react';
import {
  BrowserRouter,
  Navigate,
  Route,
  Routes,
  useLocation,
  useNavigate,
  useSearchParams
} from 'react-router-dom';
import { ArrowLeft, ShieldAlert } from 'lucide-react';
import Navbar from './components/Navbar';
import { AuthProvider, useAuth } from './context/AuthContext';
import CourseListPage from './pages/CourseListPage';
import CreateCoursePage from './pages/CreateCoursePage';
import LoginPage from './pages/LoginPage';

const OAuthCallback = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { loginWithToken } = useAuth();

  useEffect(() => {
    const token = searchParams.get('token');
    const error = searchParams.get('error');

    if (error) {
      navigate(`/login?error=${encodeURIComponent(error)}`, { replace: true });
      return;
    }
    if (!token) {
      navigate('/login?error=Missing+authentication+token.', { replace: true });
      return;
    }

    loginWithToken(token).then((profile) => {
      navigate(profile ? '/courses' : '/login?error=Failed+to+verify+profile.', { replace: true });
    });
  }, [searchParams, loginWithToken, navigate]);

  return (
    <div className="page-loader">
      <div className="spinner" />
      <p>Completing Google OAuth 2.0 sign-in...</p>
    </div>
  );
};

const AccessDeniedView = () => {
  const { user } = useAuth();
  const navigate = useNavigate();

  return (
    <div className="container">
      <div className="access-denied-card">
        <div className="access-denied-icon">
          <ShieldAlert size={42} />
        </div>
        <span className="http-status-pill status-403">403 Forbidden</span>
        <h2>Access Denied — Admin Department Required</h2>
        <p className="access-denied-desc">
          Course creation and deletion are restricted to employees in the <strong>Admin</strong>{' '}
          department (<code>ROLE_ADMIN</code>).
        </p>
        {user && (
          <div className="current-user-summary">
            <div>
              <span className="summary-label">Signed in as:</span>
              <strong>{user.name}</strong> ({user.email})
            </div>
            <div>
              <span className="summary-label">Department:</span>
              <span>{user.department || 'Non-Admin'}</span>
            </div>
            <div>
              <span className="summary-label">Role:</span>
              <span className="role-badge role-user">NORMAL USER ({user.role})</span>
            </div>
          </div>
        )}
        <button type="button" className="btn btn-primary" onClick={() => navigate('/courses')}>
          <ArrowLeft size={16} />
          <span>Return to Course Catalog</span>
        </button>
      </div>
    </div>
  );
};

const ProtectedRoute = ({ children, adminOnly = false }) => {
  const { isAuthenticated, isAdmin, loading } = useAuth();
  const location = useLocation();

  if (loading) {
    return (
      <div className="page-loader">
        <div className="spinner" />
        <p>Verifying session and permissions...</p>
      </div>
    );
  }
  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }
  if (adminOnly && !isAdmin) {
    return <AccessDeniedView />;
  }
  return children;
};

const App = () => (
  <BrowserRouter>
    <AuthProvider>
      <div className="app-shell">
        <Navbar />
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/oauth2/callback" element={<OAuthCallback />} />
          <Route
            path="/courses"
            element={
              <ProtectedRoute>
                <CourseListPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/courses/new"
            element={
              <ProtectedRoute adminOnly>
                <CreateCoursePage />
              </ProtectedRoute>
            }
          />
          <Route path="*" element={<Navigate to="/courses" replace />} />
        </Routes>
      </div>
    </AuthProvider>
  </BrowserRouter>
);

export default App;
