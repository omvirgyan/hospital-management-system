import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ArrowRight } from 'lucide-react';
import { useAuth } from '../app/AuthProvider.jsx';
import { useTheme } from '../app/theme.jsx';
import { api, query } from '../lib/api.js';
import { timeLabel } from '../lib/format.js';
import { useAsync, useMutation } from '../lib/hooks.js';
import { Alert, Button, Card, DataTable, EmptyState, Field, Loader, PageHeading, SectionTitle, StatusBadge } from '../components/ui.jsx';

const rows = data => data?.content || [];
const day = value => value ? new Date(`${value}T00:00:00`).toLocaleDateString(undefined, { dateStyle: 'medium' }) : '—';

export function DoctorAppointments() {
  const appointments = useAsync(() => api.get(`/api/v1/appointments${query({ page: 0, size: 100, sort: 'appointmentDate,desc' })}`), []);
  return <><PageHeading eyebrow="CLINICIAN WORKSPACE" title="Appointments" description="Review scheduled visits and open a patient's chart."/><Card>{appointments.error ? <Alert>{appointments.error}</Alert> : appointments.loading ? <Loader/> : <DataTable rows={rows(appointments.data)} columns={[
    { key: 'date', label: 'Date', render: a => day(a.date) }, { key: 'startTime', label: 'Time', render: a => timeLabel(a.startTime) },
    { key: 'patientId', label: 'Patient', render: a => <Link to={`/doctor/patients/${a.patientId}`}>Patient #{a.patientId}</Link> },
    { key: 'reason', label: 'Reason' }, { key: 'status', label: 'Status', render: a => <StatusBadge status={a.status}/> },
    { key: 'open', label: '', render: a => <Link className="text-link" to={`/doctor/patients/${a.patientId}`}>Open chart <ArrowRight size={14}/></Link> },
  ]} empty={<EmptyState icon="calendar" title="No appointments yet"/>}/>}</Card></>;
}

export function DoctorConsultations() {
  const appointments = useAsync(() => api.get(`/api/v1/appointments${query({ page: 0, size: 100, sort: 'appointmentDate,desc' })}`), []);
  const eligible = rows(appointments.data).filter(a => !['CANCELLED', 'NO_SHOW'].includes(a.status));
  return <><PageHeading eyebrow="PATIENT CARE" title="Consultations" description="Select a visit to document care, diagnosis, prescriptions and test orders."/><Card>{appointments.error ? <Alert>{appointments.error}</Alert> : appointments.loading ? <Loader/> : <DataTable rows={eligible} columns={[
    { key: 'date', label: 'Visit', render: a => `${day(a.date)} · ${timeLabel(a.startTime)}` },
    { key: 'patientId', label: 'Patient', render: a => `Patient #${a.patientId}` },
    { key: 'reason', label: 'Reason' }, { key: 'status', label: 'Status', render: a => <StatusBadge status={a.status}/> },
    { key: 'open', label: '', render: a => <Link className="text-link" to={`/doctor/patients/${a.patientId}`}>Open consultation <ArrowRight size={14}/></Link> },
  ]} empty={<EmptyState icon="records" title="No consultations to show"/>}/>}</Card></>;
}

export function PatientNotifications() {
  const appointments = useAsync(() => api.get(`/api/v1/appointments${query({ page: 0, size: 50, sort: 'appointmentDate,desc' })}`), []);
  const { user } = useAuth();
  const prescriptions = useAsync(() => api.get(`/api/v1/patients/${user?.profileId}/prescriptions`), [user?.profileId]);
  const notices = [
    ...rows(appointments.data).map(a => ({ id: `visit-${a.id}`, title: `Appointment ${String(a.status || 'scheduled').toLowerCase().replaceAll('_', ' ')}`, detail: `${day(a.date)} · ${timeLabel(a.startTime)}`, to: `/patient/appointments/${a.id}`, when: a.date })),
    ...(Array.isArray(prescriptions.data) ? prescriptions.data : []).map(p => ({ id: `rx-${p.id}`, title: 'Prescription available', detail: p.instructions || `Consultation #${p.consultationId}`, to: '/patient/prescriptions', when: p.createdAt })),
  ].sort((a, b) => String(b.when || '').localeCompare(String(a.when || '')));
  return <><PageHeading eyebrow="YOUR CARE" title="Notifications" description="Recent visit and prescription updates from your record."/><Card>{appointments.error || prescriptions.error ? <Alert>{appointments.error || prescriptions.error}</Alert> : appointments.loading || prescriptions.loading ? <Loader/> : <DataTable rows={notices} columns={[
    { key: 'title', label: 'Update' }, { key: 'detail', label: 'Details' },
    { key: 'open', label: '', render: n => <Link className="text-link" to={n.to}>View <ArrowRight size={14}/></Link> },
  ]} empty={<EmptyState icon="bell" title="No updates yet"/>}/>}</Card></>;
}

export function AccountSettings({ role = 'patient' }) {
  const { theme, toggleTheme } = useTheme();
  const { signOut } = useAuth();
  const navigate = useNavigate();
  const mutation = useMutation();
  const [showPassword, setShowPassword] = useState(false);
  const title = role === 'admin' ? 'System settings' : role === 'doctor' ? 'Workspace settings' : 'Privacy & security';
  const notificationPath = role === 'admin' ? '/admin/notifications' : role === 'patient' ? '/patient/notifications' : '/doctor/appointments';
  async function changePassword(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const data = Object.fromEntries(new FormData(form).entries());
    if (data.newPassword !== data.confirmPassword) { mutation.setError('New passwords do not match.'); return; }
    try {
      await mutation.run(() => api.post('/api/v1/auth/change-password', { currentPassword: data.currentPassword, newPassword: data.newPassword }), 'Password changed. Please sign in again.');
      form.reset();
      await signOut();
      navigate('/login', { replace: true });
    } catch {}
  }
  return <div className="account-settings"><PageHeading title={title} description="Security · notifications · theme · sessions."/><Card className="admin-settings-card"><SectionTitle title="Account preferences"/>
    <div className="admin-setting-row"><div><strong>Password</strong><p>Change your account password.</p></div><Button variant="secondary" onClick={() => setShowPassword(value => !value)}>{showPassword ? 'Cancel' : 'Change'}</Button></div>
    {showPassword && <form className="form-grid account-password-form" onSubmit={changePassword}><Alert>{mutation.error}</Alert><Field className="field-wide" label="Current password"><input name="currentPassword" type="password" autoComplete="current-password" required/></Field><Field label="New password"><input name="newPassword" type="password" minLength="12" autoComplete="new-password" required/></Field><Field label="Confirm new password"><input name="confirmPassword" type="password" minLength="12" autoComplete="new-password" required/></Field><div className="field-wide"><Button loading={mutation.loading}>Save new password</Button></div></form>}
    <div className="admin-setting-row"><div><strong>Two-step verification</strong><p>Additional sign-in protection is not configured for this hospital.</p></div><Button variant="secondary" disabled>Set up</Button></div>
    <div className="admin-setting-row"><div><strong>Notifications</strong><p>Review {role === 'patient' ? 'appointment and prescription' : 'workspace'} updates.</p></div><Link className="button button-secondary" to={notificationPath}>Manage</Link></div>
    <div className="admin-setting-row"><div><strong>Theme preference</strong><p>{theme === 'dark' ? 'Dark' : 'Light'} mode</p></div><Button variant="secondary" onClick={toggleTheme}>Switch to {theme === 'dark' ? 'light' : 'dark'}</Button></div>
    <div className="admin-setting-row"><div><strong>Active session</strong><p>This device · Active now</p></div><Button variant="secondary" onClick={async () => { await signOut(); navigate('/login'); }}>Sign out</Button></div>
  </Card></div>;
}
