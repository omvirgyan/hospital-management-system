import { lazy, Suspense } from 'react';
import { Navigate, Route, Routes, useLocation } from 'react-router-dom';
import { useAuth } from './AuthProvider.jsx';
import { ThemeProvider } from './theme.jsx';
import { AppShell, Loader, Notice } from '../components/ui.jsx';
import '../pages/admin-workspace.css';
import '../pages/role-overview.css';
import '../pages/patient-appointments.css';
import '../pages/doctor-schedule.css';
import '../pages/doctor-availability.css';
const page = (load, name) => lazy(() => load().then((module) => ({ default: module[name] })));
const HomePage = page(() => import('../pages/PublicPages.jsx'), 'HomePage');
const DoctorsPage = page(() => import('../pages/PublicPages.jsx'), 'DoctorsPage');
const DoctorDetailPage = page(() => import('../pages/PublicPages.jsx'), 'DoctorDetailPage');
const ApplyDoctorPage = page(() => import('../pages/PublicPages.jsx'), 'ApplyDoctorPage');
const HelpPage = page(() => import('../pages/PublicPages.jsx'), 'HelpPage');
const LegalPage = page(() => import('../pages/PublicPages.jsx'), 'LegalPage');
const LoginPage = page(() => import('../pages/AuthPages.jsx'), 'LoginPage');
const RegisterPage = page(() => import('../pages/AuthPages.jsx'), 'RegisterPage');
const PatientDashboard = page(() => import('../pages/RoleOverviewPages.jsx'), 'PatientOverview');
const PatientAppointments = page(() => import('../pages/PatientAppointmentPages.jsx'), 'PatientAppointmentList');
const PatientAppointmentDetail = page(() => import('../pages/PatientAppointmentPages.jsx'), 'PatientAppointmentDetail');
const PatientBookVisit = page(() => import('../pages/PatientAppointmentPages.jsx'), 'PatientBookVisit');
const PatientRecords = page(() => import('../pages/PatientPages.jsx'), 'PatientRecords');
const PatientPrescriptions = page(() => import('../pages/PatientPages.jsx'), 'PatientPrescriptions');
const PatientDocuments = page(() => import('../pages/PatientPages.jsx'), 'PatientDocuments');
const PatientProfile = page(() => import('../pages/PatientPages.jsx'), 'PatientProfile');
const DoctorDashboard = page(() => import('../pages/RoleOverviewPages.jsx'), 'DoctorToday');
const DoctorSchedule = page(() => import('../pages/DoctorPages.jsx'), 'DoctorSchedule');
const DoctorScheduleBoard = page(() => import('../pages/DoctorScheduleBoard.jsx'), 'DoctorScheduleBoard');
const DoctorAvailabilityPage = page(() => import('../pages/DoctorAvailabilityPage.jsx'), 'DoctorAvailabilityPage');
const DoctorPatients = page(() => import('../pages/DoctorPages.jsx'), 'DoctorPatients');
const DoctorPatientChart = page(() => import('../pages/DoctorPages.jsx'), 'DoctorPatientChart');
const DoctorProfile = page(() => import('../pages/DoctorPages.jsx'), 'DoctorProfile');
const DoctorAppointments = page(() => import('../pages/RoleWorkspacePages.jsx'), 'DoctorAppointments');
const DoctorConsultations = page(() => import('../pages/RoleWorkspacePages.jsx'), 'DoctorConsultations');
const PatientNotifications = page(() => import('../pages/RoleWorkspacePages.jsx'), 'PatientNotifications');
const AccountSettings = page(() => import('../pages/RoleWorkspacePages.jsx'), 'AccountSettings');
const AdminOverview = page(() => import('../pages/AdminWorkspacePages.jsx'), 'AdminOverview');
const AdminApplicationsDirectory = page(() => import('../pages/AdminWorkspacePages.jsx'), 'AdminApplicationsDirectory');
const AdminApplicationReview = page(() => import('../pages/AdminWorkspacePages.jsx'), 'AdminApplicationReview');
const AdminAppointments = page(() => import('../pages/AdminWorkspacePages.jsx'), 'AdminAppointmentOperations');
const AdminHospital = page(() => import('../pages/AdminWorkspacePages.jsx'), 'AdminHospitalProfile');
const AdminTeamWorkspace = page(() => import('../pages/AdminWorkspacePages.jsx'), 'AdminTeamWorkspace');
const AdminDoctorsDirectory = page(() => import('../pages/AdminWorkspacePages.jsx'), 'AdminDoctorsDirectory');
const AdminDoctorRecord = page(() => import('../pages/AdminWorkspacePages.jsx'), 'AdminDoctorRecord');
const AdminPatientsDirectory = page(() => import('../pages/AdminWorkspacePages.jsx'), 'AdminPatientsDirectory');
const AdminPatientRecord = page(() => import('../pages/AdminWorkspacePages.jsx'), 'AdminPatientRecord');
const AdminAuditLog = page(() => import('../pages/AdminWorkspacePages.jsx'), 'AdminAuditLog');
const AdminNotifications = page(() => import('../pages/AdminWorkspacePages.jsx'), 'AdminNotifications');
const AdminSettings = page(() => import('../pages/AdminWorkspacePages.jsx'), 'AdminSettings');

function PageLoading() { return <Loader full label="Loading AsterCare" />; }

export function HomeRedirect() {
  const { user } = useAuth();
  if (!user) return <HomePage />;
  return <Navigate to={user.role === 'DOCTOR' ? '/doctor' : user.role === 'HOSPITAL_ADMIN' ? '/admin' : '/patient'} replace />;
}

function Guard({ roles, children }) {
  const { user, booting } = useAuth();
  const location = useLocation();
  if (booting) return <Loader full label="Checking your secure session" />;
  if (!user) return <Navigate to="/login" state={{ from: `${location.pathname}${location.search}` }} replace />;
  if (roles && !roles.includes(user.role)) return <Navigate to={user.role === 'DOCTOR' ? '/doctor' : user.role === 'HOSPITAL_ADMIN' ? '/admin' : '/patient'} replace />;
  return children;
}

function ProtectedLayout({ roles, title, nav, children }) {
  return <Guard roles={roles}><AppShell title={title} nav={nav}>{children}</AppShell></Guard>;
}

const patientNav = [
  { to: '/patient', label: 'Overview', icon: 'home', end: true },
  { to: '/patient/appointments', label: 'Appointments', icon: 'calendar' },
  { to: '/patient/records', label: 'Health records', icon: 'records' },
  { to: '/patient/prescriptions', label: 'Prescriptions', icon: 'prescription' },
  { to: '/patient/documents', label: 'Documents', icon: 'file' },
  { to: '/patient/profile', label: 'My profile', icon: 'user' },
  { to: '/patient/notifications', label: 'Notifications', icon: 'bell' },
  { to: '/patient/privacy', label: 'Privacy & security', icon: 'settings' },
];
const doctorNav = [
  { to: '/doctor', label: 'Today', icon: 'home', end: true },
  { to: '/doctor/schedule', label: 'Schedule', icon: 'calendar' },
  { to: '/doctor/appointments', label: 'Appointments', icon: 'calendar' },
  { to: '/doctor/patients', label: 'Patients', icon: 'users' },
  { to: '/doctor/consultations', label: 'Consultations', icon: 'stethoscope' },
  { to: '/doctor/availability', label: 'Availability', icon: 'calendar' },
  { to: '/doctor/credentials', label: 'Credentials', icon: 'file' },
  { to: '/doctor/profile', label: 'My profile', icon: 'user' },
  { to: '/doctor/settings', label: 'Settings', icon: 'settings' },
];
const adminNav = [
  { to: '/admin', label: 'Overview', icon: 'home', end: true },
  { to: '/admin/applications', label: 'Applications', icon: 'clipboard' },
  { to: '/admin/doctors', label: 'Doctors', icon: 'stethoscope' },
  { to: '/admin/patients', label: 'Patients', icon: 'users' },
  { to: '/admin/appointments', label: 'Appointments', icon: 'calendar' },
  { to: '/admin/hospital', label: 'Hospital profile', icon: 'hospital' },
  { to: '/admin/team', label: 'Staff & roles', icon: 'users' },
  { to: '/admin/audit', label: 'Audit log', icon: 'audit' },
  { to: '/admin/notifications', label: 'Notifications', icon: 'bell' },
  { to: '/admin/settings', label: 'Settings', icon: 'settings' },
];

export default function App() {
  const { user } = useAuth();
  return (
    <ThemeProvider>
      <Suspense fallback={<PageLoading />}>
      <Routes>
        <Route path="/" element={<HomeRedirect />} />
        <Route path="/doctors" element={<DoctorsPage />} />
        <Route path="/doctors/:id" element={<DoctorDetailPage />} />
        <Route path="/apply/doctor" element={<ApplyDoctorPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/help" element={<HelpPage />} />
        <Route path="/terms" element={<LegalPage type="terms" />} />
        <Route path="/privacy" element={<LegalPage type="privacy" />} />
        <Route path="/patient" element={<ProtectedLayout roles={['PATIENT']} title="Patient space" nav={patientNav}><PatientDashboard /></ProtectedLayout>} />
        <Route path="/patient/appointments" element={<ProtectedLayout roles={['PATIENT']} title="Appointments" nav={patientNav}><PatientAppointments /></ProtectedLayout>} />
        <Route path="/patient/appointments/:id" element={<ProtectedLayout roles={['PATIENT']} title="Appointment details" nav={patientNav}><PatientAppointmentDetail /></ProtectedLayout>} />
        <Route path="/patient/book" element={<ProtectedLayout roles={['PATIENT']} title="Book a visit" nav={patientNav}><PatientBookVisit /></ProtectedLayout>} />
        <Route path="/patient/records" element={<ProtectedLayout roles={['PATIENT']} title="Health records" nav={patientNav}><PatientRecords /></ProtectedLayout>} />
        <Route path="/patient/prescriptions" element={<ProtectedLayout roles={['PATIENT']} title="Prescriptions" nav={patientNav}><PatientPrescriptions /></ProtectedLayout>} />
        <Route path="/patient/documents" element={<ProtectedLayout roles={['PATIENT']} title="Documents" nav={patientNav}><PatientDocuments /></ProtectedLayout>} />
        <Route path="/patient/profile" element={<ProtectedLayout roles={['PATIENT']} title="My profile" nav={patientNav}><PatientProfile /></ProtectedLayout>} />
        <Route path="/patient/notifications" element={<ProtectedLayout roles={['PATIENT']} title="Notifications" nav={patientNav}><PatientNotifications /></ProtectedLayout>} />
        <Route path="/patient/privacy" element={<ProtectedLayout roles={['PATIENT']} title="Privacy & security" nav={patientNav}><AccountSettings role="patient" /></ProtectedLayout>} />
        <Route path="/doctor" element={<ProtectedLayout roles={['DOCTOR']} title="Clinician workspace" nav={doctorNav}><DoctorDashboard /></ProtectedLayout>} />
        <Route path="/doctor/schedule" element={<ProtectedLayout roles={['DOCTOR']} title="Schedule" nav={doctorNav}><DoctorScheduleBoard /></ProtectedLayout>} />
        <Route path="/doctor/appointments" element={<ProtectedLayout roles={['DOCTOR']} title="Appointments" nav={doctorNav}><DoctorAppointments /></ProtectedLayout>} />
        <Route path="/doctor/patients" element={<ProtectedLayout roles={['DOCTOR']} title="Patients" nav={doctorNav}><DoctorPatients /></ProtectedLayout>} />
        <Route path="/doctor/patients/:id" element={<ProtectedLayout roles={['DOCTOR']} title="Patient chart" nav={doctorNav}><DoctorPatientChart /></ProtectedLayout>} />
        <Route path="/doctor/consultations" element={<ProtectedLayout roles={['DOCTOR']} title="Consultations" nav={doctorNav}><DoctorConsultations /></ProtectedLayout>} />
        <Route path="/doctor/availability" element={<ProtectedLayout roles={['DOCTOR']} title="Availability" nav={doctorNav}><DoctorAvailabilityPage /></ProtectedLayout>} />
        <Route path="/doctor/leave" element={<ProtectedLayout roles={['DOCTOR']} title="Request leave" nav={doctorNav}><DoctorSchedule mode="leave" /></ProtectedLayout>} />
        <Route path="/doctor/credentials" element={<ProtectedLayout roles={['DOCTOR']} title="Credentials" nav={doctorNav}><DoctorProfile credentialsOnly /></ProtectedLayout>} />
        <Route path="/doctor/profile" element={<ProtectedLayout roles={['DOCTOR']} title="My profile" nav={doctorNav}><DoctorProfile /></ProtectedLayout>} />
        <Route path="/doctor/settings" element={<ProtectedLayout roles={['DOCTOR']} title="Workspace settings" nav={doctorNav}><AccountSettings role="doctor" /></ProtectedLayout>} />
        <Route path="/admin" element={<ProtectedLayout roles={['HOSPITAL_ADMIN']} title="Hospital operations" nav={adminNav}><AdminOverview /></ProtectedLayout>} />
        <Route path="/admin/applications" element={<ProtectedLayout roles={['HOSPITAL_ADMIN']} title="Doctor applications" nav={adminNav}><AdminApplicationsDirectory /></ProtectedLayout>} />
        <Route path="/admin/applications/:id" element={<ProtectedLayout roles={['HOSPITAL_ADMIN']} title="Application review" nav={adminNav}><AdminApplicationReview /></ProtectedLayout>} />
        <Route path="/admin/doctors" element={<ProtectedLayout roles={['HOSPITAL_ADMIN']} title="Doctor directory" nav={adminNav}><AdminDoctorsDirectory /></ProtectedLayout>} />
        <Route path="/admin/doctors/:id" element={<ProtectedLayout roles={['HOSPITAL_ADMIN']} title="Doctor record" nav={adminNav}><AdminDoctorRecord /></ProtectedLayout>} />
        <Route path="/admin/patients" element={<ProtectedLayout roles={['HOSPITAL_ADMIN']} title="Patient directory" nav={adminNav}><AdminPatientsDirectory /></ProtectedLayout>} />
        <Route path="/admin/patients/:id" element={<ProtectedLayout roles={['HOSPITAL_ADMIN']} title="Patient account" nav={adminNav}><AdminPatientRecord /></ProtectedLayout>} />
        <Route path="/admin/appointments" element={<ProtectedLayout roles={['HOSPITAL_ADMIN']} title="Appointment operations" nav={adminNav}><AdminAppointments /></ProtectedLayout>} />
        <Route path="/admin/hospital" element={<ProtectedLayout roles={['HOSPITAL_ADMIN']} title="Hospital profile" nav={adminNav}><AdminHospital /></ProtectedLayout>} />
        <Route path="/admin/team" element={<ProtectedLayout roles={['HOSPITAL_ADMIN']} title="Staff & roles" nav={adminNav}><AdminTeamWorkspace /></ProtectedLayout>} />
        <Route path="/admin/audit" element={<ProtectedLayout roles={['HOSPITAL_ADMIN']} title="Audit log" nav={adminNav}><AdminAuditLog /></ProtectedLayout>} />
        <Route path="/admin/notifications" element={<ProtectedLayout roles={['HOSPITAL_ADMIN']} title="Notifications" nav={adminNav}><AdminNotifications /></ProtectedLayout>} />
        <Route path="/admin/settings" element={<ProtectedLayout roles={['HOSPITAL_ADMIN']} title="System settings" nav={adminNav}><AdminSettings /></ProtectedLayout>} />
        <Route path="*" element={user ? <Notice title="Page not found" actionTo="/" actionLabel="Go to your workspace" /> : <Notice title="Page not found" actionTo="/" actionLabel="Back to AsterCare" />} />
      </Routes>
      </Suspense>
    </ThemeProvider>
  );
}
