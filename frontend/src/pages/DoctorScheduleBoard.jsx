import { useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft, ArrowRight } from 'lucide-react';
import { api, query } from '../lib/api.js';
import { timeLabel } from '../lib/format.js';
import { useAsync } from '../lib/hooks.js';
import { Alert, Card, EmptyState, Loader, PageHeading, StatusBadge } from '../components/ui.jsx';

const localDay = date => `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
const label = date => date.toLocaleDateString(undefined, { weekday: 'short', day: 'numeric' });
const long = date => date.toLocaleDateString(undefined, { month: 'long', day: 'numeric', year: 'numeric' });

export function DoctorScheduleBoard() {
  const [weekOffset, setWeekOffset] = useState(0);
  const now = new Date();
  const monday = new Date(now.getFullYear(), now.getMonth(), now.getDate() - ((now.getDay() + 6) % 7) + weekOffset * 7);
  const days = Array.from({ length: 7 }, (_, index) => new Date(monday.getFullYear(), monday.getMonth(), monday.getDate() + index));
  const from = localDay(days[0]); const to = localDay(days[6]);
  const appointments = useAsync(() => api.get(`/api/v1/appointments/schedule${query({ from, to })}`), [from, to]);
  const visits = (Array.isArray(appointments.data) ? appointments.data : []).filter(a => a.status !== 'CANCELLED');
  return <div className="admin-screen"><PageHeading title="Schedule" description="Review your day and week. Keep appointment time visible." action={<Link className="button button-primary" to="/doctor/availability">Add availability</Link>}/>
    {appointments.error ? <Alert>{appointments.error}</Alert> : appointments.loading ? <Loader/> : <div className="doctor-schedule-grid"><Card className="doctor-week-card"><div className="doctor-week-toolbar"><strong>{long(days[0])} – {long(days[6])}</strong><div><button type="button" onClick={() => setWeekOffset(value => value - 1)} aria-label="Previous week"><ArrowLeft size={16}/></button><button type="button" onClick={() => setWeekOffset(0)}>Today</button><button type="button" onClick={() => setWeekOffset(value => value + 1)} aria-label="Next week"><ArrowRight size={16}/></button></div></div>
      <div className="doctor-week-scroll"><div className="doctor-week-head"><span>Time</span>{days.map(d => <strong key={localDay(d)}>{label(d)}</strong>)}</div><div className="doctor-week-body">{Array.from({ length: 9 }, (_, index) => index + 8).map(hour => <div className="doctor-week-row" key={hour}><time>{hour > 12 ? hour - 12 : hour} {hour < 12 ? 'AM' : 'PM'}</time>{days.map(d => { const matched = visits.filter(a => a.date === localDay(d) && Number(a.startTime?.slice(0, 2)) === hour); return <div key={localDay(d)} className="doctor-week-cell">{matched.map(a => <Link key={a.id} to={`/doctor/patients/${a.patientId}`} title={`${a.patientName} · ${timeLabel(a.startTime)}`}><strong>{a.patientName || `Patient #${a.patientId}`}</strong><small>{timeLabel(a.startTime)} · {a.reason || 'Visit'}</small></Link>)}</div>; })}</div>)}</div></div>
    </Card><Card className="doctor-agenda-card"><h2>Week's agenda</h2>{visits.length ? <div className="doctor-agenda-list">{visits.map(a => <Link key={a.id} to={`/doctor/patients/${a.patientId}`}><time>{new Date(`${a.date}T00:00:00`).toLocaleDateString(undefined, { weekday: 'short', month: 'short', day: 'numeric' })}<strong>{timeLabel(a.startTime)}</strong></time><span><strong>{a.patientName || `Patient #${a.patientId}`}</strong><small>{a.reason || 'Consultation'}</small><StatusBadge status={a.status}/></span><ArrowRight size={14}/></Link>)}</div> : <EmptyState icon="calendar" title="No visits this week" description="Appointments will appear when patients book a published time."/>}</Card></div>}
  </div>;
}
