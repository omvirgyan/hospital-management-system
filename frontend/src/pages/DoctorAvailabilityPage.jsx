import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Plus } from 'lucide-react';
import { api } from '../lib/api.js';
import { useAsync, useMutation } from '../lib/hooks.js';
import { Alert, Button, Card, EmptyState, Field, Loader, PageHeading, SectionTitle } from '../components/ui.jsx';

const days = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'];
const blank = { dayOfWeek: '', startTime: '', endTime: '', slotDurationMinutes: 30 };

export function DoctorAvailabilityPage() {
  const profile = useAsync(() => api.get('/api/v1/doctors/me'), []);
  const doctorId = profile.data?.id;
  const hours = useAsync(() => doctorId ? api.get(`/api/v1/doctors/${doctorId}/availability`) : Promise.resolve([]), [doctorId]);
  const mutation = useMutation();
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(blank);
  const [removing, setRemoving] = useState(null);

  async function save(event) {
    event.preventDefault();
    const payload = { ...form, dayOfWeek: Number(form.dayOfWeek), slotDurationMinutes: Number(form.slotDurationMinutes) };
    try {
      await mutation.run(() => editing
        ? api.put(`/api/v1/doctors/${doctorId}/availability/${editing}`, payload)
        : api.post(`/api/v1/doctors/${doctorId}/availability`, payload), editing ? 'Weekly hours updated.' : 'Weekly hours added.');
      setEditing(null);
      setForm(blank);
      await hours.reload();
    } catch { /* The request error is shown above the form. */ }
  }

  async function remove() {
    try {
      await mutation.run(() => api.delete(`/api/v1/doctors/${doctorId}/availability/${removing.id}`), 'Weekly hours removed.');
      setRemoving(null);
      await hours.reload();
    } catch { /* The request error is shown above the form. */ }
  }

  if (profile.loading) return <Loader />;
  if (profile.error) return <Alert>{profile.error}</Alert>;
  const slots = Array.isArray(hours.data) ? hours.data : [];

  return <div className="admin-screen">
    <PageHeading eyebrow="YOUR PRACTICE" title="Availability" description="Set the weekly hours patients can book." action={<Link className="button button-secondary" to="/doctor/leave">Request leave</Link>} />
    <Alert tone="success">{mutation.success}</Alert><Alert>{mutation.error || hours.error}</Alert>
    <div className="appointments-layout">
      <Card>
        <SectionTitle title="Weekly hours" description="Edit a day or remove hours when your schedule changes." />
        {hours.loading ? <Loader /> : slots.length ? <div className="availability-hours-list">
          {slots.map(slot => <div className="availability-hours-row" key={slot.id}>
            <div><strong>{days[slot.dayOfWeek - 1]}</strong><span>{slot.startTime?.slice(0, 5)}–{slot.endTime?.slice(0, 5)} · {slot.slotDurationMinutes} minute visits</span></div>
            <div className="availability-hours-actions"><button type="button" className="text-link" onClick={() => { setEditing(slot.id); setForm({ dayOfWeek: slot.dayOfWeek, startTime: slot.startTime?.slice(0, 5), endTime: slot.endTime?.slice(0, 5), slotDurationMinutes: slot.slotDurationMinutes }); setRemoving(null); }}>Edit hours</button><button type="button" className="text-link" onClick={() => { setRemoving(slot); setEditing(null); setForm(blank); }}>Remove</button></div>
          </div>)}
        </div> : <EmptyState icon="calendar" title="No hours published" description="Add weekly hours so patients can find a visit time." />}
        {removing && <div className="availability-confirm" role="group" aria-label="Confirm removal"><p>Remove {days[removing.dayOfWeek - 1]} hours? Existing appointments will stay on the schedule.</p><div><Button type="button" variant="secondary" onClick={() => setRemoving(null)}>Keep hours</Button><Button type="button" loading={mutation.loading} onClick={remove}>Remove hours</Button></div></div>}
      </Card>
      <Card>
        <SectionTitle title={editing ? 'Edit hours' : 'Add weekly hours'} description="Set a day, time range, and visit length." />
        <form className="form-grid compact-form" onSubmit={save}>
          <Field className="field-wide" label="Day of week"><select value={form.dayOfWeek} required onChange={event => setForm({ ...form, dayOfWeek: event.target.value })}><option value="" disabled>Choose a day</option>{days.map((day, index) => <option key={day} value={index + 1}>{day}</option>)}</select></Field>
          <Field label="Start"><input type="time" required value={form.startTime} onChange={event => setForm({ ...form, startTime: event.target.value })} /></Field>
          <Field label="End"><input type="time" required value={form.endTime} onChange={event => setForm({ ...form, endTime: event.target.value })} /></Field>
          <Field className="field-wide" label="Appointment length"><select value={form.slotDurationMinutes} onChange={event => setForm({ ...form, slotDurationMinutes: event.target.value })}>{[15, 20, 30, 45, 60].map(minutes => <option key={minutes} value={minutes}>{minutes} minutes</option>)}</select></Field>
          <div className="field-wide availability-form-actions"><Button loading={mutation.loading}>{editing ? 'Save hours' : <><Plus size={15} /> Add weekly hours</>}</Button>{editing && <Button type="button" variant="secondary" onClick={() => { setEditing(null); setForm(blank); }}>Cancel</Button>}</div>
        </form>
      </Card>
    </div>
  </div>;
}
