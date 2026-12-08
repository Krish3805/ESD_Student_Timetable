import React from 'react';
import { Clock, MapPin, UserCheck, Tag, CalendarX2 } from 'lucide-react';
import type { StudentTimetableEntry } from '../types/erp';
import { formatDayName } from '../utils/formatDay';

const WEEKDAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'] as const;

const COURSE_PALETTE = [
  { bg: '#eef2ff', border: '#6366f1', text: '#312e81' },
  { bg: '#ecfdf5', border: '#10b981', text: '#065f46' },
  { bg: '#f0f9ff', border: '#0284c7', text: '#0c4a6e' },
  { bg: '#fffbeb', border: '#f59e0b', text: '#78350f' },
  { bg: '#fdf2f8', border: '#ec4899', text: '#831843' },
  { bg: '#f5f3ff', border: '#8b5cf6', text: '#4c1d95' },
];

function paletteForCourse(courseId: number) {
  return COURSE_PALETTE[Math.abs(courseId) % COURSE_PALETTE.length];
}

interface WeeklyTimetableGridProps {
  entries: StudentTimetableEntry[];
  selectedCourseId: number | null;
  onSelectCourse: (courseId: number) => void;
}

export const WeeklyTimetableGrid: React.FC<WeeklyTimetableGridProps> = ({
  entries,
  selectedCourseId,
  onSelectCourse,
}) => {
  if (entries.length === 0) {
    return (
      <div className="empty-state">
        <CalendarX2 size={38} className="muted-icon" />
        <h3>No Scheduled Sessions Match</h3>
        <p className="muted-text">
          No scheduled timetable classes match the active filters, or this student has no scheduled courses yet.
        </p>
      </div>
    );
  }

  return (
    <div className="timetable-grid">
      {WEEKDAYS.map((day) => {
        const dayEntries = entries.filter((e) => e.day === day);
        return (
          <div key={day} className="timetable-day-col">
            <div className="timetable-day-header">
              <span>{formatDayName(day)}</span>
              <span className="day-count-pill">{dayEntries.length}</span>
            </div>

            <div className="timetable-day-slots">
              {dayEntries.length === 0 ? (
                <div className="empty-day-slot">No classes</div>
              ) : (
                dayEntries.map((slot) => {
                  const palette = paletteForCourse(slot.courseId);
                  const isActive = selectedCourseId === slot.courseId;
                  return (
                    <button
                      type="button"
                      key={slot.scheduleId}
                      onClick={() => onSelectCourse(slot.courseId)}
                      className={`slot-card ${isActive ? 'slot-card-selected' : ''}`}
                      style={{
                        backgroundColor: palette.bg,
                        borderLeftColor: palette.border,
                      }}
                    >
                      <div className="slot-time" style={{ color: palette.text }}>
                        <Clock size={13} />
                        <span>{slot.time}</span>
                      </div>

                      <div className="slot-course-code" style={{ color: palette.text }}>
                        {slot.courseCode}
                      </div>
                      <div className="slot-course-name">{slot.courseName}</div>

                      <div className="slot-meta-row">
                        <MapPin size={13} />
                        <span>
                          Room <strong>{slot.room}</strong> · {slot.building}
                        </span>
                      </div>

                      <div className="slot-meta-row">
                        <UserCheck size={13} />
                        <span>{slot.facultyNames.length > 0 ? slot.facultyNames.join(', ') : 'Faculty TBA'}</span>
                      </div>

                      {slot.specialisations.length > 0 && (
                        <div className="slot-specs">
                          <Tag size={12} />
                          {slot.specialisations.map((sp) => (
                            <span key={sp.specialisationId} className="spec-pill">
                              {sp.code}
                            </span>
                          ))}
                        </div>
                      )}
                    </button>
                  );
                })
              )}
            </div>
          </div>
        );
      })}
    </div>
  );
};
