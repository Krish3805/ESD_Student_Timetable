import React from 'react';
import { Eye, MapPin, UserCheck, BookOpen } from 'lucide-react';
import type { StudentCourseDetail } from '../types/erp';
import { formatDayName } from '../utils/formatDay';

interface CourseDetailsTableProps {
  courses: StudentCourseDetail[];
  selectedCourseId: number | null;
  onSelectCourse: (courseId: number) => void;
}

export const CourseDetailsTable: React.FC<CourseDetailsTableProps> = ({
  courses,
  selectedCourseId,
  onSelectCourse,
}) => {
  if (courses.length === 0) {
    return (
      <div className="empty-state">
        <BookOpen size={36} className="muted-icon" />
        <h3>No Selected Courses</h3>
        <p className="muted-text">No courses match the active filters or this student has not selected any courses yet.</p>
      </div>
    );
  }

  return (
    <div className="table-wrap">
      <table className="data-table">
        <thead>
          <tr>
            <th>Course</th>
            <th>Faculty</th>
            <th>Room & Schedule</th>
            <th>Specialisation</th>
            <th>Credits & Term</th>
            <th className="no-print">Details</th>
          </tr>
        </thead>
        <tbody>
          {courses.map((c) => {
            const isSelected = selectedCourseId === c.courseId;
            return (
              <tr key={c.courseId} className={isSelected ? 'row-selected' : ''}>
                <td>
                  <div className="course-code-text">{c.courseCode}</div>
                  <div className="course-name-text">{c.courseName}</div>
                  {c.enrollmentComments && <div className="course-comment-text">{c.enrollmentComments}</div>}
                </td>

                <td>
                  {c.facultyMembers.length === 0 ? (
                    <span className="muted-text">Faculty TBA</span>
                  ) : (
                    <div className="stack-xs">
                      {c.facultyMembers.map((f, idx) => (
                        <div key={`${f.email}-${idx}`} className="faculty-item">
                          <UserCheck size={13} className="inline-icon" />
                          <span>
                            <strong>{f.title}</strong> {f.fullName}
                          </span>
                          <div className="sub-detail">{f.departmentName}</div>
                        </div>
                      ))}
                    </div>
                  )}
                </td>

                <td>
                  {c.scheduleSlots.length === 0 ? (
                    <span className="pill-warning">Unscheduled / Seminar</span>
                  ) : (
                    <div className="stack-xs">
                      {c.scheduleSlots.map((s) => (
                        <div key={s.scheduleId} className="schedule-chip">
                          <MapPin size={12} />
                          <span>
                            <strong>{formatDayName(s.day, true)}</strong> {s.time} · <strong>{s.room}</strong> ({s.building})
                          </span>
                        </div>
                      ))}
                    </div>
                  )}
                </td>

                <td>
                  {c.specialisations.length === 0 ? (
                    <span className="muted-text">General</span>
                  ) : (
                    <div className="badge-list">
                      {c.specialisations.map((sp) => (
                        <span key={sp.specialisationId} className="spec-pill-lg" title={sp.name}>
                          {sp.code} — {sp.name}
                        </span>
                      ))}
                    </div>
                  )}
                </td>

                <td>
                  <div className="credits-pill">{c.credits} Credits</div>
                  <div className="sub-detail">
                    {c.term} · {c.year}
                  </div>
                </td>

                <td className="no-print">
                  <button
                    type="button"
                    className="btn btn-sm btn-secondary"
                    onClick={() => onSelectCourse(c.courseId)}
                  >
                    <Eye size={14} />
                    Inspect
                  </button>
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
};
