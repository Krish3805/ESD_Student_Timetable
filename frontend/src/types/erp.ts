export type Role = 'ADMIN' | 'STUDENT';

export interface AuthStatusResponse {
  googleOAuthConfigured: boolean;
  message: string;
}

export interface UserProfile {
  userId: number;
  email: string;
  fullName: string;
  role: Role;
  active: boolean;
  studentId: number | null;
  rollNumber: string | null;
  domainLabel: string | null;
  primarySpecialisation: string | null;
}

export interface FacultySummary {
  employeeId: number | null;
  fullName: string;
  title: string;
  email: string;
  departmentName: string;
}

export interface SpecialisationSummary {
  specialisationId: number;
  code: string;
  name: string;
  description: string | null;
  year: number;
  creditsRequired: number;
}

export interface DomainSummary {
  domainId: number;
  program: string;
  batch: string;
  qualification: string;
}

export interface ScheduleSlot {
  scheduleId: number;
  day: string;
  time: string;
  room: string;
  building: string;
}

export interface StudentProfileSummary {
  studentId: number;
  rollNumber: string;
  fullName: string;
  email: string;
  cgpa: number;
  totalCredits: number;
  graduationYear: number;
  program: string;
  batch: string;
  qualification: string;
  primarySpecialisationCode: string | null;
  primarySpecialisationName: string | null;
}

export interface StudentCourseDetail {
  enrollmentId: number | null;
  courseId: number;
  courseCode: string;
  courseName: string;
  description: string | null;
  year: number;
  term: string;
  credits: number;
  capacity: number;
  enrolledCount: number;
  enrollmentComments: string | null;
  facultyMembers: FacultySummary[];
  specialisations: SpecialisationSummary[];
  eligibleDomains: DomainSummary[];
  scheduleSlots: ScheduleSlot[];
}

export interface StudentTimetableEntry {
  scheduleId: number;
  courseId: number;
  courseCode: string;
  courseName: string;
  day: string;
  time: string;
  room: string;
  building: string;
  credits: number;
  year: number;
  term: string;
  facultyNames: string[];
  specialisations: SpecialisationSummary[];
}

export interface StudentTimetableResponse {
  student: StudentProfileSummary;
  selectedCourseCount: number;
  totalEnrolledCredits: number;
  scheduledSessionCount: number;
  selectedCourses: StudentCourseDetail[];
  timetableEntries: StudentTimetableEntry[];
  unscheduledCourses: StudentCourseDetail[];
}

export interface AdminCatalogCourse {
  courseId: number;
  courseCode: string;
  name: string;
  description: string | null;
  year: number;
  term: string;
  credits: number;
  capacity: number;
  enrolledCount: number;
  facultyMembers: FacultySummary[];
  specialisations: SpecialisationSummary[];
  eligibleDomains: DomainSummary[];
  scheduleSlots: ScheduleSlot[];
}

export interface AdminEnrollmentSummary {
  enrollmentId: number;
  studentId: number;
  rollNumber: string;
  studentName: string;
  courseId: number;
  courseCode: string;
  courseName: string;
  comments: string | null;
}

export interface AdminOverview {
  students: StudentProfileSummary[];
  courses: AdminCatalogCourse[];
  faculty: FacultySummary[];
  specialisations: SpecialisationSummary[];
  enrollments: AdminEnrollmentSummary[];
  userAccounts: UserProfile[];
}

export interface ApiErrorPayload {
  timestamp?: string;
  status: number;
  error: string;
  code: string;
  message: string;
  path?: string;
  fieldErrors?: Record<string, string>;
}
