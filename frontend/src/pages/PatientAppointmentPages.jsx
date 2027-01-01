import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, ArrowRight, Download, Search } from 'lucide-react';
import { api, query } from '../lib/api.js';
import { timeLabel } from '../lib/format.js';
import { useAsync, useMutation } from '../lib/hooks.js';
import { Alert, Button, Card, DataTable, EmptyState, Field, Loader, PageHeading, SectionTitle, StatusBadge } from '../components/ui.jsx';

const closed = new Set(['CANCELLED', 'COMPLETED', 'NO_SHOW']);
const dateLabel = value => value ? new Date(`${value}T00:00:00`).toLocaleDateString(undefined, { month: 'short', day: 'numeric', year: 'numeric' }) : '—';
async function allVisits() {
  const first = await api.get(`/api/v1/appointments${query({ page: 0, size: 100, sort: 'appointmentDate,desc' })}`);
  const items = [...(first.content || [])];
  for (let page = 1; page < first.totalPages; page += 1) {
    const next = await api.get(`/api/v1/appointments${query({ page, size: 100, sort: 'appointmentDate,desc' })}`);
    items.push(...(next.content || []));
  }
  return items;
}
function saveCsv(items) {
  const lines = [['Date', 'Time', 'Clinician', 'Care type', 'Status'], ...items.map(a => [a.date, a.startTime, a.doctorName, a.reason, a.status])];
  const csv = lines.map(row => row.map(value => `"${String(value ?? '').replaceAll('"', '""')}"`).join(',')).join('\r\n');
  const url = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }));
  const link = document.createElement('a'); link.href = url; link.download = 'astercare-appointments.csv'; link.click(); URL.revokeObjectURL(url);
}

export function PatientAppointmentList() {
  const visits = useAsync(allVisits, []);
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('');
  const [from, setFrom] = useState('');
  const [to, setTo] = useState('');
  const [page, setPage] = useState(0);
  const filtered = useMemo(() => (visits.data || []).filter(a => {
    const term = `${a.doctorName || ''} ${a.reason || ''} ${a.id}`.toLowerCase();
    return (!search || term.includes(search.toLowerCase())) && (!status || a.status === status) && (!from || a.date >= from) && (!to || a.date <= to);
  }), [visits.data, search, status, from, to]);
  const visible = filtered.slice(page * 10, page * 10 + 10);
  return <div className="admin-screen"><PageHeading title="Appointments" description="Upcoming visits, changes and past care." action={<Link className="button button-primary" to="/patient/book">Book a visit</Link>}/>
    <div className="admin-list-controls patient-visit-controls"><label className="admin-search"><Search size={16}/><span className="sr-only">Search appointments</span><input placeholder="Search this list" value={search} onChange={e => { setSearch(e.target.value); setPage(0); }}/></label>
      <label className="admin-inline-field">Status <select value={status} onChange={e => { setStatus(e.target.value); setPage(0); }}><option value="">All</option>{['BOOKED', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'NO_SHOW'].map(s => <option key={s} value={s}>{s.toLowerCase().replaceAll('_', ' ')}</option>)}</select></label>
      <label className="admin-inline-field">From <input type="date" value={from} max={to || undefined} onChange={e => { setFrom(e.target.value); setPage(0); }}/></label><label className="admin-inline-field">To <input type="date" value={to} min={from || undefined} onChange={e => { setTo(e.target.value); setPage(0); }}/></label>
      <Button type="button" variant="secondary" size="sm" onClick={() => saveCsv(filtered)} disabled={!filtered.length}><Download size={14}/> Export</Button>
    </div>
    <Card className="admin-list-card">{visits.error ? <Alert>{visits.error}</Alert> : visits.loading ? <Loader/> : <><DataTable rows={visible} columns={[
      { key: 'date', label: 'Date', render: a => `${dateLabel(a.date)} · ${timeLabel(a.startTime)}` },
      { key: 'doctorName', label: 'Clinician', render: a => <Link className="admin-row-link" to={`/patient/appointments/${a.id}`}>Dr. {a.doctorName || `#${a.doctorId}`}</Link> },
      { key: 'reason', label: 'Care type', render: a => a.reason || 'General consultation' },
      { key: 'status', label: 'Status', render: a => <StatusBadge status={a.status}/> },
      { key: 'open', label: '', render: a => <Link className="admin-row-arrow" to={`/patient/appointments/${a.id}`} aria-label={`View appointment ${a.id}`}><ArrowRight size={16}/></Link> },
    ]} empty={<EmptyState icon="calendar" title="No appointments found" description="Book a visit or adjust the filters."/>}/><div className="admin-list-footer"><span>Showing {visible.length} of {filtered.length} visits</span><div className="admin-pager"><Button size="sm" variant="quiet" disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</Button><span>Page {page + 1} of {Math.max(1, Math.ceil(filtered.length / 10))}</span><Button size="sm" variant="quiet" disabled={(page + 1) * 10 >= filtered.length} onClick={() => setPage(page + 1)}>Next</Button></div></div></>}</Card>
  </div>;
}

export function PatientAppointmentDetail() {
  const { id } = useParams();
  const visit = useAsync(() => api.get(`/api/v1/appointments/${id}`), [id]);
  const mutation = useMutation();
  const navigate = useNavigate();
  const a = visit.data || {};
  async function cancel() { try { await mutation.run(() => api.patch(`/api/v1/appointments/${id}/cancel`), 'Appointment cancelled.'); await visit.reload(); } catch {} }
  return <div className="admin-screen"><Link className="text-link" to="/patient/appointments"><ArrowLeft size={15}/> Back to appointments</Link><PageHeading title="Appointment details" description="Review the time, clinician and status of this visit."/>
    {visit.error ? <Alert>{visit.error}</Alert> : visit.loading ? <Loader/> : <div className="admin-detail-grid"><Card><SectionTitle title={`Visit with Dr. ${a.doctorName || `#${a.doctorId}`}`}/><dl className="admin-facts"><div><dt>Date</dt><dd>{dateLabel(a.date)}</dd></div><div><dt>Time</dt><dd>{timeLabel(a.startTime)} – {timeLabel(a.endTime)}</dd></div><div><dt>Status</dt><dd><StatusBadge status={a.status}/></dd></div><div><dt>Reason</dt><dd>{a.reason || 'General consultation'}</dd></div></dl></Card><Card><SectionTitle title="Your visit" description="Keep your health record up to date before your appointment."/><Link className="text-link" to="/patient/records">Review health records <ArrowRight size={14}/></Link><Alert tone="success">{mutation.success}</Alert><Alert>{mutation.error}</Alert>{!closed.has(a.status) && <Button variant="secondary" onClick={cancel} loading={mutation.loading}>Cancel appointment</Button>}<Button variant="quiet" onClick={() => navigate('/patient/appointments')}>All appointments</Button></Card></div>}
  </div>;
}

export function PatientBookVisit() {
  const [doctors, setDoctors] = useState([]);
  const [doctorId, setDoctorId] = useState(() => new URLSearchParams(window.location.search).get('doctorId') || '');
  const [date, setDate] = useState('');
  const [slot, setSlot] = useState('');
  const [reason, setReason] = useState('');
  const [reviewing, setReviewing] = useState(false);
  const availability = useAsync(() => doctorId ? api.get(`/api/v1/doctors/${doctorId}/availability`) : Promise.resolve([]), [doctorId]);
  const mutation = useMutation();
  const navigate = useNavigate();
  useEffect(() => { api.get('/api/v1/doctors?page=0&size=100').then(data => setDoctors(data?.content || [])).catch(() => setDoctors([])); }, []);
  const chosen = doctors.find(d => String(d.id) === doctorId);
  const weekday = date ? new Date(`${date}T00:00:00`).getDay() || 7 : 0;
  const hours = (Array.isArray(availability.data) ? availability.data : []).filter(a => Number(a.dayOfWeek) === weekday && a.active !== false);
  const slots = hours.flatMap(a => { const result = []; const [startHour, startMinute] = String(a.startTime).split(':').map(Number); const [endHour, endMinute] = String(a.endTime).split(':').map(Number); const length = Number(a.slotDurationMinutes) || 30; for (let minute = startHour * 60 + startMinute; minute + length <= endHour * 60 + endMinute; minute += length) result.push(`${String(Math.floor(minute / 60)).padStart(2, '0')}:${String(minute % 60).padStart(2, '0')}`); return result; });
  async function book(event) { event.preventDefault(); if (!reviewing) { setReviewing(true); return; } try { const created = await mutation.run(() => api.post('/api/v1/appointments', { doctorId: Number(doctorId), date, startTime: slot, reason }), 'Appointment booked.'); navigate(`/patient/appointments/${created.id}`); } catch {} }
  return <div className="admin-screen"><Link className="text-link" to="/patient/appointments"><ArrowLeft size={15}/> Back to appointments</Link><PageHeading title="Book a visit" description="Choose a clinician, date and available appointment time."/><Alert>{mutation.error || availability.error}</Alert>
    <div className="admin-detail-grid"><Card><SectionTitle title="Choose your visit" description="Available times are based on published clinician hours."/><form className="form-grid" onSubmit={book}>
      <Field className="field-wide" label="Clinician"><select required value={doctorId} onChange={e => { setDoctorId(e.target.value); setSlot(''); setReviewing(false); }}><option value="">Choose a clinician</option>{doctors.map(d => <option key={d.id} value={d.id}>Dr. {d.firstName} {d.lastName} · {d.specialization}</option>)}</select></Field>
      <Field className="field-wide" label="Date"><input type="date" required value={date} min={new Date().toISOString().slice(0, 10)} onChange={e => { setDate(e.target.value); setSlot(''); setReviewing(false); }}/></Field>
      <div className="field-wide"><strong>Available times {date && `· ${dateLabel(date)}`}</strong>{availability.loading ? <Loader/> : slots.length ? <div className="patient-slot-grid" role="group" aria-label="Available times">{slots.map(time => <button key={time} type="button" className={slot === time ? 'patient-slot selected' : 'patient-slot'} aria-pressed={slot === time} onClick={() => { setSlot(time); setReviewing(false); }}>{time}</button>)}</div> : <p className="admin-subtle">{date && doctorId ? 'No hours published for this day.' : 'Choose a clinician and date to see times.'}</p>}</div>
      <Field className="field-wide" label="Reason for visit"><textarea name="reason" rows="3" maxLength="500" value={reason} onChange={e => { setReason(e.target.value); setReviewing(false); }}/></Field>
      {reviewing && <div className="field-wide patient-book-review"><strong>Review visit details</strong><p>Dr. {chosen?.firstName} {chosen?.lastName} · {dateLabel(date)} · {timeLabel(slot)}</p><p>{reason || 'General consultation'}</p></div>}
      <div className="field-wide"><Button loading={mutation.loading} disabled={!doctorId || !date || !slot}>{reviewing ? 'Confirm appointment' : 'Continue'} <ArrowRight size={15}/></Button></div>
    </form></Card><Card className="role-accent-card"><SectionTitle title={chosen ? `Dr. ${chosen.firstName} ${chosen.lastName}` : 'Before you book'} description={chosen ? chosen.specialization : 'Choose a time, then review your details before confirming.'}/><p>Appointments are confirmed by the hospital scheduling service when you submit.</p><Link className="text-link" to="/patient/profile">Review your profile <ArrowRight size={14}/></Link></Card></div>
  </div>;
}
