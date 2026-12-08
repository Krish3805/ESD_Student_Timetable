import React, { useCallback, useEffect, useMemo, useState } from 'react';
import {
  BookOpen,
  CalendarDays,
  Clock,
  Download,
  Filter,
  GraduationCap,
  Layers,
  Printer,
  Search,
  Sparkles,
  AlertCircle,
} from 'lucide-react';
import { apiFetch, formatApiError } from '../api/client';
import { CourseDetailDrawer } from '../components/CourseDetailDrawer';
import { CourseDetailsTable } from '../components/CourseDetailsTable';
import { Navbar } from '../components/Navbar';
import { WeeklyTimetableGrid } from '../components/WeeklyTimetableGrid';
import type { StudentCourseDetail, StudentTimetableResponse } from '../types/erp';
import { formatDayName } from '../utils/formatDay';

type ViewMode = 'BOTH' | 'GRID' | 'LIST';

export const StudentTimetablePage: React.FC = () => {
  const [data, setData] = useState<StudentTimetableResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [viewMode, setViewMode] = useState<ViewMode>('BOTH');
  const [dayFilter, setDayFilter] = useState<string>('ALL');
  const [specFilter, setSpecFilter] = useState<string>('ALL');
  const [searchQuery, setSearchQuery] = useState<string>('');

  const [selectedCourseId, setSelectedCourseId] = useState<number | null>(null);
  const [drawerCourse, setDrawerCourse] = useState<StudentCourseDetail | null>(null);
  const [drawerLoading, setDrawerLoading] = useState(false);
  const [drawerError, setDrawerError] = useState<string | null>(null);

  const fetchTimetable = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await apiFetch<StudentTimetableResponse>('/api/student/timetable');
      setData(response);
    } catch (err) {
      setError(formatApiError(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void fetchTimetable();
  }, [fetchTimetable]);

  const handleInspectCourse = async (courseId: number) => {
    setSelectedCourseId(courseId);
    setDrawerLoading(true);
    setDrawerError(null);
    try {
      const detail = await apiFetch<StudentCourseDetail>(`/api/student/courses/${courseId}`);
      setDrawerCourse(detail);
    } catch (err) {
      setDrawerCourse(null);
      setDrawerError(formatApiError(err));
    } finally {
      setDrawerLoading(false);
    }
  };

  const closeDrawer = () => {
    setSelectedCourseId(null);
    setDrawerCourse(null);
    setDrawerError(null);
  };

  const availableSpecs = useMemo(() => {
    if (!data) return [];
    const map = new Map<string, string>();
    data.selectedCourses.forEach((course) => {
      course.specialisations.forEach((sp) => {
        map.set(sp.code, sp.name);
      });
    });
    return Array.from(map.entries()).map(([code, name]) => ({ code, name }));
  }, [data]);

  const filteredEntries = useMemo(() => {
    if (!data) return [];
    const q = searchQuery.trim().toLowerCase();
    return data.timetableEntries.filter((entry) => {
      if (dayFilter !== 'ALL' && entry.day !== dayFilter) return false;
      if (specFilter !== 'ALL' && !entry.specialisations.some((sp) => sp.code === specFilter)) return false;
      if (!q) return true;
      return (
        entry.courseCode.toLowerCase().includes(q) ||
        entry.courseName.toLowerCase().includes(q) ||
        entry.room.toLowerCase().includes(q) ||
        entry.building.toLowerCase().includes(q) ||
        entry.facultyNames.some((f) => f.toLowerCase().includes(q))
      );
    });
  }, [data, dayFilter, specFilter, searchQuery]);

  const filteredCourses = useMemo(() => {
    if (!data) return [];
    const q = searchQuery.trim().toLowerCase();
    return data.selectedCourses.filter((course) => {
      if (dayFilter !== 'ALL' && !course.scheduleSlots.some((s) => s.day === dayFilter)) return false;
      if (specFilter !== 'ALL' && !course.specialisations.some((sp) => sp.code === specFilter)) return false;
      if (!q) return true;
      return (
        course.courseCode.toLowerCase().includes(q) ||
        course.courseName.toLowerCase().includes(q) ||
        course.facultyMembers.some((f) => f.fullName.toLowerCase().includes(q)) ||
        course.scheduleSlots.some((s) => s.room.toLowerCase().includes(q) || s.building.toLowerCase().includes(q))
      );
    });
  }, [data, dayFilter, specFilter, searchQuery]);

  const exportCsv = () => {
    if (!data) return;
    const headers = ['Course Code', 'Course Name', 'Day', 'Time', 'Room', 'Building', 'Faculty', 'Specialisations', 'Credits', 'Term'];
    const rows = filteredEntries.map((e) => [
      e.courseCode,
      e.courseName,
      formatDayName(e.day),
      e.time,
      e.room,
      e.building,
      e.facultyNames.join('; '),
      e.specialisations.map((s) => s.code).join('; '),
      String(e.credits),
      `${e.term} ${e.year}`,
    ]);
    const csvContent = [headers, ...rows]
      .map((row) => row.map((cell) => `"${cell.replace(/"/g, '""')}"`).join(','))
      .join('\n');
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `${data.student.rollNumber}_timetable.csv`;
    link.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="page-shell">
      <Navbar />

      <main className="main-container">
        {loading && (
          <div className="centered-block">
            <div className="spinner" />
            <p className="muted-text">Loading your selected courses and timetable...</p>
          </div>
        )}

        {error && (
          <div className="alert alert-error">
            <AlertCircle size={18} />
            <div>{error}</div>
          </div>
        )}

        {!loading && !error && data && (
          <>
            <section className="profile-banner card">
              <div className="profile-banner-left">
                <div className="avatar-circle">
                  {data.student.fullName
                    .split(' ')
                    .map((n) => n[0])
                    .slice(0, 2)
                    .join('')}
                </div>
                <div>
                  <div className="eyebrow">Student Academic Profile</div>
                  <h1>{data.student.fullName}</h1>
                  <div className="profile-tags">
                    <span className="tag-chip">
                      <GraduationCap size={14} /> {data.student.rollNumber}
                    </span>
                    <span className="tag-chip">
                      {data.student.program} · Batch {data.student.batch}
                    </span>
                    {data.student.primarySpecialisationCode && (
                      <span className="tag-chip tag-chip-accent">
                        <Sparkles size={14} /> Track: {data.student.primarySpecialisationCode} — {data.student.primarySpecialisationName}
                      </span>
                    )}
                    <span className="tag-chip">CGPA {data.student.cgpa}</span>
                    <span className="tag-chip">Graduating {data.student.graduationYear}</span>
                  </div>
                </div>
              </div>

              <div className="profile-actions no-print">
                <button type="button" className="btn btn-secondary btn-sm" onClick={exportCsv} disabled={filteredEntries.length === 0}>
                  <Download size={15} />
                  Export CSV
                </button>
                <button type="button" className="btn btn-primary btn-sm" onClick={() => window.print()}>
                  <Printer size={15} />
                  Print Timetable
                </button>
              </div>
            </section>

            <section className="kpi-grid">
              <div className="kpi-card">
                <div className="kpi-icon kpi-indigo">
                  <BookOpen size={20} />
                </div>
                <div>
                  <div className="kpi-value">{data.selectedCourseCount}</div>
                  <div className="kpi-label">Selected Courses</div>
                </div>
              </div>

              <div className="kpi-card">
                <div className="kpi-icon kpi-teal">
                  <CalendarDays size={20} />
                </div>
                <div>
                  <div className="kpi-value">{data.scheduledSessionCount}</div>
                  <div className="kpi-label">Weekly Sessions</div>
                </div>
              </div>

              <div className="kpi-card">
                <div className="kpi-icon kpi-amber">
                  <Clock size={20} />
                </div>
                <div>
                  <div className="kpi-value">{data.totalEnrolledCredits}</div>
                  <div className="kpi-label">Enrolled Credits</div>
                </div>
              </div>

              <div className="kpi-card">
                <div className="kpi-icon kpi-violet">
                  <Layers size={20} />
                </div>
                <div>
                  <div className="kpi-value">{availableSpecs.length}</div>
                  <div className="kpi-label">Specialisations Covered</div>
                </div>
              </div>
            </section>

            <section className="toolbar card no-print">
              <div className="segmented-tabs">
                <button
                  type="button"
                  className={viewMode === 'BOTH' ? 'seg-btn active' : 'seg-btn'}
                  onClick={() => setViewMode('BOTH')}
                >
                  Combined View
                </button>
                <button
                  type="button"
                  className={viewMode === 'GRID' ? 'seg-btn active' : 'seg-btn'}
                  onClick={() => setViewMode('GRID')}
                >
                  Weekly Grid
                </button>
                <button
                  type="button"
                  className={viewMode === 'LIST' ? 'seg-btn active' : 'seg-btn'}
                  onClick={() => setViewMode('LIST')}
                >
                  Course Details Table
                </button>
              </div>

              <div className="filter-controls">
                <div className="input-with-icon">
                  <Search size={15} />
                  <input
                    type="text"
                    placeholder="Search course, faculty, or room..."
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                  />
                </div>

                <div className="select-with-icon">
                  <Filter size={14} />
                  <select value={dayFilter} onChange={(e) => setDayFilter(e.target.value)} aria-label="Filter by day">
                    <option value="ALL">All Days (Mon–Sat)</option>
                    <option value="MONDAY">Monday</option>
                    <option value="TUESDAY">Tuesday</option>
                    <option value="WEDNESDAY">Wednesday</option>
                    <option value="THURSDAY">Thursday</option>
                    <option value="FRIDAY">Friday</option>
                    <option value="SATURDAY">Saturday</option>
                  </select>
                </div>

                <select
                  value={specFilter}
                  onChange={(e) => setSpecFilter(e.target.value)}
                  className="select-plain"
                  aria-label="Filter by specialisation"
                >
                  <option value="ALL">All Specialisations</option>
                  {availableSpecs.map((sp) => (
                    <option key={sp.code} value={sp.code}>
                      {sp.code} — {sp.name}
                    </option>
                  ))}
                </select>
              </div>
            </section>

            {(viewMode === 'BOTH' || viewMode === 'GRID') && (
              <section className="card section-card">
                <div className="section-header">
                  <div>
                    <h2>Weekly Class Schedule</h2>
                    <p className="muted-text">Click any timetable block to inspect complete Faculty, Room, Building, and Specialisation details.</p>
                  </div>
                </div>
                <WeeklyTimetableGrid
                  entries={filteredEntries}
                  selectedCourseId={selectedCourseId}
                  onSelectCourse={handleInspectCourse}
                />
              </section>
            )}

            {data.unscheduledCourses.length > 0 && (
              <section className="alert alert-info">
                <AlertCircle size={18} />
                <div>
                  <strong>Unscheduled / Advisory Courses Selected:</strong>{' '}
                  {data.unscheduledCourses.map((c) => `${c.courseCode} (${c.courseName})`).join(', ')} — included in your Course Details list below with faculty &amp; specialization metadata.
                </div>
              </section>
            )}

            {(viewMode === 'BOTH' || viewMode === 'LIST') && (
              <section className="card section-card">
                <div className="section-header">
                  <div>
                    <h2>Selected Courses &amp; Complete Details</h2>
                    <p className="muted-text">Faculty instructors, assigned rooms, specializations, and credit breakdown for all selected courses.</p>
                  </div>
                </div>
                <CourseDetailsTable
                  courses={filteredCourses}
                  selectedCourseId={selectedCourseId}
                  onSelectCourse={handleInspectCourse}
                />
              </section>
            )}
          </>
        )}
      </main>

      <CourseDetailDrawer
        course={drawerCourse}
        loading={drawerLoading}
        error={drawerError}
        onClose={closeDrawer}
      />
    </div>
  );
};
