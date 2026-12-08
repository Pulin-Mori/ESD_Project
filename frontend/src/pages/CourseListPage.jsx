import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import {
  AlertCircle,
  Award,
  BookOpen,
  Building2,
  Calendar,
  CheckCircle2,
  Clock,
  Filter,
  GitBranch,
  Layers,
  Lock,
  PlusCircle,
  RefreshCw,
  Search,
  ShieldCheck,
  Trash2,
  UserCheck,
  Users
} from 'lucide-react';
import { deleteCourse, getAllCourses, getAllSpecialisations } from '../api';
import { useAuth } from '../context/AuthContext';

const CourseListPage = () => {
  const { user, isAdmin } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [courses, setCourses] = useState([]);
  const [specialisations, setSpecialisations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedSpecId, setSelectedSpecId] = useState('ALL');
  const [successBanner, setSuccessBanner] = useState(location.state?.createdCourseMessage || '');

  const [confirmDeleteId, setConfirmDeleteId] = useState(null);
  const [deletingId, setDeletingId] = useState(null);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [coursesData, specsData] = await Promise.all([
        getAllCourses(),
        getAllSpecialisations()
      ]);
      setCourses(coursesData);
      setSpecialisations(specsData);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          'Unable to load courses from the server. Ensure the Spring Boot backend is running.'
      );
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  useEffect(() => {
    if (location.state?.createdCourseMessage) {
      window.history.replaceState({}, document.title);
    }
  }, [location.state]);

  const handleDeleteCourse = async (course) => {
    setDeletingId(course.courseId);
    setError('');
    setSuccessBanner('');
    try {
      await deleteCourse(course.courseId);
      setCourses((prev) => prev.filter((c) => c.courseId !== course.courseId));
      setConfirmDeleteId(null);
      setSuccessBanner(`Course "${course.courseCode} — ${course.name}" was deleted.`);
    } catch (err) {
      const status = err.response?.status;
      const msg = err.response?.data?.message || 'Failed to delete course.';
      setError(status ? `HTTP ${status}: ${msg}` : msg);
      setConfirmDeleteId(null);
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } finally {
      setDeletingId(null);
    }
  };

  const filteredCourses = useMemo(() => {
    return courses.filter((course) => {
      const matchesSpec =
        selectedSpecId === 'ALL' ||
        course.specialisations?.some((s) => String(s.specialisationId) === String(selectedSpecId));
      const q = searchQuery.trim().toLowerCase();
      const matchesSearch =
        !q ||
        course.courseCode.toLowerCase().includes(q) ||
        course.name.toLowerCase().includes(q) ||
        course.faculty.toLowerCase().includes(q) ||
        course.term?.toLowerCase().includes(q);
      return matchesSpec && matchesSearch;
    });
  }, [courses, searchQuery, selectedSpecId]);

  return (
    <main className="container">
      <section className={`role-status-banner ${isAdmin ? 'banner-admin' : 'banner-user'}`}>
        <div className="role-banner-left">
          {isAdmin ? <ShieldCheck size={22} /> : <Lock size={22} />}
          <div>
            <strong>
              Signed in as {user?.name} ({isAdmin ? 'ADMIN' : 'NORMAL USER'})
            </strong>
            <p>
              {isAdmin
                ? `Department: ${user?.department} — Full access to create, delete, and view courses.`
                : `Department: ${user?.department} — Read-only access. Course creation and deletion require Admin role.`}
            </p>
          </div>
        </div>
        {isAdmin && (
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => navigate('/courses/new')}
          >
            <PlusCircle size={17} />
            <span>Create New Course</span>
          </button>
        )}
      </section>

      {successBanner && (
        <div className="alert alert-success">
          <CheckCircle2 size={19} />
          <div className="alert-content-flex">
            <span>{successBanner}</span>
            <button type="button" className="btn-dismiss" onClick={() => setSuccessBanner('')}>
              Dismiss
            </button>
          </div>
        </div>
      )}

      {error && (
        <div className="alert alert-error">
          <AlertCircle size={18} />
          <div className="alert-content-flex">
            <div>
              <strong>Action Failed</strong>
              <p>{error}</p>
            </div>
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              onClick={() => setError('')}
            >
              Dismiss
            </button>
          </div>
        </div>
      )}

      <section className="kpi-grid">
        <div className="kpi-card">
          <div className="kpi-icon kpi-blue">
            <BookOpen size={20} />
          </div>
          <div>
            <span className="kpi-value">{courses.length}</span>
            <span className="kpi-label">Total Courses</span>
          </div>
        </div>
        <div className="kpi-card">
          <div className="kpi-icon kpi-indigo">
            <Layers size={20} />
          </div>
          <div>
            <span className="kpi-value">{specialisations.length}</span>
            <span className="kpi-label">Active Specialisations</span>
          </div>
        </div>
        <div className="kpi-card">
          <div className="kpi-icon kpi-emerald">
            <ShieldCheck size={20} />
          </div>
          <div>
            <span className="kpi-value">{isAdmin ? 'ROLE_ADMIN' : 'ROLE_USER'}</span>
            <span className="kpi-label">Active Security Role</span>
          </div>
        </div>
      </section>

      <section className="catalog-toolbar">
        <div className="toolbar-search">
          <Search size={17} className="search-icon" />
          <input
            type="text"
            placeholder="Search by course code, title, faculty, or term..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
        </div>
        <div className="toolbar-filters">
          <div className="filter-select-wrap">
            <Filter size={15} />
            <select
              value={selectedSpecId}
              onChange={(e) => setSelectedSpecId(e.target.value)}
            >
              <option value="ALL">All Specialisations</option>
              {specialisations.map((spec) => (
                <option key={spec.specialisationId} value={spec.specialisationId}>
                  {spec.code} — {spec.name}
                </option>
              ))}
            </select>
          </div>
          <button
            type="button"
            className="btn btn-secondary btn-sm"
            onClick={loadData}
            disabled={loading}
          >
            <RefreshCw size={15} className={loading ? 'spin' : ''} />
            <span>Refresh</span>
          </button>
        </div>
      </section>

      {loading ? (
        <div className="page-loader">
          <div className="spinner" />
          <p>Loading course catalog...</p>
        </div>
      ) : filteredCourses.length === 0 ? (
        <div className="empty-state">
          <BookOpen size={36} />
          <h3>No Courses Found</h3>
          <p>No courses match your current search or specialisation filter.</p>
        </div>
      ) : (
        <section className="courses-grid">
          {filteredCourses.map((course) => (
            <article key={course.courseId} className="course-card">
              <div className="course-card-header">
                <div className="course-code-group">
                  <span className="course-code-pill">{course.courseCode}</span>
                  <span className="course-term-pill">
                    <Calendar size={13} />
                    {course.term} • {course.year}
                  </span>
                </div>
                <div className="course-stats-pills">
                  <span className="stat-pill credits-pill">
                    <Award size={14} />
                    {course.credits} {course.credits === 1 ? 'Credit' : 'Credits'}
                  </span>
                  <span className="stat-pill capacity-pill">
                    <Users size={14} />
                    Cap: {course.capacity}
                  </span>
                  {isAdmin &&
                    (confirmDeleteId === course.courseId ? (
                      <div className="delete-confirm-inline">
                        <button
                          type="button"
                          className="btn-danger-confirm"
                          disabled={deletingId === course.courseId}
                          onClick={() => handleDeleteCourse(course)}
                        >
                          {deletingId === course.courseId ? 'Deleting...' : 'Confirm'}
                        </button>
                        <button
                          type="button"
                          className="btn-cancel-inline"
                          onClick={() => setConfirmDeleteId(null)}
                        >
                          Cancel
                        </button>
                      </div>
                    ) : (
                      <button
                        type="button"
                        className="btn-delete-card"
                        title={`Delete ${course.courseCode}`}
                        onClick={() => setConfirmDeleteId(course.courseId)}
                      >
                        <Trash2 size={14} />
                        <span>Delete</span>
                      </button>
                    ))}
                </div>
              </div>

              <h3 className="course-title">{course.name}</h3>
              {course.description && <p className="course-description">{course.description}</p>}

              <div className="course-faculty-row">
                <UserCheck size={15} />
                <span>
                  <strong>Faculty:</strong> {course.faculty}
                </span>
              </div>

              <div className="course-details-grid">
                <div className="detail-block">
                  <div className="detail-label">
                    <Layers size={14} />
                    <span>Specialisation</span>
                  </div>
                  {course.specialisations?.length > 0 ? (
                    <div className="tag-list">
                      {course.specialisations.map((spec) => (
                        <span key={spec.specialisationId} className="spec-badge">
                          {spec.code} — {spec.name}
                        </span>
                      ))}
                    </div>
                  ) : (
                    <span className="muted-text">Core / General Elective</span>
                  )}
                </div>

                <div className="detail-block">
                  <div className="detail-label">
                    <Clock size={14} />
                    <span>Schedule Slots</span>
                  </div>
                  {course.schedules?.length > 0 ? (
                    <div className="schedule-chips">
                      {course.schedules.map((slot) => (
                        <div key={slot.id || `${slot.day}-${slot.time}`} className="schedule-chip">
                          <strong>{slot.day}</strong>
                          <span>{slot.time}</span>
                          <span className="schedule-loc">
                            <Building2 size={12} />
                            {slot.room}, {slot.building}
                          </span>
                        </div>
                      ))}
                    </div>
                  ) : (
                    <span className="muted-text">No schedule assigned</span>
                  )}
                </div>

                <div className="detail-block">
                  <div className="detail-label">
                    <GitBranch size={14} />
                    <span>Pre-requisites</span>
                  </div>
                  {course.prerequisites?.length > 0 ? (
                    <ul className="prereq-display-list">
                      {course.prerequisites.map((prereq) => (
                        <li key={prereq.id || prereq.prerequisiteCourseId}>
                          <span className="prereq-mini-code">{prereq.prerequisiteCourseCode}</span>
                          <span className="prereq-mini-name">{prereq.prerequisiteCourseName}</span>
                          {prereq.description && (
                            <span className="prereq-mini-desc">— {prereq.description}</span>
                          )}
                        </li>
                      ))}
                    </ul>
                  ) : (
                    <span className="muted-text">None (Foundational Course)</span>
                  )}
                </div>
              </div>
            </article>
          ))}
        </section>
      )}
    </main>
  );
};

export default CourseListPage;
