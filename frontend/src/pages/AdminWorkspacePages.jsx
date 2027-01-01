import { useMemo, useState } from 'react';
import { Link, useParams, useSearchParams } from 'react-router-dom';
import { ArrowLeft, ArrowRight, Download, Search } from 'lucide-react';
import { useAuth } from '../app/AuthProvider.jsx';
import { api, query } from '../lib/api.js';
import { timeLabel } from '../lib/format.js';
import { useAsync, useMutation } from '../lib/hooks.js';
import { AccountSettings } from './RoleWorkspacePages.jsx';
import { Alert, Button, Card, DataTable, EmptyState, Field, Loader, PageHeading, SectionTitle, StatusBadge } from '../components/ui.jsx';

const rows = data => data?.content || [];
const stamp = value => value ? new Date(value).toLocaleString(undefined, { dateStyle: 'medium', timeStyle: 'short' }) : '—';
const date = value => value ? new Date(value).toLocaleDateString(undefined, { dateStyle: 'medium' }) : '—';

function Pager({ data, page, onPage }) {
  if (!data || data.totalPages < 2) return <div className="admin-list-footer">Showing {data?.totalElements ?? 0} records</div>;
  return <div className="admin-list-footer"><span>Showing {data.numberOfElements} of {data.totalElements} records</span><div className="admin-pager"><Button size="sm" variant="quiet" disabled={page === 0} onClick={() => onPage(page - 1)}>Previous</Button><span>Page {page + 1} of {data.totalPages}</span><Button size="sm" variant="quiet" disabled={page + 1 >= data.totalPages} onClick={() => onPage(page + 1)}>Next</Button></div></div>;
}

function DirectoryFilters({ initialSearch = '', statusOptions, onApply, showDates = true, label = 'Search records', filterLabel = 'Status' }) {
  const [search, setSearch] = useState(initialSearch);
  const [status, setStatus] = useState('');
  const [from, setFrom] = useState('');
  const [to, setTo] = useState('');
  return <form className="admin-list-controls" onSubmit={event => { event.preventDefault(); onApply({ search: search.trim(), status, from, to }); }}>
    <label className="admin-search"><Search size={16} aria-hidden="true"/><span className="sr-only">{label}</span><input value={search} onChange={event => setSearch(event.target.value)} placeholder={label}/></label>
    {statusOptions ? <label className="admin-inline-field"><span>{filterLabel}</span><select value={status} onChange={event => setStatus(event.target.value)}><option value="">All</option>{statusOptions.map(option => <option key={option} value={option}>{option.toLowerCase().replaceAll('_', ' ')}</option>)}</select></label> : null}
    {showDates ? <><label className="admin-inline-field"><span>From</span><input type="date" value={from} max={to || undefined} onChange={event => setFrom(event.target.value)}/></label><label className="admin-inline-field"><span>To</span><input type="date" value={to} min={from || undefined} onChange={event => setTo(event.target.value)}/></label></> : null}
    <Button size="sm" variant="secondary" type="submit">Filter</Button>
  </form>;
}

function DirectoryCard({ loading, error, data, columns, empty, page, setPage }) {
  return <Card className="admin-list-card">{error ? <Alert>{error}</Alert> : loading ? <Loader/> : <><DataTable rows={rows(data)} columns={columns} empty={empty}/><Pager data={data} page={page} onPage={setPage}/></>}</Card>;
}

function InviteLink({ kind, path }) {
  const [open, setOpen] = useState(false);
  const [copied, setCopied] = useState(false);
  const link = `${window.location.origin}${path}`;
  return <><Button onClick={() => setOpen(value => !value)}>{kind === 'doctor' ? 'Invite clinician' : 'Add patient'}</Button>{open && <Card className="admin-invite-card"><SectionTitle title={kind === 'doctor' ? 'Clinician application link' : 'Patient registration link'} description={kind === 'doctor' ? 'Share this link with the clinician. Their application will appear in Applications for review.' : 'Share this link with the patient so they can create their own private account.'}/><div className="admin-invite-row"><input readOnly value={link} aria-label="Registration link"/><Button variant="secondary" onClick={async () => { await navigator.clipboard.writeText(link); setCopied(true); }}>{copied ? 'Copied' : 'Copy link'}</Button></div></Card>}</>;
}

export function AdminDoctorsDirectory() {
  const [params] = useSearchParams();
  const initialSearch = params.get('search') || '';
  const [filters, setFilters] = useState({ search: initialSearch, status: '', from: '', to: '' });
  const [page, setPage] = useState(0);
  const doctors = useAsync(() => api.get(`/api/v1/admin/doctors${query({ ...filters, page, size: 10, sort: 'updatedAt,desc' })}`), [filters.search, filters.status, filters.from, filters.to, page]);
  return <div className="admin-screen"><PageHeading title="Doctor directory" description="Manage clinician access, roles and profile state." action={<InviteLink kind="doctor" path="/apply/doctor"/>}/>
    <DirectoryFilters key={initialSearch} initialSearch={initialSearch} statusOptions={['ACTIVE', 'SUSPENDED', 'INACTIVE', 'PENDING']} onApply={value => { setPage(0); setFilters(value); }}/>
    <DirectoryCard {...doctors} page={page} setPage={setPage} empty={<EmptyState icon="stethoscope" title="No doctors found" description="Try another search or status."/>} columns={[
      { key: 'doctor', label: 'Clinician', render: d => <Link className="admin-row-link" to={`/admin/doctors/${d.id}`}>Dr. {d.firstName} {d.lastName}</Link> },
      { key: 'specialization', label: 'Specialty' },
      { key: 'lastLoginAt', label: 'Last active', render: d => stamp(d.lastLoginAt) },
      { key: 'status', label: 'Status', render: d => <StatusBadge status={d.status}/> },
      { key: 'open', label: '', render: d => <Link className="admin-row-arrow" to={`/admin/doctors/${d.id}`} aria-label={`Open Dr. ${d.firstName} ${d.lastName}`}><ArrowRight size={16}/></Link> },
    ]}/>
  </div>;
}

export function AdminApplicationsDirectory() {
  const [filters, setFilters] = useState({ search: '', status: '', from: '', to: '' });
  const [page, setPage] = useState(0);
  const applications = useAsync(() => api.get(`/api/v1/doctor-applications${query({ ...filters, page, size: 10, sort: 'createdAt,desc' })}`), [filters.search, filters.status, filters.from, filters.to, page]);
  const next = rows(applications.data).find(a => a.status === 'PENDING');
  return <div className="admin-screen"><PageHeading title="Doctor applications" description="Review new applications and credential status." action={next ? <Link className="button button-primary" to={`/admin/applications/${next.id}`}>Review next</Link> : null}/>
    <DirectoryFilters statusOptions={['PENDING', 'APPROVED', 'REJECTED']} onApply={value => { setPage(0); setFilters(value); }}/>
    <DirectoryCard {...applications} page={page} setPage={setPage} empty={<EmptyState icon="clipboard" title="No applications found"/>} columns={[
      { key: 'applicant', label: 'Applicant', render: a => <Link className="admin-row-link" to={`/admin/applications/${a.id}`}>Dr. {a.firstName} {a.lastName}</Link> },
      { key: 'specialization', label: 'Specialty' },
      { key: 'createdAt', label: 'Submitted', render: a => stamp(a.createdAt) },
      { key: 'status', label: 'Review status', render: a => <StatusBadge status={a.status}/> },
      { key: 'open', label: '', render: a => <Link className="admin-row-arrow" to={`/admin/applications/${a.id}`} aria-label={`Review Dr. ${a.firstName} ${a.lastName}`}><ArrowRight size={16}/></Link> },
    ]}/>
  </div>;
}

export function AdminApplicationReview() {
  const { id } = useParams();
  const application = useAsync(() => api.get(`/api/v1/doctor-applications/${id}`), [id]);
  const mutation = useMutation();
  const [rejecting, setRejecting] = useState(false);
  async function decide(approve, reason = '') {
    try {
      if (approve) await mutation.run(() => api.patch(`/api/v1/doctor-applications/${id}/approve`), 'Doctor application approved.');
      else {
        await mutation.run(() => api.patch(`/api/v1/doctor-applications/${id}/reject`, { reason: reason.trim() }), 'Application rejected.');
      }
      setRejecting(false);
      await application.reload();
    } catch {}
  }
  if (application.loading) return <Loader/>;
  if (application.error) return <Alert>{application.error}</Alert>;
  const a = application.data;
  return <div className="admin-screen"><Link className="back-link" to="/admin/applications"><ArrowLeft size={16}/>Doctor applications</Link><PageHeading title={`Application review · Dr. ${a.firstName} ${a.lastName}`} description="Identity · license · specialty · documents · decision." action={a.status === 'PENDING' ? <Button onClick={() => decide(true)} loading={mutation.loading}>Approve clinician</Button> : null}/><Alert tone="success">{mutation.success}</Alert><Alert>{mutation.error}</Alert>
    <Card className="admin-identity"><div className="admin-initials">{a.firstName?.[0]}{a.lastName?.[0]}</div><div><h2>Dr. {a.firstName} {a.lastName}</h2><p>{a.specialization} · {a.qualification || 'Qualification not provided'} · {a.experienceYears || 0} years experience</p><StatusBadge status={a.status}/></div></Card>
    <div className="admin-detail-grid"><Card><SectionTitle title="Credential checklist"/><dl className="admin-facts"><div><dt>Identity</dt><dd>{a.firstName} {a.lastName}</dd></div><div><dt>Medical license</dt><dd>{a.licenseNumber}</dd></div><div><dt>Specialty</dt><dd>{a.specialization}</dd></div><div><dt>Qualification</dt><dd>{a.qualification || 'Not provided'}</dd></div><div><dt>Documents</dt><dd>{a.documentUrl ? <a className="text-link" href={a.documentUrl} target="_blank" rel="noreferrer">Open submitted document</a> : 'No document submitted'}</dd></div></dl></Card>
    <div className="admin-detail-stack"><Card><SectionTitle title="Application decision"/><p>Review submitted identity and credentials before deciding.</p>{a.status === 'PENDING' ? rejecting ? <form className="admin-action-stack" onSubmit={event => { event.preventDefault(); decide(false, new FormData(event.currentTarget).get('reason')); }}><Field label="Reason for rejection"><textarea name="reason" required minLength={3} rows={3}/></Field><Button variant="danger" loading={mutation.loading}>Confirm rejection</Button><Button type="button" variant="quiet" onClick={() => setRejecting(false)}>Cancel</Button></form> : <div className="admin-action-stack"><Button onClick={() => decide(true)} loading={mutation.loading}>Approve clinician</Button><Button variant="danger" onClick={() => setRejecting(true)} loading={mutation.loading}>Reject application</Button></div> : <StatusBadge status={a.status}/>}</Card><Card><SectionTitle title="Applicant details"/><dl className="admin-facts"><div><dt>Email</dt><dd>{a.email}</dd></div><div><dt>Phone</dt><dd>{a.phone || '—'}</dd></div><div><dt>Submitted</dt><dd>{stamp(a.createdAt)}</dd></div>{a.rejectionReason ? <div><dt>Rejection reason</dt><dd>{a.rejectionReason}</dd></div> : null}</dl></Card></div></div>
  </div>;
}

export function AdminDoctorRecord() {
  const { id } = useParams();
  const doctor = useAsync(() => api.get(`/api/v1/admin/doctors/${id}`), [id]);
  const mutation = useMutation();
  const [editing, setEditing] = useState(false);
  const [confirmStatus, setConfirmStatus] = useState(false);
  const activity = useAsync(() => api.get(`/api/v1/admin/audit-logs${query({ search: `DOCTOR_STATUS:${id}`, size: 8 })}`), [id]);
  async function changeStatus() {
    const next = doctor.data?.status === 'SUSPENDED' ? 'ACTIVE' : 'SUSPENDED';
    try { await mutation.run(() => api.patch(`/api/v1/doctors/${id}/status`, { status: next }), next === 'ACTIVE' ? 'Doctor reactivated.' : 'Doctor suspended.'); setConfirmStatus(false); await doctor.reload(); await activity.reload(); } catch {}
  }
  async function save(event) {
    event.preventDefault();
    const values = Object.fromEntries(new FormData(event.currentTarget));
    values.yearsOfExperience = Number(values.yearsOfExperience || 0);
    try { await mutation.run(() => api.put(`/api/v1/doctors/${id}`, values), 'Doctor profile updated.'); setEditing(false); await doctor.reload(); } catch {}
  }
  if (doctor.loading) return <Loader/>;
  if (doctor.error) return <Alert>{doctor.error}</Alert>;
  const d = doctor.data;
  return <div className="admin-screen"><Link className="back-link" to="/admin/doctors"><ArrowLeft size={16}/>Doctor directory</Link>
    <PageHeading title={`Doctor record · Dr. ${d.firstName} ${d.lastName}`} description="Profile · credentials · status history · appointments." action={<Button onClick={() => setEditing(value => !value)}>{editing ? 'Close editor' : 'Edit doctor'}</Button>}/>
    <Alert tone="success">{mutation.success}</Alert><Alert>{mutation.error}</Alert>
    <Card className="admin-identity"><div className="admin-initials">{d.firstName?.[0]}{d.lastName?.[0]}</div><div><h2>Dr. {d.firstName} {d.lastName}</h2><p>{d.specialization} · {d.yearsOfExperience || 0} years · {d.qualification || 'Clinician'}</p><StatusBadge status={d.status}/></div><Button variant={d.status === 'SUSPENDED' ? 'primary' : 'secondary'} onClick={() => setConfirmStatus(true)} loading={mutation.loading}>{d.status === 'SUSPENDED' ? 'Reactivate doctor' : 'Suspend doctor'}</Button></Card>
    {confirmStatus ? <Card className="admin-confirm"><strong>{d.status === 'SUSPENDED' ? 'Reactivate doctor?' : 'Suspend doctor?'}</strong><p>{d.status === 'SUSPENDED' ? 'This clinician will be able to sign in again.' : 'This clinician will lose sign-in access until reactivated.'}</p><div className="table-actions"><Button variant={d.status === 'SUSPENDED' ? 'primary' : 'danger'} onClick={changeStatus} loading={mutation.loading}>Confirm</Button><Button variant="quiet" onClick={() => setConfirmStatus(false)}>Cancel</Button></div></Card> : null}
    {editing ? <Card className="admin-edit-card"><SectionTitle title="Edit doctor"/><form className="form-grid" onSubmit={save}><Field label="First name"><input name="firstName" defaultValue={d.firstName} required/></Field><Field label="Last name"><input name="lastName" defaultValue={d.lastName} required/></Field><Field label="Specialty"><input name="specialization" defaultValue={d.specialization} required/></Field><Field label="Qualification"><input name="qualification" defaultValue={d.qualification || ''}/></Field><Field label="Years of experience"><input name="yearsOfExperience" type="number" min="0" defaultValue={d.yearsOfExperience || 0}/></Field><div className="field-wide"><Button loading={mutation.loading}>Save changes</Button></div></form></Card> : null}
    <div className="admin-detail-grid"><Card><SectionTitle title="Professional profile"/><dl className="admin-facts"><div><dt>License</dt><dd>{d.licenseNumber}</dd></div><div><dt>Specialty</dt><dd>{d.specialization}</dd></div><div><dt>Qualification</dt><dd>{d.qualification || '—'}</dd></div><div><dt>Last updated</dt><dd>{stamp(d.updatedAt)}</dd></div></dl></Card><div className="admin-detail-stack"><Card><SectionTitle title="Account status"/><p><StatusBadge status={d.status}/> <span className="admin-subtle">{d.status === 'ACTIVE' ? 'Can sign in' : 'Sign-in is blocked'}</span></p><p className="admin-subtle">Role · Clinician<br/>Last active · {stamp(d.lastLoginAt)}</p></Card><Card><SectionTitle title="Recent activity"/>{activity.loading ? <Loader/> : activity.error ? <Alert>{activity.error}</Alert> : rows(activity.data).length ? <ul className="admin-activity">{rows(activity.data).map(item => <li key={item.id}>{item.action.split(':').at(-1).toLowerCase()} · {stamp(item.occurredAt)}</li>)}</ul> : <p>No status changes recorded yet.</p>}</Card></div></div>
  </div>;
}

export function AdminPatientsDirectory() {
  const [filters, setFilters] = useState({ search: '', status: '', from: '', to: '' });
  const [page, setPage] = useState(0);
  const patients = useAsync(() => api.get(`/api/v1/admin/patients${query({ ...filters, page, size: 10, sort: 'createdAt,desc' })}`), [filters.search, filters.status, filters.from, filters.to, page]);
  return <div className="admin-screen"><PageHeading title="Patient directory" description="Find and review patient account details." action={<InviteLink kind="patient" path="/register"/>}/><DirectoryFilters statusOptions={['ACTIVE', 'INACTIVE']} onApply={value => { setPage(0); setFilters(value); }}/>
    <DirectoryCard {...patients} page={page} setPage={setPage} empty={<EmptyState icon="users" title="No patients found"/>} columns={[
      { key: 'patient', label: 'Patient', render: p => <Link className="admin-row-link" to={`/admin/patients/${p.id}`}>{p.firstName} {p.lastName}</Link> },
      { key: 'patientNumber', label: 'Account ID' },
      { key: 'createdAt', label: 'Joined', render: p => date(p.createdAt) },
      { key: 'status', label: 'Status', render: p => <StatusBadge status={p.status}/> },
      { key: 'open', label: '', render: p => <Link className="admin-row-arrow" to={`/admin/patients/${p.id}`} aria-label={`Open ${p.firstName} ${p.lastName}`}><ArrowRight size={16}/></Link> },
    ]}/></div>;
}

export function AdminAppointmentOperations() {
  const [filters, setFilters] = useState({ search: '', status: '', from: '', to: '' });
  const [page, setPage] = useState(0);
  const [showCreate, setShowCreate] = useState(false);
  const visits = useAsync(() => api.get(`/api/v1/appointments/admin${query({ ...filters, page, size: 10, sort: 'appointmentDate,desc' })}`), [filters.search, filters.status, filters.from, filters.to, page]);
  const doctors = useAsync(() => api.get(`/api/v1/admin/doctors${query({ status: 'ACTIVE', size: 100 })}`), []);
  const patients = useAsync(() => api.get(`/api/v1/admin/patients${query({ status: 'ACTIVE', size: 100 })}`), []);
  const mutation = useMutation();
  async function create(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const values = Object.fromEntries(new FormData(form).entries());
    try {
      await mutation.run(() => api.post('/api/v1/appointments/admin', { ...values, patientId: Number(values.patientId), doctorId: Number(values.doctorId) }), 'Appointment created.');
      form.reset(); setShowCreate(false); await visits.reload();
    } catch {}
  }
  async function transition(visit, action) {
    try { await mutation.run(() => api.patch(`/api/v1/appointments/${visit.id}/${action}`), `Appointment marked ${action.replace('-', ' ')}.`); await visits.reload(); } catch {}
  }
  return <div className="admin-screen"><PageHeading title="Appointment operations" description="Monitor upcoming, completed and cancelled visits." action={<Button onClick={() => setShowCreate(value => !value)}>{showCreate ? 'Close' : 'Create appointment'}</Button>}/>
    <Alert tone="success">{mutation.success}</Alert><Alert>{mutation.error}</Alert>
    {showCreate && <Card className="admin-invite-card"><SectionTitle title="Create appointment" description="Choose an active patient and clinician, then a time within published availability."/><form className="form-grid" onSubmit={create}>
      <Field label="Patient"><select name="patientId" required defaultValue=""><option value="" disabled>Select patient</option>{rows(patients.data).map(p => <option key={p.id} value={p.id}>{p.firstName} {p.lastName} · {p.patientNumber}</option>)}</select></Field>
      <Field label="Clinician"><select name="doctorId" required defaultValue=""><option value="" disabled>Select clinician</option>{rows(doctors.data).map(d => <option key={d.id} value={d.id}>Dr. {d.firstName} {d.lastName} · {d.specialization}</option>)}</select></Field>
      <Field label="Date"><input name="date" type="date" min={new Date().toISOString().slice(0, 10)} required/></Field><Field label="Start time"><input name="startTime" type="time" required/></Field>
      <Field className="field-wide" label="Reason"><textarea name="reason" rows="2" maxLength="500"/></Field><div className="field-wide"><Button loading={mutation.loading}>Create appointment</Button></div>
    </form></Card>}
    <DirectoryFilters statusOptions={['BOOKED', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'NO_SHOW']} onApply={value => { setPage(0); setFilters(value); }}/>
    <DirectoryCard {...visits} page={page} setPage={setPage} empty={<EmptyState icon="calendar" title="No appointments found"/>} columns={[
      { key: 'date', label: 'Date & time', render: a => <strong>{date(a.date)} · {timeLabel(a.startTime)}</strong> },
      { key: 'patient', label: 'Patient', render: a => <Link className="admin-row-link" to={`/admin/patients/${a.patientId}`}>{a.patientName || `Patient #${a.patientId}`}</Link> },
      { key: 'doctor', label: 'Clinician', render: a => <Link className="admin-row-link" to={`/admin/doctors/${a.doctorId}`}>Dr. {a.doctorName || `#${a.doctorId}`}</Link> },
      { key: 'status', label: 'Status', render: a => <StatusBadge status={a.status}/> },
      { key: 'actions', label: 'Actions', render: a => ['BOOKED', 'CONFIRMED'].includes(a.status) ? <div className="table-actions"><Button size="sm" variant="secondary" onClick={() => transition(a, 'complete')}>Complete</Button><Button size="sm" variant="quiet" onClick={() => transition(a, 'no-show')}>No show</Button><Button size="sm" variant="quiet" onClick={() => transition(a, 'cancel')}>Cancel</Button></div> : null },
    ]}/>
  </div>;
}

export function AdminHospitalProfile() {
  const hospital = useAsync(() => api.get('/api/v1/hospital'), []);
  const mutation = useMutation();
  async function save(event) {
    event.preventDefault();
    const values = Object.fromEntries(new FormData(event.currentTarget).entries());
    try { await mutation.run(() => api.put('/api/v1/hospital', values), 'Hospital profile saved.'); await hospital.reload(); } catch {}
  }
  const h = hospital.data || {};
  return <div className="admin-screen"><PageHeading title="Hospital profile" description="Manage public contact, location and care settings."/>
    {hospital.error && <Alert>{hospital.error}</Alert>}{hospital.loading ? <Loader/> : <form onSubmit={save}>
      <Card className="admin-edit-card"><SectionTitle title="Public contact and location" description="These details appear in the hospital's public profile."/><Alert tone="success">{mutation.success}</Alert><Alert>{mutation.error}</Alert>
        <div className="form-grid"><Field label="Hospital name"><input name="name" defaultValue={h.name || ''} required/></Field><Field label="Registration number"><input name="registrationNumber" defaultValue={h.registrationNumber || ''}/></Field>
          <Field label="Main phone"><input name="contactPhone" type="tel" defaultValue={h.contactPhone || ''}/></Field><Field label="Support email"><input name="contactEmail" type="email" defaultValue={h.contactEmail || ''}/></Field>
          <Field className="field-wide" label="Address"><input name="addressLine" defaultValue={h.addressLine || ''}/></Field><Field label="City"><input name="city" defaultValue={h.city || ''}/></Field><Field label="State"><input name="state" defaultValue={h.state || ''}/></Field>
          <Field label="Postal code"><input name="postalCode" defaultValue={h.postalCode || ''}/></Field><Field label="Country"><input name="country" defaultValue={h.country || ''}/></Field>
          <Field className="field-wide" label="Public site"><input name="website" type="url" defaultValue={h.website || ''}/></Field>
        </div>
      </Card><Card className="admin-hospital-footer"><div><strong>Patient-facing profile</strong><p>Saved hospital details are available on the public site and care pages.</p><Link className="text-link" to="/">Preview public view <ArrowRight size={14}/></Link></div><Button loading={mutation.loading}>Save changes</Button></Card>
    </form>}
  </div>;
}

export function AdminPatientRecord() {
  const { id } = useParams();
  const patient = useAsync(() => api.get(`/api/v1/admin/patients/${id}`), [id]);
  if (patient.loading) return <Loader/>;
  if (patient.error) return <Alert>{patient.error}</Alert>;
  const p = patient.data;
  return <div className="admin-screen"><Link className="back-link" to="/admin/patients"><ArrowLeft size={16}/>Patient directory</Link><PageHeading title={`${p.firstName} ${p.lastName}`} description="Patient account overview."/><Card className="admin-profile-card"><dl className="admin-facts"><div><dt>Account ID</dt><dd>{p.patientNumber}</dd></div><div><dt>Account status</dt><dd><StatusBadge status={p.status}/></dd></div><div><dt>Joined</dt><dd>{date(p.createdAt)}</dd></div></dl></Card></div>;
}

const humanAction = action => {
  const [code, resource, outcome] = String(action).split(':');
  const labels = { APPROVE_DOCTOR_APPLICATION: 'Approved doctor application', REJECT_DOCTOR_APPLICATION: 'Rejected doctor application', CHANGE_DOCTOR_STATUS: outcome === 'ACTIVE' ? 'Reactivated doctor' : `Changed doctor status to ${(outcome || 'unknown').toLowerCase()}`, CREATE_ADMIN: 'Created administrator', CHANGE_ADMIN_STATUS: 'Changed administrator status', UPDATE_HOSPITAL_PROFILE: 'Updated hospital profile', CREATE_APPOINTMENT: 'Created appointment', CANCEL_APPOINTMENT: 'Cancelled appointment', COMPLETED_APPOINTMENT: 'Completed appointment', NO_SHOW_APPOINTMENT: 'Marked appointment no-show', CHANGE_PASSWORD: 'Changed password' };
  return { label: labels[code] || code.replaceAll('_', ' ').toLowerCase(), resource: resource ? `${code.includes('APPLICATION') ? 'APP' : code.includes('DOCTOR') ? 'DOC' : code.includes('ADMIN') ? 'ADM' : code.includes('APPOINTMENT') ? 'APT' : 'ID'}-${resource}` : '—' };
};

function exportCsv(items) {
  const fields = [['Time', 'Actor', 'Action', 'Resource', 'Patient ID'], ...items.map(item => [item.occurredAt, item.actorEmail, humanAction(item.action).label, humanAction(item.action).resource, item.patientId || ''])];
  const csv = fields.map(line => line.map(value => `"${String(value ?? '').replaceAll('"', '""')}"`).join(',')).join('\r\n');
  const href = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }));
  const link = document.createElement('a'); link.href = href; link.download = `astercare-audit-${new Date().toISOString().slice(0, 10)}.csv`; link.click(); URL.revokeObjectURL(href);
}

export function AdminAuditLog() {
  const [filters, setFilters] = useState({ search: '', category: '', from: '', to: '' });
  const [page, setPage] = useState(0);
  const [selected, setSelected] = useState(null);
  const [exporting, setExporting] = useState(false);
  const [exportError, setExportError] = useState('');
  const logs = useAsync(() => api.get(`/api/v1/admin/audit-logs${query({ ...filters, page, size: 20 })}`), [filters.search, filters.category, filters.from, filters.to, page]);
  async function downloadAll() {
    setExporting(true); setExportError('');
    try {
      const all = []; let index = 0; let chunk;
      do { chunk = await api.get(`/api/v1/admin/audit-logs${query({ ...filters, page: index, size: 500 })}`); all.push(...rows(chunk)); index += 1; } while (index < chunk.totalPages);
      exportCsv(all);
    } catch (error) { setExportError(error.message); }
    finally { setExporting(false); }
  }
  return <div className="admin-screen"><PageHeading title="Audit log" description="Trace sensitive actions and administrative changes." action={<Button onClick={downloadAll} loading={exporting} disabled={!logs.data?.totalElements}><Download size={15}/>Export log</Button>}/><Alert>{exportError}</Alert><DirectoryFilters filterLabel="Action" statusOptions={['DOCTOR', 'PATIENT', 'APPOINTMENT', 'HOSPITAL', 'ADMIN', 'PASSWORD']} onApply={value => { setPage(0); setFilters({ ...value, category: value.status }); }}/>
    <DirectoryCard {...logs} page={page} setPage={setPage} empty={<EmptyState icon="records" title="No audit events match these filters"/>} columns={[
      { key: 'occurredAt', label: 'Time', render: a => stamp(a.occurredAt) },
      { key: 'actorName', label: 'Actor' },
      { key: 'action', label: 'Action', render: a => humanAction(a.action).label },
      { key: 'resource', label: 'Resource', render: a => humanAction(a.action).resource },
      { key: 'open', label: '', render: a => <button className="admin-row-arrow" onClick={() => setSelected(selected?.id === a.id ? null : a)} aria-label={`View audit event ${a.id}`}><ArrowRight size={16}/></button> },
    ]}/>
    {selected ? <Card className="admin-audit-detail"><SectionTitle title="Audit event details" action={<Button variant="quiet" size="sm" onClick={() => setSelected(null)}>Close</Button>}/><dl className="admin-facts"><div><dt>Time</dt><dd>{stamp(selected.occurredAt)}</dd></div><div><dt>Actor</dt><dd>{selected.actorName} · {selected.actorEmail}</dd></div><div><dt>Action</dt><dd>{humanAction(selected.action).label}</dd></div><div><dt>Resource</dt><dd>{humanAction(selected.action).resource}</dd></div>{selected.patientId ? <div><dt>Patient ID</dt><dd>{selected.patientId}</dd></div> : null}</dl></Card> : null}
  </div>;
}

export function AdminNotifications() {
  const { user } = useAuth();
  const key = `astercare.admin.read-notifications.${user?.id || user?.email}`;
  const [readIds, setReadIds] = useState(() => { try { return JSON.parse(localStorage.getItem(key) || '[]'); } catch { return []; } });
  const applications = useAsync(() => api.get(`/api/v1/doctor-applications${query({ status: 'PENDING', size: 20 })}`), []);
  const audit = useAsync(() => api.get(`/api/v1/admin/audit-logs${query({ size: 20 })}`), []);
  const notices = useMemo(() => [
    ...rows(applications.data).map(a => ({ id: `app-${a.id}`, title: 'Application submitted', context: `Dr. ${a.firstName} ${a.lastName} · ${a.specialization}`, time: a.createdAt, to: '/admin/applications' })),
    ...rows(audit.data).filter(a => /CHANGE_DOCTOR_STATUS|CREATE_ADMIN|UPDATE_HOSPITAL_PROFILE/.test(a.action)).map(a => ({ id: `audit-${a.id}`, title: humanAction(a.action).label, context: a.actorEmail, time: a.occurredAt, to: '/admin/audit' })),
  ].sort((a, b) => new Date(b.time || 0) - new Date(a.time || 0)), [applications.data, audit.data]);
  function markRead(ids) { const next = [...new Set([...readIds, ...ids])]; setReadIds(next); localStorage.setItem(key, JSON.stringify(next)); }
  return <div className="admin-screen"><PageHeading title="Notifications" description="Operational alerts and application updates." action={<Button variant="secondary" onClick={() => markRead(notices.map(n => n.id))} disabled={!notices.length}>Mark all read</Button>}/>
    <DirectoryCard loading={applications.loading || audit.loading} error={applications.error || audit.error} data={{ content: notices, totalElements: notices.length }} page={0} setPage={() => {}} empty={<EmptyState icon="bell" title="No notifications"/>} columns={[
      { key: 'title', label: 'Alert', render: n => <Link className="admin-row-link" onClick={() => markRead([n.id])} to={n.to}>{n.title}</Link> },
      { key: 'context', label: 'Context' }, { key: 'time', label: 'Time', render: n => stamp(n.time) },
      { key: 'status', label: 'Status', render: n => <StatusBadge status={readIds.includes(n.id) ? 'READ' : 'NEW'}/> },
      { key: 'open', label: '', render: n => <Link className="admin-row-arrow" onClick={() => markRead([n.id])} to={n.to} aria-label={`Open ${n.title}`}><ArrowRight size={16}/></Link> },
    ]}/>
  </div>;
}

export function AdminSettings() {
  return <div className="admin-screen"><AccountSettings role="admin"/></div>;
}

export function AdminTeamWorkspace() {
  const admins = useAsync(() => api.get(`/api/v1/admins${query({ size: 50, sort: 'createdAt,desc' })}`), []);
  const doctors = useAsync(() => api.get(`/api/v1/admin/doctors${query({ size: 50, sort: 'updatedAt,desc' })}`), []);
  const mutation = useMutation();
  const [showInvite, setShowInvite] = useState(false);
  const [pendingAdmin, setPendingAdmin] = useState(null);
  async function create(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const values = Object.fromEntries(new FormData(form));
    try { await mutation.run(() => api.post('/api/v1/admins', values), 'Administrator account created.'); form.reset(); setShowInvite(false); await admins.reload(); } catch {}
  }
  async function change(admin) {
    const next = admin.status === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE';
    try { await mutation.run(() => api.patch(`/api/v1/admins/${admin.id}/status`, { status: next }), 'Access updated.'); setPendingAdmin(null); await admins.reload(); } catch {}
  }
  const staff = [...rows(admins.data).map(a => ({ ...a, role: 'Hospital admin', access: 'Full access', type: 'admin' })), ...rows(doctors.data).map(d => ({ ...d, role: 'Clinician', access: 'Clinical', type: 'doctor' }))];
  return <div className="admin-screen"><PageHeading title="Staff roles & access" description="Assign scoped roles and review administrator access." action={<Button onClick={() => setShowInvite(value => !value)}>{showInvite ? 'Close' : 'Invite staff'}</Button>}/><Alert tone="success">{mutation.success}</Alert><Alert>{mutation.error || admins.error || doctors.error}</Alert>
    {showInvite ? <Card className="admin-edit-card"><SectionTitle title="Invite hospital administrator" description="Creates an administrator with full hospital operations access."/><form className="form-grid" onSubmit={create}><Field label="First name"><input name="firstName" required/></Field><Field label="Last name"><input name="lastName" required/></Field><Field label="Email"><input name="email" type="email" required/></Field><Field label="Temporary password"><input name="password" type="password" minLength="12" required/></Field><div className="field-wide"><Button loading={mutation.loading}>Create administrator</Button></div></form></Card> : null}
    {pendingAdmin ? <Card className="admin-confirm"><strong>{pendingAdmin.status === 'ACTIVE' ? 'Suspend' : 'Reactivate'} {pendingAdmin.firstName} {pendingAdmin.lastName}?</strong><p>This changes their access to the admin console.</p><div className="table-actions"><Button onClick={() => change(pendingAdmin)} loading={mutation.loading}>Confirm</Button><Button variant="quiet" onClick={() => setPendingAdmin(null)}>Cancel</Button></div></Card> : null}
    <DirectoryCard loading={admins.loading || doctors.loading} error="" data={{ content: staff, totalElements: staff.length }} page={0} setPage={() => {}} empty={<EmptyState icon="users" title="No staff found"/>} columns={[
      { key: 'name', label: 'Staff member', render: s => <strong>{s.type === 'doctor' ? 'Dr. ' : ''}{s.firstName} {s.lastName}</strong> },
      { key: 'role', label: 'Role' },
      { key: 'lastLoginAt', label: 'Last active', render: s => stamp(s.lastLoginAt) },
      { key: 'access', label: 'Access state', render: s => <><span>{s.access}</span> <StatusBadge status={s.status}/></> },
      { key: 'manage', label: '', render: s => s.type === 'doctor' ? <Link className="text-link" to={`/admin/doctors/${s.id}`}>Manage <ArrowRight size={14}/></Link> : <Button size="sm" variant="quiet" onClick={() => setPendingAdmin(s)}>{s.status === 'ACTIVE' ? 'Suspend' : 'Reactivate'}</Button> },
    ]}/>
    <Card className="admin-team-note"><SectionTitle title="Review access regularly"/><p>Give each team member only the permissions needed for their work. Changes are recorded in the audit log.</p><Link className="text-link" to="/admin/audit">Review audit log <ArrowRight size={14}/></Link></Card>
  </div>;
}

export function AdminOverview() {
  const applications = useAsync(() => api.get(`/api/v1/doctor-applications${query({ status: 'PENDING', size: 20 })}`), []);
  const doctors = useAsync(() => api.get(`/api/v1/admin/doctors${query({ status: 'ACTIVE', size: 1 })}`), []);
  const appointments = useAsync(() => api.get(`/api/v1/appointments${query({ size: 100 })}`), []);
  const patients = useAsync(() => api.get(`/api/v1/admin/patients${query({ size: 1 })}`), []);
  const pending = rows(applications.data);
  const today = new Date().toLocaleDateString(undefined, { weekday: 'long', month: 'long', day: 'numeric' });
  return <div className="admin-screen admin-overview"><PageHeading title="Hospital operations" description={`${today} · Attention queue, staffing and today's activity.`} action={<Link className="button button-primary" to="/admin/applications">Review applications</Link>}/>
    <div className="admin-overview-grid"><Card className="admin-review-card"><div className="section-kicker">APPLICATIONS TO REVIEW</div><h2>{applications.loading ? 'Loading applications' : `${applications.data?.totalElements ?? 0} clinicians awaiting a decision`}</h2>{applications.error ? <Alert>{applications.error}</Alert> : pending.length ? <div className="admin-queue">{pending.slice(0, 3).map(a => <div key={a.id}><strong>Dr. {a.firstName} {a.lastName}</strong><span>{a.specialization}</span><Link to={`/admin/applications/${a.id}`}>Review →</Link></div>)}</div> : <p>No applications await review.</p>}</Card>
    <Card className="admin-staffing-card"><SectionTitle title="Clinic coverage"/><strong>{doctors.loading ? '—' : doctors.data?.totalElements ?? 0}</strong><p>active clinicians</p><div className="admin-track"><span/></div><Link className="button button-secondary" to="/admin/doctors">View clinicians</Link></Card>
    <Card><SectionTitle title="Patient activity"/><div className="admin-pulse-row"><span>Patient accounts</span><strong>{patients.loading ? '—' : patients.data?.totalElements ?? 0}</strong></div><div className="admin-pulse-row"><span>Appointments visible</span><strong>{appointments.loading ? '—' : appointments.data?.totalElements ?? 0}</strong></div><Link className="text-link" to="/admin/patients">Open patient directory <ArrowRight size={14}/></Link></Card>
    <Card><SectionTitle title="Operations pulse"/><div className="admin-pulse-row"><span>Appointments</span><strong>{appointments.data?.totalElements ?? '—'}</strong></div><div className="admin-pulse-row"><span>Pending applications</span><strong>{applications.data?.totalElements ?? '—'}</strong></div><div className="admin-pulse-row"><span>Active clinicians</span><strong>{doctors.data?.totalElements ?? '—'}</strong></div><div className="admin-pulse-row"><span>Patient accounts</span><strong>{patients.data?.totalElements ?? '—'}</strong></div></Card></div>
  </div>;
}
