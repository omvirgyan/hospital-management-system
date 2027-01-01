import { Link } from 'react-router-dom';
import { ArrowRight, CalendarDays } from 'lucide-react';
import { useAuth } from '../app/AuthProvider.jsx';
import { api, query } from '../lib/api.js';
import { timeLabel } from '../lib/format.js';
import { useAsync } from '../lib/hooks.js';
import { Alert, Card, EmptyState, Loader, PageHeading, StatusBadge } from '../components/ui.jsx';

const rows = data => data?.content || [];
const today = () => { const d = new Date(); return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`; };
const dateLabel = value => value ? new Date(`${value}T00:00:00`).toLocaleDateString(undefined, { weekday: 'short', month: 'long', day: 'numeric' }) : '—';
const active = visit => !['CANCELLED', 'COMPLETED', 'NO_SHOW'].includes(visit.status);

export function PatientOverview() {
  const { user } = useAuth();
  const id = user?.profileId;
  const appointments = useAsync(() => api.get(`/api/v1/appointments${query({ page: 0, size: 100, sort: 'appointmentDate,asc' })}`), []);
  const prescriptions = useAsync(() => api.get(`/api/v1/patients/${id}/prescriptions`), [id]);
  const profile = useAsync(() => api.get(`/api/v1/patients/${id}`), [id]);
  const visits = rows(appointments.data);
  const next = visits.find(a => active(a) && a.date >= today());
  const recent = [
    ...visits.filter(a => a.status === 'COMPLETED').map(a => ({ id: `visit-${a.id}`, date: a.date, title: `Visit with Dr. ${a.doctorName || `#${a.doctorId}`}`, detail: a.reason || 'Visit completed', to: '/patient/appointments' })),
    ...(Array.isArray(prescriptions.data) ? prescriptions.data : []).map(p => ({ id: `rx-${p.id}`, date: p.createdAt?.slice(0, 10), title: 'Prescription added', detail: p.instructions || `Consultation #${p.consultationId}`, to: '/patient/prescriptions' })),
  ].sort((a, b) => String(b.date || '').localeCompare(String(a.date || ''))).slice(0, 3);
  const p = profile.data || {};
  return <div className="role-overview"><PageHeading title="Your care, at a glance" description={`Good ${new Date().getHours() < 12 ? 'morning' : 'day'}, ${p.firstName || 'there'}. Your next visit and care tasks are ready.`} action={<Link className="button button-primary" to="/patient/book">Book appointment</Link>}/>
    <div className="role-overview-grid"><div className="role-overview-column">
      <Card className="role-hero-card">{appointments.error ? <Alert>{appointments.error}</Alert> : appointments.loading ? <Loader/> : next ? <><StatusBadge status={next.status}/><h2>Dr. {next.doctorName || `#${next.doctorId}`}</h2><p>{next.reason || 'General consultation'}</p><strong>{dateLabel(next.date)} · {timeLabel(next.startTime)}</strong><small>Your upcoming appointment</small><Link className="button button-secondary" to={`/patient/appointments/${next.id}`}>View appointment <ArrowRight size={15}/></Link></> : <><span className="role-eyebrow">NEXT APPOINTMENT</span><h2>No visit scheduled</h2><p>Choose a clinician and request a time that works for you.</p><Link className="button button-secondary" to="/patient/book">Book a visit <ArrowRight size={15}/></Link></>}</Card>
      <Card className="role-timeline-card"><div className="role-card-head"><h2>Recent care</h2><Link className="text-link" to="/patient/records">View all <ArrowRight size={14}/></Link></div>{recent.length ? <div className="role-timeline">{recent.map(item => <Link key={item.id} to={item.to}><time>{item.date ? new Date(`${item.date}T00:00:00`).toLocaleDateString(undefined, { month: 'short', day: 'numeric' }) : '—'}</time><span><strong>{item.title}</strong><small>{item.detail}</small></span><ArrowRight size={14}/></Link>)}</div> : <EmptyState icon="records" title="No recent care yet" description="Completed visits and prescriptions will appear here."/>}</Card>
    </div><div className="role-overview-column">
      <Card className="role-accent-card"><h2>Before your visit</h2><p>Keep your health details and medication list current so your care team has the right information.</p><Link className="button button-primary" to="/patient/records">Review health records <ArrowRight size={15}/></Link></Card>
      <Card className="role-side-card"><h2>Your information</h2><div><span>Emergency contact</span><strong>{p.emergencyContactName || 'Not added'}</strong></div><div><span>Blood group</span><strong>{p.bloodGroup || 'Not added'}</strong></div><Link className="text-link" to="/patient/profile">Update profile <ArrowRight size={14}/></Link></Card>
      <Card className="role-side-card"><h2>Prescriptions</h2><p>{Array.isArray(prescriptions.data) ? `${prescriptions.data.length} in your record` : 'Review medication instructions.'}</p><Link className="text-link" to="/patient/prescriptions">View prescriptions <ArrowRight size={14}/></Link></Card>
    </div></div>
  </div>;
}

export function DoctorToday() {
  const appointments = useAsync(() => api.get(`/api/v1/appointments${query({ page: 0, size: 100, sort: 'appointmentDate,asc' })}`), []);
  const visits = rows(appointments.data);
  const upcoming = visits.filter(a => active(a) && a.date >= today());
  const todays = upcoming.filter(a => a.date === today());
  const next = todays[0] || upcoming[0];
  const agenda = (todays.length ? todays : upcoming).slice(0, 5);
  return <div className="role-overview"><PageHeading title="Today" description={`${dateLabel(today())} · Your schedule and patient follow-ups.`} action={next ? <Link className="button button-primary" to={`/doctor/patients/${next.patientId}`}>Open next visit</Link> : <Link className="button button-primary" to="/doctor/schedule">Manage schedule</Link>}/>
    <div className="role-overview-grid"><div className="role-overview-column">
      <Card className="role-hero-card">{appointments.error ? <Alert>{appointments.error}</Alert> : appointments.loading ? <Loader/> : next ? <><span className="role-eyebrow">NEXT · {timeLabel(next.startTime)}</span><h2>{next.patientName || `Patient #${next.patientId}`}</h2><p>{next.reason || 'Consultation'} · {dateLabel(next.date)}</p><small>Appointment #{next.id} · {next.status.toLowerCase()}</small><Link className="button button-secondary" to={`/doctor/patients/${next.patientId}`}>Open patient chart <ArrowRight size={15}/></Link></> : <><span className="role-eyebrow">YOUR SCHEDULE</span><h2>No upcoming visits</h2><p>Published hours let patients request appointments with you.</p><Link className="button button-secondary" to="/doctor/availability">Manage availability <ArrowRight size={15}/></Link></>}</Card>
      <Card className="role-timeline-card"><div className="role-card-head"><h2>{todays.length ? "Today's agenda" : 'Upcoming agenda'}</h2><Link className="text-link" to="/doctor/appointments">All appointments <ArrowRight size={14}/></Link></div>{agenda.length ? <div className="role-timeline">{agenda.map(a => <Link key={a.id} to={`/doctor/patients/${a.patientId}`}><time>{timeLabel(a.startTime)}</time><span><strong>{a.patientName || `Patient #${a.patientId}`}</strong><small>{a.reason || 'Consultation'} · {dateLabel(a.date)}</small></span><ArrowRight size={14}/></Link>)}</div> : <EmptyState icon="calendar" title="No appointments scheduled"/>}</Card>
    </div><div className="role-overview-column">
      <Card className="role-accent-card"><h2>{todays.length} {todays.length === 1 ? 'visit' : 'visits'} today</h2><p>Open the appointment list to review every scheduled patient and their status.</p><Link className="button button-primary" to="/doctor/appointments">View appointments <ArrowRight size={15}/></Link></Card>
      <Card className="role-side-card"><h2>Practice tools</h2><div><span>Upcoming visits</span><strong>{upcoming.length}</strong></div><div><span>Patients on today's list</span><strong>{new Set(todays.map(a => a.patientId)).size}</strong></div><Link className="text-link" to="/doctor/consultations">Consultations <ArrowRight size={14}/></Link></Card>
      <Card className="role-side-card"><h2>Availability</h2><p>Keep your weekly hours and leave dates up to date.</p><Link className="text-link" to="/doctor/availability">Manage hours <ArrowRight size={14}/></Link></Card>
    </div></div>
  </div>;
}
