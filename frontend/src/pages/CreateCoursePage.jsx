import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  AlertTriangle,
  ArrowLeft,
  BookPlus,
  CalendarClock,
  CheckCircle,
  GitBranch,
  Layers,
  Plus,
  Search,
  Trash2,
  X
} from 'lucide-react';
import { createCourse, getAllCourses, getAllSpecialisations } from '../api';

const DAYS = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
const TIME_PRESETS = ['09:30 - 11:00', '11:15 - 12:45', '14:00 - 15:30', '15:45 - 17:15'];
const TERMS = ['Term 1', 'Term 2', 'Summer Term', 'Monsoon', 'Spring'];

const INITIAL_FORM = {
  courseCode: '',
  name: '',
  description: '',
  year: new Date().getFullYear(),
  term: 'Term 1',
  faculty: '',
  credits: 4,
  capacity: 120,
  specialisationId: '',
  schedules: [{ day: 'Monday', time: '09:30 - 11:00', room: '', building: '' }],
  prerequisites: []
};

const CreateCoursePage = () => {
  const navigate = useNavigate();

  const [formData, setFormData] = useState(INITIAL_FORM);
  const [specialisations, setSpecialisations] = useState([]);
  const [existingCourses, setExistingCourses] = useState([]);
  const [prereqSearch, setPrereqSearch] = useState('');
  const [loadingOptions, setLoadingOptions] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  const [fieldErrors, setFieldErrors] = useState({});
  const [apiError, setApiError] = useState(null);

  useEffect(() => {
    Promise.all([getAllSpecialisations(), getAllCourses()])
      .then(([specsData, coursesData]) => {
        setSpecialisations(specsData);
        setExistingCourses(coursesData);
      })
      .catch((err) => {
        setApiError({
          status: err.response?.status || 'Network Error',
          title: 'Failed to Load Options',
          message: err.response?.data?.message || 'Could not load specialisations and courses.'
        });
      })
      .finally(() => setLoadingOptions(false));
  }, []);

  const handleFieldChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
    if (fieldErrors[name]) {
      setFieldErrors((prev) => {
        const copy = { ...prev };
        delete copy[name];
        return copy;
      });
    }
  };

  const handleSlotChange = (index, field, value) => {
    setFormData((prev) => ({
      ...prev,
      schedules: prev.schedules.map((s, idx) => (idx === index ? { ...s, [field]: value } : s))
    }));
  };

  const handleAddSlot = () => {
    setFormData((prev) => ({
      ...prev,
      schedules: [...prev.schedules, { day: 'Monday', time: '09:30 - 11:00', room: '', building: '' }]
    }));
  };

  const handleRemoveSlot = (index) => {
    if (formData.schedules.length <= 1) return;
    setFormData((prev) => ({
      ...prev,
      schedules: prev.schedules.filter((_, idx) => idx !== index)
    }));
  };

  const selectedPrereqIds = new Set(formData.prerequisites.map((p) => Number(p.prerequisiteId)));

  const togglePrerequisite = (course) => {
    const id = Number(course.courseId);
    setFormData((prev) => ({
      ...prev,
      prerequisites: selectedPrereqIds.has(id)
        ? prev.prerequisites.filter((p) => Number(p.prerequisiteId) !== id)
        : [
            ...prev.prerequisites,
            { prerequisiteId: id, courseCode: course.courseCode, courseName: course.name, description: '' }
          ]
    }));
  };

  const updatePrereqDescription = (id, description) => {
    setFormData((prev) => ({
      ...prev,
      prerequisites: prev.prerequisites.map((p) =>
        Number(p.prerequisiteId) === Number(id) ? { ...p, description } : p
      )
    }));
  };

  const validateClientSide = () => {
    const errs = {};
    const code = formData.courseCode.trim();
    if (!code) errs.courseCode = 'Course code is required.';
    else if (!/^[A-Za-z0-9_-]{2,50}$/.test(code)) {
      errs.courseCode = 'Use 2-50 letters, digits, hyphens, or underscores.';
    }
    if (formData.name.trim().length < 3) errs.name = 'Course name must be at least 3 characters.';
    if (!formData.faculty.trim()) errs.faculty = 'Faculty name is required.';

    const yearNum = Number(formData.year);
    if (!Number.isInteger(yearNum) || yearNum < 2000 || yearNum > 2100) {
      errs.year = 'Year must be between 2000 and 2100.';
    }
    const creditsNum = Number(formData.credits);
    if (!Number.isInteger(creditsNum) || creditsNum < 1 || creditsNum > 20) {
      errs.credits = 'Credits must be between 1 and 20.';
    }
    const capNum = Number(formData.capacity);
    if (!Number.isInteger(capNum) || capNum < 1 || capNum > 2000) {
      errs.capacity = 'Capacity must be between 1 and 2000.';
    }

    const seenSlots = new Set();
    formData.schedules.forEach((slot, idx) => {
      if (!slot.day?.trim()) errs[`schedules[${idx}].day`] = 'Required';
      if (!slot.time?.trim()) errs[`schedules[${idx}].time`] = 'Required';
      if (!slot.room?.trim()) errs[`schedules[${idx}].room`] = 'Required';
      if (!slot.building?.trim()) errs[`schedules[${idx}].building`] = 'Required';
      if (slot.day && slot.time) {
        const key = `${slot.day.trim().toLowerCase()}|${slot.time.trim().toLowerCase()}`;
        if (seenSlots.has(key)) {
          errs.schedules = `Duplicate schedule slot detected for ${slot.day} (${slot.time}).`;
        }
        seenSlots.add(key);
      }
    });

    setFieldErrors(errs);
    return Object.keys(errs).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setApiError(null);
    if (!validateClientSide()) {
      window.scrollTo({ top: 0, behavior: 'smooth' });
      return;
    }

    const payload = {
      courseCode: formData.courseCode.trim().toUpperCase(),
      name: formData.name.trim(),
      description: formData.description.trim() || null,
      year: Number(formData.year),
      term: formData.term.trim(),
      faculty: formData.faculty.trim(),
      credits: Number(formData.credits),
      capacity: Number(formData.capacity),
      specialisationId: formData.specialisationId ? Number(formData.specialisationId) : null,
      schedules: formData.schedules.map((s) => ({
        day: s.day.trim(),
        time: s.time.trim(),
        room: s.room.trim(),
        building: s.building.trim()
      })),
      prerequisites: formData.prerequisites.map((p) => ({
        prerequisiteId: Number(p.prerequisiteId),
        description: p.description?.trim() || null
      }))
    };

    setSubmitting(true);
    try {
      const created = await createCourse(payload);
      navigate('/courses', {
        state: {
          createdCourseMessage: `Course "${created.courseCode} — ${created.name}" created successfully!`
        }
      });
    } catch (err) {
      const resData = err.response?.data;
      if (resData?.fieldErrors) setFieldErrors(resData.fieldErrors);
      setApiError({
        status: err.response?.status || 500,
        title: resData?.error || 'Request Failed',
        message: resData?.message || 'An error occurred while creating the course.'
      });
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } finally {
      setSubmitting(false);
    }
  };

  const filteredPrereqCourses = existingCourses.filter((c) => {
    const q = prereqSearch.trim().toLowerCase();
    return !q || c.courseCode.toLowerCase().includes(q) || c.name.toLowerCase().includes(q);
  });

  return (
    <main className="container">
      <div className="page-top-bar">
        <button
          type="button"
          className="btn btn-secondary btn-sm"
          onClick={() => navigate('/courses')}
        >
          <ArrowLeft size={16} />
          <span>Back to Catalog</span>
        </button>
      </div>

      <div className="form-card">
        <div className="form-card-header">
          <div className="form-header-icon">
            <BookPlus size={24} />
          </div>
          <div>
            <h2>Create New Course</h2>
            <p>Register a course with its weekly schedule, specialisation, and prerequisites.</p>
          </div>
        </div>

        {apiError && (
          <div className="alert alert-error">
            <AlertTriangle size={20} />
            <div>
              <div className="error-title-row">
                <span className="http-status-pill status-error">HTTP {apiError.status}</span>
                <strong>{apiError.title}</strong>
              </div>
              <p>{apiError.message}</p>
            </div>
          </div>
        )}

        {loadingOptions ? (
          <div className="page-loader">
            <div className="spinner" />
            <p>Loading specialisations and existing courses...</p>
          </div>
        ) : (
          <form onSubmit={handleSubmit} noValidate>
            {/* 1. Course Details */}
            <div className="form-section">
              <h3 className="section-title">1. Course Details</h3>
              <div className="form-grid-2">
                <div className="form-group">
                  <label htmlFor="courseCode">Course Code (Unique) *</label>
                  <input
                    id="courseCode"
                    name="courseCode"
                    type="text"
                    placeholder="e.g., CS-601 or AI-512"
                    value={formData.courseCode}
                    onChange={handleFieldChange}
                    className={fieldErrors.courseCode ? 'input-error' : ''}
                  />
                  {fieldErrors.courseCode && (
                    <span className="field-error">{fieldErrors.courseCode}</span>
                  )}
                </div>

                <div className="form-group">
                  <label htmlFor="name">Course Name *</label>
                  <input
                    id="name"
                    name="name"
                    type="text"
                    placeholder="e.g., Distributed Cloud Computing"
                    value={formData.name}
                    onChange={handleFieldChange}
                    className={fieldErrors.name ? 'input-error' : ''}
                  />
                  {fieldErrors.name && <span className="field-error">{fieldErrors.name}</span>}
                </div>

                <div className="form-group form-group-full">
                  <label htmlFor="description">Course Description</label>
                  <textarea
                    id="description"
                    name="description"
                    rows={3}
                    placeholder="Brief overview of syllabus and topics..."
                    value={formData.description}
                    onChange={handleFieldChange}
                  />
                </div>

                <div className="form-group">
                  <label htmlFor="faculty">Faculty Instructor *</label>
                  <input
                    id="faculty"
                    name="faculty"
                    type="text"
                    placeholder="e.g., Prof. Thangaraju B."
                    value={formData.faculty}
                    onChange={handleFieldChange}
                    className={fieldErrors.faculty ? 'input-error' : ''}
                  />
                  {fieldErrors.faculty && (
                    <span className="field-error">{fieldErrors.faculty}</span>
                  )}
                </div>

                <div className="form-group">
                  <label htmlFor="specialisationId">
                    <Layers size={14} style={{ verticalAlign: 'middle', marginRight: 4 }} />
                    Specialisation
                  </label>
                  <select
                    id="specialisationId"
                    name="specialisationId"
                    value={formData.specialisationId}
                    onChange={handleFieldChange}
                  >
                    <option value="">-- General / Core Course (No Specialisation) --</option>
                    {specialisations.map((spec) => (
                      <option key={spec.specialisationId} value={spec.specialisationId}>
                        {spec.code} — {spec.name} ({spec.creditsRequired} Cr req.)
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="form-grid-4">
                <div className="form-group">
                  <label htmlFor="year">Academic Year *</label>
                  <input
                    id="year"
                    name="year"
                    type="number"
                    value={formData.year}
                    onChange={handleFieldChange}
                    className={fieldErrors.year ? 'input-error' : ''}
                  />
                  {fieldErrors.year && <span className="field-error">{fieldErrors.year}</span>}
                </div>

                <div className="form-group">
                  <label htmlFor="term">Term *</label>
                  <select id="term" name="term" value={formData.term} onChange={handleFieldChange}>
                    {TERMS.map((t) => (
                      <option key={t} value={t}>
                        {t}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="form-group">
                  <label htmlFor="credits">Credits *</label>
                  <input
                    id="credits"
                    name="credits"
                    type="number"
                    value={formData.credits}
                    onChange={handleFieldChange}
                    className={fieldErrors.credits ? 'input-error' : ''}
                  />
                  {fieldErrors.credits && (
                    <span className="field-error">{fieldErrors.credits}</span>
                  )}
                </div>

                <div className="form-group">
                  <label htmlFor="capacity">Max Capacity *</label>
                  <input
                    id="capacity"
                    name="capacity"
                    type="number"
                    value={formData.capacity}
                    onChange={handleFieldChange}
                    className={fieldErrors.capacity ? 'input-error' : ''}
                  />
                  {fieldErrors.capacity && (
                    <span className="field-error">{fieldErrors.capacity}</span>
                  )}
                </div>
              </div>
            </div>

            {/* 2. Dynamic Schedule Slots */}
            <div className="form-section">
              <div className="section-header-row">
                <div>
                  <h3 className="section-title">
                    <CalendarClock size={18} />
                    <span>2. Course Schedule Slots</span>
                  </h3>
                  <p className="section-subtitle">
                    Add one or more weekly lecture/lab slots (day, 24h time range, room, building).
                  </p>
                </div>
                <button type="button" className="btn btn-secondary btn-sm" onClick={handleAddSlot}>
                  <Plus size={16} />
                  <span>Add Slot</span>
                </button>
              </div>

              {fieldErrors.schedules && (
                <div className="field-error-banner">{fieldErrors.schedules}</div>
              )}

              <div className="schedule-rows">
                {formData.schedules.map((slot, index) => (
                  <div key={index} className="schedule-row-card">
                    <div className="schedule-row-grid">
                      <div className="form-group">
                        <label>Day *</label>
                        <select
                          value={slot.day}
                          onChange={(e) => handleSlotChange(index, 'day', e.target.value)}
                        >
                          {DAYS.map((d) => (
                            <option key={d} value={d}>
                              {d}
                            </option>
                          ))}
                        </select>
                      </div>

                      <div className="form-group">
                        <label>Time Slot (HH:mm - HH:mm) *</label>
                        <input
                          type="text"
                          list={`time-presets-${index}`}
                          placeholder="e.g., 09:30 - 11:00"
                          value={slot.time}
                          onChange={(e) => handleSlotChange(index, 'time', e.target.value)}
                          className={fieldErrors[`schedules[${index}].time`] ? 'input-error' : ''}
                        />
                        <datalist id={`time-presets-${index}`}>
                          {TIME_PRESETS.map((p) => (
                            <option key={p} value={p} />
                          ))}
                        </datalist>
                      </div>

                      <div className="form-group">
                        <label>Room *</label>
                        <input
                          type="text"
                          placeholder="e.g., R-103"
                          value={slot.room}
                          onChange={(e) => handleSlotChange(index, 'room', e.target.value)}
                          className={fieldErrors[`schedules[${index}].room`] ? 'input-error' : ''}
                        />
                      </div>

                      <div className="form-group">
                        <label>Building *</label>
                        <input
                          type="text"
                          placeholder="e.g., Ramanujan Block"
                          value={slot.building}
                          onChange={(e) => handleSlotChange(index, 'building', e.target.value)}
                          className={
                            fieldErrors[`schedules[${index}].building`] ? 'input-error' : ''
                          }
                        />
                      </div>

                      <div className="schedule-remove-col">
                        <button
                          type="button"
                          className="btn-icon-danger"
                          onClick={() => handleRemoveSlot(index)}
                          disabled={formData.schedules.length <= 1}
                          title="Remove schedule slot"
                        >
                          <Trash2 size={17} />
                        </button>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {/* 3. Multi-Select Prerequisites */}
            <div className="form-section">
              <div className="section-header-row">
                <div>
                  <h3 className="section-title">
                    <GitBranch size={18} />
                    <span>3. Pre-requisites (Multi-Select)</span>
                  </h3>
                  <p className="section-subtitle">
                    Select existing courses required beforehand, with an optional note for each.
                  </p>
                </div>
                <span className="pill-count">{formData.prerequisites.length} selected</span>
              </div>

              <div className="prereq-picker-box">
                <div className="prereq-search">
                  <Search size={16} className="search-icon" />
                  <input
                    type="text"
                    placeholder="Filter existing courses by code or title..."
                    value={prereqSearch}
                    onChange={(e) => setPrereqSearch(e.target.value)}
                  />
                </div>
                <div className="prereq-options-list">
                  {filteredPrereqCourses.length === 0 ? (
                    <div className="prereq-empty">No matching existing courses found.</div>
                  ) : (
                    filteredPrereqCourses.map((course) => {
                      const checked = selectedPrereqIds.has(Number(course.courseId));
                      return (
                        <label
                          key={course.courseId}
                          className={`prereq-option-item ${checked ? 'selected' : ''}`}
                        >
                          <input
                            type="checkbox"
                            checked={checked}
                            onChange={() => togglePrerequisite(course)}
                          />
                          <span className="prereq-code-badge">{course.courseCode}</span>
                          <span className="prereq-course-name">{course.name}</span>
                          <span className="prereq-course-meta">
                            {course.credits} Cr • {course.term} {course.year}
                          </span>
                        </label>
                      );
                    })
                  )}
                </div>
              </div>

              {formData.prerequisites.length > 0 && (
                <div className="selected-prereqs-list">
                  {formData.prerequisites.map((prereq) => (
                    <div key={prereq.prerequisiteId} className="selected-prereq-card">
                      <div className="selected-prereq-top">
                        <div>
                          <span className="prereq-code-badge">{prereq.courseCode}</span>
                          <strong>{prereq.courseName}</strong>
                        </div>
                        <button
                          type="button"
                          className="btn-remove-tag"
                          onClick={() => togglePrerequisite({ courseId: prereq.prerequisiteId })}
                        >
                          <X size={15} />
                        </button>
                      </div>
                      <input
                        type="text"
                        placeholder="Optional prerequisite note..."
                        value={prereq.description}
                        maxLength={500}
                        onChange={(e) =>
                          updatePrereqDescription(prereq.prerequisiteId, e.target.value)
                        }
                      />
                    </div>
                  ))}
                </div>
              )}
            </div>

            <div className="form-actions">
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => navigate('/courses')}
                disabled={submitting}
              >
                Cancel
              </button>
              <button type="submit" className="btn btn-primary btn-lg" disabled={submitting}>
                <CheckCircle size={18} />
                <span>{submitting ? 'Saving Course...' : 'Create Course'}</span>
              </button>
            </div>
          </form>
        )}
      </div>
    </main>
  );
};

export default CreateCoursePage;
