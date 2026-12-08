import React from 'react';
import { X, Users, MapPin, Tag, BookOpen, Building2, Mail, GraduationCap, Clock } from 'lucide-react';
import type { StudentCourseDetail } from '../types/erp';
import { formatDayName } from '../utils/formatDay';

interface CourseDetailDrawerProps {
  course: StudentCourseDetail | null;
  loading: boolean;
  error: string | null;
  onClose: () => void;
}

export const CourseDetailDrawer: React.FC<CourseDetailDrawerProps> = ({
  course,
  loading,
  error,
  onClose,
}) => {
  if (!course && !loading && !error) {
    return null;
  }

  return (
    <div className="drawer-backdrop no-print" onClick={onClose}>
      <aside className="drawer-panel" onClick={(e) => e.stopPropagation()} aria-label="Course details">
        <div className="drawer-header">
          <div>
            <span className="drawer-eyebrow">Course Details</span>
            <h3>{course ? `${course.courseCode} — ${course.courseName}` : 'Loading course...'}</h3>
          </div>
          <button type="button" className="icon-btn" onClick={onClose} aria-label="Close details">
            <X size={20} />
          </button>
        </div>

        <div className="drawer-body">
          {loading && (
            <div className="centered-block">
              <div className="spinner" />
              <p className="muted-text">Loading live course details...</p>
            </div>
          )}

          {error && (
            <div className="alert alert-error">
              <strong>Failed to load course details:</strong> {error}
            </div>
          )}

          {!loading && !error && course && (
            <>
              <div className="drawer-stats-row">
                <div className="mini-stat">
                  <span className="mini-stat-label">Credits</span>
                  <span className="mini-stat-value">{course.credits}</span>
                </div>
                <div className="mini-stat">
                  <span className="mini-stat-label">Term</span>
                  <span className="mini-stat-value">
                    {course.term} {course.year}
                  </span>
                </div>
                <div className="mini-stat">
                  <span className="mini-stat-label">Enrollment</span>
                  <span className="mini-stat-value">
                    {course.enrolledCount} / {course.capacity}
                  </span>
                </div>
              </div>

              {course.description && (
                <section className="drawer-section">
                  <h4>
                    <BookOpen size={16} /> Course Overview
                  </h4>
                  <p className="drawer-description">{course.description}</p>
                  {course.enrollmentComments && (
                    <div className="enrollment-note">
                      <strong>Selection Note:</strong> {course.enrollmentComments}
                    </div>
                  )}
                </section>
              )}

              <section className="drawer-section">
                <h4>
                  <Users size={16} /> Faculty Instructor(s)
                </h4>
                {course.facultyMembers.length === 0 ? (
                  <p className="muted-text">No faculty assigned yet.</p>
                ) : (
                  <div className="detail-card-list">
                    {course.facultyMembers.map((f, idx) => (
                      <div key={`${f.email}-${idx}`} className="detail-subcard">
                        <div className="detail-subcard-title">
                          {f.title} {f.fullName}
                        </div>
                        <div className="detail-subcard-meta">
                          <span>
                            <Building2 size={13} /> {f.departmentName}
                          </span>
                          <span>
                            <Mail size={13} /> {f.email}
                          </span>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </section>

              <section className="drawer-section">
                <h4>
                  <MapPin size={16} /> Room Number & Weekly Schedule
                </h4>
                {course.scheduleSlots.length === 0 ? (
                  <div className="pill-warning">This course has no fixed weekly room schedule (independent/advisory).</div>
                ) : (
                  <div className="detail-card-list">
                    {course.scheduleSlots.map((slot) => (
                      <div key={slot.scheduleId} className="detail-subcard">
                        <div className="detail-subcard-title">
                          {formatDayName(slot.day)} · <Clock size={13} className="inline-icon" /> {slot.time}
                        </div>
                        <div className="detail-subcard-meta">
                          <span>
                            <MapPin size={13} /> Room <strong>{slot.room}</strong> · {slot.building}
                          </span>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </section>

              <section className="drawer-section">
                <h4>
                  <Tag size={16} /> Specialization(s)
                </h4>
                {course.specialisations.length === 0 ? (
                  <p className="muted-text">General / Open Elective</p>
                ) : (
                  <div className="detail-card-list">
                    {course.specialisations.map((sp) => (
                      <div key={sp.specialisationId} className="detail-subcard">
                        <div className="detail-subcard-title">
                          <span className="spec-pill">{sp.code}</span> {sp.name}
                        </div>
                        {sp.description && <p className="sub-detail">{sp.description}</p>}
                        <div className="sub-detail">
                          Year {sp.year} · Required Credits: {sp.creditsRequired}
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </section>

              {course.eligibleDomains.length > 0 && (
                <section className="drawer-section">
                  <h4>
                    <GraduationCap size={16} /> Eligible Academic Domains
                  </h4>
                  <div className="badge-list">
                    {course.eligibleDomains.map((d) => (
                      <span key={d.domainId} className="domain-pill">
                        {d.program} ({d.batch}) · {d.qualification}
                      </span>
                    ))}
                  </div>
                </section>
              )}
            </>
          )}
        </div>
      </aside>
    </div>
  );
};
