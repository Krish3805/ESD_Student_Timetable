import React, { useCallback, useEffect, useState } from 'react';
import {
  AlertCircle,
  BookOpen,
  CalendarClock,
  CheckCircle2,
  GraduationCap,
  Plus,
  ShieldCheck,
  Trash2,
  UserPlus,
  Users,
} from 'lucide-react';
import { apiFetch, formatApiError } from '../api/client';
import { CourseDetailDrawer } from '../components/CourseDetailDrawer';
import { CourseDetailsTable } from '../components/CourseDetailsTable';
import { Navbar } from '../components/Navbar';
import { WeeklyTimetableGrid } from '../components/WeeklyTimetableGrid';
import type {
  AdminOverview,
  Role,
  StudentCourseDetail,
  StudentTimetableResponse,
} from '../types/erp';
import { formatDayName } from '../utils/formatDay';

type AdminTab = 'TIMETABLES' | 'ENROLLMENTS' | 'SCHEDULES' | 'CATALOG' | 'USERS';

export const AdminDashboardPage: React.FC = () => {
  const [overview, setOverview] = useState<AdminOverview | null>(null);
  const [loading, setLoading] = useState(true);
  const [tab, setTab] = useState<AdminTab>('TIMETABLES');

  const [bannerError, setBannerError] = useState<string | null>(null);
  const [bannerSuccess, setBannerSuccess] = useState<string | null>(null);

  // Student timetable inspector
  const [selectedStudentId, setSelectedStudentId] = useState<number | ''>('');
  const [studentTimetable, setStudentTimetable] = useState<StudentTimetableResponse | null>(null);
  const [timetableLoading, setTimetableLoading] = useState(false);

  // Course detail drawer
  const [drawerCourseId, setDrawerCourseId] = useState<number | null>(null);
  const [drawerCourse, setDrawerCourse] = useState<StudentCourseDetail | null>(null);
  const [drawerLoading, setDrawerLoading] = useState(false);
  const [drawerError, setDrawerError] = useState<string | null>(null);

  // Enrollment form
  const [enrollStudentId, setEnrollStudentId] = useState<number | ''>('');
  const [enrollCourseId, setEnrollCourseId] = useState<number | ''>('');
  const [enrollComments, setEnrollComments] = useState('');

  // Schedule form
  const [schedCourseId, setSchedCourseId] = useState<number | ''>('');
  const [schedDay, setSchedDay] = useState('MONDAY');
  const [schedTime, setSchedTime] = useState('16:00 - 17:30');
  const [schedRoom, setSchedRoom] = useState('C-205');
  const [schedBuilding, setSchedBuilding] = useState('Ramanujan Block');

  // Faculty assignment form
  const [assignFacultyId, setAssignFacultyId] = useState<number | ''>('');
  const [assignCourseId, setAssignCourseId] = useState<number | ''>('');

  // User provisioning form
  const [newUserEmail, setNewUserEmail] = useState('');
  const [newUserName, setNewUserName] = useState('');
  const [newUserRole, setNewUserRole] = useState<Role>('STUDENT');
  const [newUserStudentId, setNewUserStudentId] = useState<number | ''>('');

  const clearFeedback = () => {
    setBannerError(null);
    setBannerSuccess(null);
  };

  const loadStudentTimetable = useCallback(async (studentId: number) => {
    setTimetableLoading(true);
    try {
      const res = await apiFetch<StudentTimetableResponse>(`/api/admin/students/${studentId}/timetable`);
      setStudentTimetable(res);
    } catch (err) {
      setBannerError(formatApiError(err));
    } finally {
      setTimetableLoading(false);
    }
  }, []);

  const loadOverview = useCallback(async () => {
    setLoading(true);
    try {
      const data = await apiFetch<AdminOverview>('/api/admin/overview');
      setOverview(data);
      if (data.students.length > 0 && selectedStudentId === '') {
        const firstId = data.students[0].studentId;
        setSelectedStudentId(firstId);
        void loadStudentTimetable(firstId);
      }
      if (data.students.length > 0 && enrollStudentId === '') {
        setEnrollStudentId(data.students[0].studentId);
      }
      if (data.courses.length > 0) {
        if (enrollCourseId === '') setEnrollCourseId(data.courses[0].courseId);
        if (schedCourseId === '') setSchedCourseId(data.courses[0].courseId);
        if (assignCourseId === '') setAssignCourseId(data.courses[0].courseId);
      }
      if (data.faculty.length > 0 && assignFacultyId === '' && data.faculty[0].employeeId) {
        setAssignFacultyId(data.faculty[0].employeeId);
      }
    } catch (err) {
      setBannerError(formatApiError(err));
    } finally {
      setLoading(false);
    }
  }, [assignCourseId, assignFacultyId, enrollCourseId, enrollStudentId, loadStudentTimetable, schedCourseId, selectedStudentId]);

  useEffect(() => {
    void loadOverview();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleInspectCourse = async (courseId: number) => {
    setDrawerCourseId(courseId);
    setDrawerLoading(true);
    setDrawerError(null);
    try {
      const detail = await apiFetch<StudentCourseDetail>(`/api/admin/courses/${courseId}`);
      setDrawerCourse(detail);
    } catch (err) {
      setDrawerCourse(null);
      setDrawerError(formatApiError(err));
    } finally {
      setDrawerLoading(false);
    }
  };

  const handleStudentChange = (studentId: number) => {
    setSelectedStudentId(studentId);
    void loadStudentTimetable(studentId);
  };

  const handleEnrollSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    clearFeedback();
    try {
      const created = await apiFetch<{ studentName: string; courseCode: string }>('/api/admin/enrollments', {
        method: 'POST',
        body: JSON.stringify({
          studentId: Number(enrollStudentId),
          courseId: Number(enrollCourseId),
          comments: enrollComments || null,
        }),
      });
      setBannerSuccess(`Enrolled ${created.studentName} in ${created.courseCode}.`);
      setEnrollComments('');
      await loadOverview();
      if (selectedStudentId) {
        await loadStudentTimetable(Number(selectedStudentId));
      }
    } catch (err) {
      setBannerError(formatApiError(err));
    }
  };

  const handleRemoveEnrollment = async (enrollmentId: number) => {
    clearFeedback();
    try {
      await apiFetch(`/api/admin/enrollments/${enrollmentId}`, { method: 'DELETE' });
      setBannerSuccess(`Removed enrollment #${enrollmentId}.`);
      await loadOverview();
      if (selectedStudentId) {
        await loadStudentTimetable(Number(selectedStudentId));
      }
    } catch (err) {
      setBannerError(formatApiError(err));
    }
  };

  const handleCreateSchedule = async (e: React.FormEvent) => {
    e.preventDefault();
    clearFeedback();
    try {
      await apiFetch('/api/admin/schedules', {
        method: 'POST',
        body: JSON.stringify({
          courseId: Number(schedCourseId),
          day: schedDay,
          time: schedTime,
          room: schedRoom,
          building: schedBuilding,
        }),
      });
      setBannerSuccess(`Added schedule slot ${schedDay} ${schedTime} in ${schedRoom} (${schedBuilding}).`);
      await loadOverview();
      if (selectedStudentId) {
        await loadStudentTimetable(Number(selectedStudentId));
      }
    } catch (err) {
      setBannerError(formatApiError(err));
    }
  };

  const handleDeleteSchedule = async (scheduleId: number) => {
    clearFeedback();
    try {
      await apiFetch(`/api/admin/schedules/${scheduleId}`, { method: 'DELETE' });
      setBannerSuccess(`Deleted schedule slot #${scheduleId}.`);
      await loadOverview();
      if (selectedStudentId) {
        await loadStudentTimetable(Number(selectedStudentId));
      }
    } catch (err) {
      setBannerError(formatApiError(err));
    }
  };

  const handleAssignFaculty = async (e: React.FormEvent) => {
    e.preventDefault();
    clearFeedback();
    try {
      const res = await apiFetch<{ facultyName: string; courseCode: string }>('/api/admin/faculty-courses', {
        method: 'POST',
        body: JSON.stringify({
          employeeId: Number(assignFacultyId),
          courseId: Number(assignCourseId),
        }),
      });
      setBannerSuccess(`Assigned ${res.facultyName} to ${res.courseCode}.`);
      await loadOverview();
    } catch (err) {
      setBannerError(formatApiError(err));
    }
  };

  const handleCreateUser = async (e: React.FormEvent) => {
    e.preventDefault();
    clearFeedback();
    try {
      const created = await apiFetch<{ email: string; role: Role }>('/api/admin/users', {
        method: 'POST',
        body: JSON.stringify({
          email: newUserEmail,
          fullName: newUserName,
          role: newUserRole,
          studentId: newUserRole === 'STUDENT' && newUserStudentId !== '' ? Number(newUserStudentId) : null,
        }),
      });
      setBannerSuccess(`Provisioned ${created.role} OAuth account for ${created.email}.`);
      setNewUserEmail('');
      setNewUserName('');
      setNewUserStudentId('');
      await loadOverview();
    } catch (err) {
      setBannerError(formatApiError(err));
    }
  };

  const handleToggleActive = async (userId: number, currentRole: Role, currentActive: boolean, studentId: number | null) => {
    clearFeedback();
    try {
      await apiFetch(`/api/admin/users/${userId}`, {
        method: 'PATCH',
        body: JSON.stringify({
          role: currentRole,
          active: !currentActive,
          studentId,
        }),
      });
      setBannerSuccess(`Updated status for user #${userId}.`);
      await loadOverview();
    } catch (err) {
      setBannerError(formatApiError(err));
    }
  };

  return (
    <div className="page-shell">
      <Navbar />

      <main className="main-container">
        <section className="admin-hero card">
          <div>
            <div className="eyebrow">Academic ERP · Administrator Console</div>
            <h1>Student Timetable &amp; RBAC Administration</h1>
            <p className="muted-text">
              Inspect any student&apos;s timetable, manage selected course enrollments with automatic clash &amp; capacity
              validation, configure room schedules, and govern Google OAuth RBAC accounts.
            </p>
          </div>
          {overview && (
            <div className="admin-stat-pills">
              <span className="tag-chip">{overview.students.length} Students</span>
              <span className="tag-chip">{overview.courses.length} Courses</span>
              <span className="tag-chip">{overview.enrollments.length} Enrollments</span>
              <span className="tag-chip">{overview.userAccounts.length} OAuth Accounts</span>
            </div>
          )}
        </section>

        {bannerError && (
          <div className="alert alert-error">
            <AlertCircle size={18} />
            <div>{bannerError}</div>
          </div>
        )}

        {bannerSuccess && (
          <div className="alert alert-success">
            <CheckCircle2 size={18} />
            <div>{bannerSuccess}</div>
          </div>
        )}

        <div className="admin-tabs no-print">
          <button type="button" className={tab === 'TIMETABLES' ? 'tab-btn active' : 'tab-btn'} onClick={() => setTab('TIMETABLES')}>
            <GraduationCap size={16} /> Student Timetables
          </button>
          <button type="button" className={tab === 'ENROLLMENTS' ? 'tab-btn active' : 'tab-btn'} onClick={() => setTab('ENROLLMENTS')}>
            <Users size={16} /> Course Selections ({overview?.enrollments.length ?? 0})
          </button>
          <button type="button" className={tab === 'SCHEDULES' ? 'tab-btn active' : 'tab-btn'} onClick={() => setTab('SCHEDULES')}>
            <CalendarClock size={16} /> Schedules &amp; Rooms
          </button>
          <button type="button" className={tab === 'CATALOG' ? 'tab-btn active' : 'tab-btn'} onClick={() => setTab('CATALOG')}>
            <BookOpen size={16} /> Courses &amp; Faculty
          </button>
          <button type="button" className={tab === 'USERS' ? 'tab-btn active' : 'tab-btn'} onClick={() => setTab('USERS')}>
            <ShieldCheck size={16} /> OAuth RBAC Users
          </button>
        </div>

        {loading && (
          <div className="centered-block">
            <div className="spinner" />
            <p className="muted-text">Loading Academic ERP admin data...</p>
          </div>
        )}

        {!loading && overview && tab === 'TIMETABLES' && (
          <section className="card section-card">
            <div className="section-header">
              <div>
                <h2>Inspect Student Timetable</h2>
                <p className="muted-text">Select a student (including Riya Verma with 0 selected courses) to preview their live timetable.</p>
              </div>
              <select
                className="select-plain"
                value={selectedStudentId}
                onChange={(e) => handleStudentChange(Number(e.target.value))}
                aria-label="Select student to inspect"
              >
                {overview.students.map((s) => (
                  <option key={s.studentId} value={s.studentId}>
                    {s.rollNumber} — {s.fullName} ({s.email})
                  </option>
                ))}
              </select>
            </div>

            {timetableLoading && (
              <div className="centered-block">
                <div className="spinner" />
              </div>
            )}

            {!timetableLoading && studentTimetable && (
              <div className="stack-lg">
                <div className="profile-tags">
                  <span className="tag-chip">{studentTimetable.student.program} ({studentTimetable.student.batch})</span>
                  <span className="tag-chip">{studentTimetable.selectedCourseCount} Selected Courses</span>
                  <span className="tag-chip">{studentTimetable.totalEnrolledCredits} Credits</span>
                  <span className="tag-chip">{studentTimetable.scheduledSessionCount} Weekly Sessions</span>
                </div>

                <WeeklyTimetableGrid
                  entries={studentTimetable.timetableEntries}
                  selectedCourseId={drawerCourseId}
                  onSelectCourse={handleInspectCourse}
                />

                <CourseDetailsTable
                  courses={studentTimetable.selectedCourses}
                  selectedCourseId={drawerCourseId}
                  onSelectCourse={handleInspectCourse}
                />
              </div>
            )}
          </section>
        )}

        {!loading && overview && tab === 'ENROLLMENTS' && (
          <div className="grid-two-col">
            <section className="card section-card">
              <h2>Enroll Student in Course</h2>
              <p className="muted-text">
                Validates duplicate enrollment (<code>409 ALREADY_ENROLLED</code>), course capacity (<code>409 COURSE_CAPACITY_EXCEEDED</code>),
                and student timetable overlaps (<code>409 STUDENT_TIME_CONFLICT</code>).
              </p>

              <form onSubmit={handleEnrollSubmit} className="form-stack">
                <label className="field">
                  <span>Student</span>
                  <select value={enrollStudentId} onChange={(e) => setEnrollStudentId(Number(e.target.value))} required>
                    {overview.students.map((s) => (
                      <option key={s.studentId} value={s.studentId}>
                        {s.rollNumber} — {s.fullName}
                      </option>
                    ))}
                  </select>
                </label>

                <label className="field">
                  <span>Course</span>
                  <select value={enrollCourseId} onChange={(e) => setEnrollCourseId(Number(e.target.value))} required>
                    {overview.courses.map((c) => (
                      <option key={c.courseId} value={c.courseId}>
                        {c.courseCode} — {c.name} ({c.enrolledCount}/{c.capacity})
                      </option>
                    ))}
                  </select>
                </label>

                <label className="field">
                  <span>Selection Comments (Optional)</span>
                  <input
                    type="text"
                    value={enrollComments}
                    onChange={(e) => setEnrollComments(e.target.value)}
                    placeholder="e.g., TS-CS Core Elective"
                  />
                </label>

                <button type="submit" className="btn btn-primary">
                  <Plus size={16} /> Enroll Student
                </button>
              </form>
            </section>

            <section className="card section-card">
              <h2>Active Course Selections</h2>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Student</th>
                      <th>Course</th>
                      <th>Comments</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {overview.enrollments.map((en) => (
                      <tr key={en.enrollmentId}>
                        <td>
                          <strong>{en.rollNumber}</strong>
                          <div className="sub-detail">{en.studentName}</div>
                        </td>
                        <td>
                          <strong>{en.courseCode}</strong>
                          <div className="sub-detail">{en.courseName}</div>
                        </td>
                        <td>{en.comments ?? <span className="muted-text">—</span>}</td>
                        <td>
                          <button
                            type="button"
                            className="btn btn-sm btn-danger-outline"
                            onClick={() => void handleRemoveEnrollment(en.enrollmentId)}
                          >
                            <Trash2 size={14} /> Drop
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </section>
          </div>
        )}

        {!loading && overview && tab === 'SCHEDULES' && (
          <div className="grid-two-col">
            <section className="card section-card">
              <h2>Add Course Schedule Slot</h2>
              <p className="muted-text">
                Enforces room/building clash detection, faculty clash detection, and enrolled student clash detection.
              </p>

              <form onSubmit={handleCreateSchedule} className="form-stack">
                <label className="field">
                  <span>Course</span>
                  <select value={schedCourseId} onChange={(e) => setSchedCourseId(Number(e.target.value))} required>
                    {overview.courses.map((c) => (
                      <option key={c.courseId} value={c.courseId}>
                        {c.courseCode} — {c.name}
                      </option>
                    ))}
                  </select>
                </label>

                <label className="field">
                  <span>Day (Mon–Sat)</span>
                  <select value={schedDay} onChange={(e) => setSchedDay(e.target.value)}>
                    <option value="MONDAY">Monday</option>
                    <option value="TUESDAY">Tuesday</option>
                    <option value="WEDNESDAY">Wednesday</option>
                    <option value="THURSDAY">Thursday</option>
                    <option value="FRIDAY">Friday</option>
                    <option value="SATURDAY">Saturday</option>
                    <option value="SUNDAY">Sunday (Test 400 Invalid Day)</option>
                  </select>
                </label>

                <label className="field">
                  <span>Time (HH:mm - HH:mm)</span>
                  <input type="text" value={schedTime} onChange={(e) => setSchedTime(e.target.value)} required />
                </label>

                <div className="form-row-2">
                  <label className="field">
                    <span>Room Number</span>
                    <input type="text" value={schedRoom} onChange={(e) => setSchedRoom(e.target.value)} required />
                  </label>
                  <label className="field">
                    <span>Building</span>
                    <input type="text" value={schedBuilding} onChange={(e) => setSchedBuilding(e.target.value)} required />
                  </label>
                </div>

                <button type="submit" className="btn btn-primary">
                  <Plus size={16} /> Add Schedule Slot
                </button>
              </form>
            </section>

            <section className="card section-card">
              <h2>Existing Room &amp; Course Slots</h2>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Course</th>
                      <th>Day &amp; Time</th>
                      <th>Room &amp; Building</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {overview.courses.flatMap((c) =>
                      c.scheduleSlots.map((slot) => (
                        <tr key={slot.scheduleId}>
                          <td>
                            <strong>{c.courseCode}</strong>
                            <div className="sub-detail">{c.name}</div>
                          </td>
                          <td>
                            <strong>{formatDayName(slot.day)}</strong>
                            <div className="sub-detail">{slot.time}</div>
                          </td>
                          <td>
                            <strong>{slot.room}</strong>
                            <div className="sub-detail">{slot.building}</div>
                          </td>
                          <td>
                            <button
                              type="button"
                              className="btn btn-sm btn-danger-outline"
                              onClick={() => void handleDeleteSchedule(slot.scheduleId)}
                            >
                              <Trash2 size={14} /> Remove
                            </button>
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </section>
          </div>
        )}

        {!loading && overview && tab === 'CATALOG' && (
          <div className="stack-lg">
            <section className="card section-card">
              <h2>Assign Faculty to Course</h2>
              <form onSubmit={handleAssignFaculty} className="inline-form">
                <select value={assignFacultyId} onChange={(e) => setAssignFacultyId(Number(e.target.value))} required>
                  {overview.faculty.map((f) => (
                    <option key={f.employeeId ?? f.email} value={f.employeeId ?? ''}>
                      {f.title} {f.fullName} ({f.departmentName})
                    </option>
                  ))}
                </select>
                <select value={assignCourseId} onChange={(e) => setAssignCourseId(Number(e.target.value))} required>
                  {overview.courses.map((c) => (
                    <option key={c.courseId} value={c.courseId}>
                      {c.courseCode} — {c.name}
                    </option>
                  ))}
                </select>
                <button type="submit" className="btn btn-primary">
                  <Plus size={16} /> Assign Faculty
                </button>
              </form>
            </section>

            <section className="card section-card">
              <h2>Full Course Catalog</h2>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Course</th>
                      <th>Faculty</th>
                      <th>Specialisations</th>
                      <th>Rooms &amp; Schedule</th>
                      <th>Capacity</th>
                    </tr>
                  </thead>
                  <tbody>
                    {overview.courses.map((c) => (
                      <tr key={c.courseId}>
                        <td>
                          <strong>{c.courseCode}</strong>
                          <div className="sub-detail">{c.name}</div>
                        </td>
                        <td>
                          {c.facultyMembers.map((f) => `${f.title} ${f.fullName}`).join(', ') || 'TBA'}
                        </td>
                        <td>
                          <div className="badge-list">
                            {c.specialisations.map((s) => (
                              <span key={s.specialisationId} className="spec-pill">
                                {s.code}
                              </span>
                            ))}
                          </div>
                        </td>
                        <td>
                          {c.scheduleSlots.length === 0
                            ? 'Unscheduled'
                            : c.scheduleSlots.map((s) => `${formatDayName(s.day, true)} ${s.time} (${s.room})`).join('; ')}
                        </td>
                        <td>
                          {c.enrolledCount} / {c.capacity}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </section>
          </div>
        )}

        {!loading && overview && tab === 'USERS' && (
          <div className="grid-two-col">
            <section className="card section-card">
              <h2>Provision Google OAuth User</h2>
              <form onSubmit={handleCreateUser} className="form-stack">
                <label className="field">
                  <span>Google Email</span>
                  <input
                    type="email"
                    value={newUserEmail}
                    onChange={(e) => setNewUserEmail(e.target.value)}
                    placeholder="student@gmail.com"
                    required
                  />
                </label>

                <label className="field">
                  <span>Full Name</span>
                  <input
                    type="text"
                    value={newUserName}
                    onChange={(e) => setNewUserName(e.target.value)}
                    placeholder="Full Name"
                    required
                  />
                </label>

                <label className="field">
                  <span>RBAC Role</span>
                  <select value={newUserRole} onChange={(e) => setNewUserRole(e.target.value as Role)}>
                    <option value="STUDENT">STUDENT (Normal User)</option>
                    <option value="ADMIN">ADMIN</option>
                  </select>
                </label>

                {newUserRole === 'STUDENT' && (
                  <label className="field">
                    <span>Linked Student Profile</span>
                    <select
                      value={newUserStudentId}
                      onChange={(e) => setNewUserStudentId(e.target.value ? Number(e.target.value) : '')}
                    >
                      <option value="">-- Select Student --</option>
                      {overview.students.map((s) => (
                        <option key={s.studentId} value={s.studentId}>
                          {s.rollNumber} — {s.fullName}
                        </option>
                      ))}
                    </select>
                  </label>
                )}

                <button type="submit" className="btn btn-primary">
                  <UserPlus size={16} /> Provision OAuth User
                </button>
              </form>
            </section>

            <section className="card section-card">
              <h2>Registered OAuth Accounts</h2>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>User</th>
                      <th>Role</th>
                      <th>Linked Student</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {overview.userAccounts.map((u) => (
                      <tr key={u.userId}>
                        <td>
                          <strong>{u.fullName}</strong>
                          <div className="sub-detail">{u.email}</div>
                        </td>
                        <td>
                          <span className={`role-badge ${u.role === 'ADMIN' ? 'role-admin' : 'role-student'}`}>
                            {u.role}
                          </span>
                        </td>
                        <td>{u.rollNumber ?? <span className="muted-text">—</span>}</td>
                        <td>
                          <button
                            type="button"
                            className={`btn btn-sm ${u.active ? 'btn-secondary' : 'btn-danger-outline'}`}
                            onClick={() => void handleToggleActive(u.userId, u.role, u.active, u.studentId)}
                          >
                            {u.active ? 'Active (Disable)' : 'Disabled (Enable)'}
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </section>
          </div>
        )}
      </main>

      <CourseDetailDrawer
        course={drawerCourse}
        loading={drawerLoading}
        error={drawerError}
        onClose={() => {
          setDrawerCourseId(null);
          setDrawerCourse(null);
          setDrawerError(null);
        }}
      />
    </div>
  );
};
