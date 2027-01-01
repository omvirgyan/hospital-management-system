import { Link, NavLink, useNavigate } from 'react-router-dom';
import {
  Activity, ArrowDown, ArrowLeft, ArrowRight, ArrowUpRight, Bell, CalendarDays, Check,
  CheckCircle2, ChevronDown, CircleHelp, ClipboardList, Clock3, FileText, HeartPulse,
  Home, Hospital, LogOut, Menu, Moon, Search, Settings, ScrollText, ShieldCheck, Sun, Stethoscope,
  UserRound, Users, X,
} from 'lucide-react';
import { useEffect, useState } from 'react';
import { useAuth } from '../app/AuthProvider.jsx';
import { useTheme } from '../app/theme.jsx';
import { api } from '../lib/api.js';

const iconMap = { home: Home, calendar: CalendarDays, records: Activity, prescription: ClipboardList, file: FileText, user: UserRound, users: Users, clipboard: ClipboardList, stethoscope: Stethoscope, hospital: Hospital, shield: ShieldCheck, bell: Bell, settings: Settings, audit: ScrollText, help: CircleHelp, clock: Clock3, check: Check, search: Search, arrow: ArrowRight, up: ArrowUpRight, down: ArrowDown };

export function Icon({ name = 'records', size = 18, ...props }) {
  const Component = iconMap[name] || Activity;
  return <Component size={size} strokeWidth={1.8} aria-hidden="true" {...props} />;
}

export function Brand({ inverse = false }) {
  return <Link to="/" className={`brand ${inverse ? 'brand-inverse' : ''}`} aria-label="AsterCare home"><span className="brand-mark">✚</span><span>AsterCare</span></Link>;
}

export function Button({ children, variant = 'primary', size = 'md', className = '', loading = false, disabled, ...props }) {
  return <button className={`button button-${variant} button-${size} ${className}`} disabled={disabled || loading} {...props}>{loading ? <span className="spinner" aria-hidden="true" /> : null}{children}</button>;
}

export function Badge({ children, tone = 'neutral' }) { return <span className={`badge badge-${tone}`}>{children}</span>; }

export function Field({ label, hint, error, children, className = '' }) {
  return <label className={`field ${className}`}><span className="field-label">{label}</span>{children}{error ? <span className="field-error">{error}</span> : hint ? <span className="field-hint">{hint}</span> : null}</label>;
}

export function PageHeading({ eyebrow, title, description, action, className = '' }) {
  return <div className={`page-heading ${className}`}><div>{eyebrow ? <div className="eyebrow">{eyebrow}</div> : null}<h1>{title}</h1>{description ? <p>{description}</p> : null}</div>{action ? <div className="page-heading-action">{action}</div> : null}</div>;
}

export function Card({ children, className = '', ...props }) { return <section className={`card ${className}`} {...props}>{children}</section>; }

export function Alert({ children, tone = 'error', onDismiss }) {
  if (!children) return null;
  return <div className={`alert alert-${tone}`} role={tone === 'error' ? 'alert' : 'status'}>{tone === 'success' ? <CheckCircle2 size={17} /> : <ShieldCheck size={17} />}<span>{children}</span>{onDismiss ? <button className="icon-button alert-close" onClick={onDismiss} aria-label="Dismiss"><X size={15} /></button> : null}</div>;
}

export function Loader({ full = false, label = 'Loading your information' }) { return <div className={`loader-wrap ${full ? 'loader-full' : ''}`} role="status"><span className="loader-ring" /><span>{label}</span></div>; }

export function EmptyState({ icon = 'records', title, description, action }) { return <div className="empty-state"><span className="empty-icon"><Icon name={icon} size={22} /></span><h3>{title}</h3>{description ? <p>{description}</p> : null}{action}</div>; }

export function Notice({ title, actionTo = '/', actionLabel = 'Go home' }) { return <main className="notice-page"><div className="notice-card"><Brand /><div className="notice-symbol"><CircleHelp size={25} /></div><h1>{title}</h1><p>We couldn’t find the page you requested.</p><Button onClick={() => { window.location.href = actionTo; }}>{actionLabel}</Button></div></main>; }

function NavGroup({ title, nav, onNavigate }) {
  return <div className="nav-group"><div className="nav-title">{title}</div>{nav.map((item) => <NavLink key={item.to} to={item.to} end={item.end} onClick={onNavigate} className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}><Icon name={item.icon} size={17} /><span>{item.label}</span></NavLink>)}</div>;
}

export function AppShell({ title, nav, children }) {
  const { user, signOut } = useAuth();
  const { theme, toggleTheme } = useTheme();
  const [mobileOpen, setMobileOpen] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const [hospitalName, setHospitalName] = useState('Hospital workspace');
  const navigate = useNavigate();
  const patient = user?.role === 'PATIENT';
  const doctor = user?.role === 'DOCTOR';
  const admin = user?.role === 'HOSPITAL_ADMIN';
  const displayName = user?.email?.split('@')[0] || 'Account';
  const roleLabel = patient ? 'Patient account' : doctor ? 'Clinician' : 'Hospital admin';

  useEffect(() => {
    if (!admin) return;
    let active = true;
    api.get('/api/v1/hospital').then(hospital => { if (active && hospital?.name) setHospitalName(hospital.name); }).catch(() => {});
    return () => { active = false; };
  }, [admin]);

  async function logout() { await signOut(); navigate('/'); }

  return <div className={`app-layout ${admin ? 'admin-shell' : ''}`}>
    <button className="mobile-scrim" hidden={!mobileOpen} onClick={() => setMobileOpen(false)} aria-label="Close navigation" />
    <aside className={`sidebar ${mobileOpen ? 'sidebar-open' : ''}`}>
      <div className="sidebar-brand"><Brand /></div>
      <NavGroup title={patient ? 'PATIENT SPACE' : doctor ? 'CLINICIAN WORKSPACE' : 'ADMIN CONSOLE'} nav={nav} onNavigate={() => setMobileOpen(false)} />
      <div className="sidebar-support">{admin ? <><strong>Hospital workspace</strong><Link to="/admin/hospital">{hospitalName}</Link></> : <><strong>Need help?</strong><Link to="/help">Visit help center <ArrowUpRight size={14} /></Link></>}</div>
      <div className="sidebar-bottom">
        <div className="profile-chip"><span className="avatar">{displayName.slice(0, 2).toUpperCase()}</span><span><strong>{displayName}</strong><small>{roleLabel}</small></span><ChevronDown size={14} /></div>
      </div>
    </aside>
    <div className="app-main">
      <header className="topbar"><button className="icon-button mobile-menu" onClick={() => setMobileOpen(true)} aria-label="Open navigation"><Menu size={19} /></button><div className="breadcrumbs"><Link to={patient ? '/patient' : doctor ? '/doctor' : '/admin'}>{patient ? 'My care' : doctor ? 'Clinician space' : 'Hospital'}</Link><span>/</span><span>{title}</span></div><div className="topbar-actions">{admin ? <form className="topbar-search" onSubmit={event => { event.preventDefault(); navigate(`/admin/doctors?search=${encodeURIComponent(searchTerm.trim())}`); }}><input value={searchTerm} onChange={event => setSearchTerm(event.target.value)} placeholder="Search admin console" aria-label="Search admin console"/></form> : <Link className="top-help" to="/help"><CircleHelp size={17} /> Help</Link>}{admin ? <Link className="icon-button" to="/admin/notifications" aria-label="Notifications"><Bell size={18}/></Link> : null}<button className="icon-button" onClick={toggleTheme} aria-label={`Switch to ${theme === 'light' ? 'dark' : 'light'} mode`}>{theme === 'light' ? <Moon size={18} /> : <Sun size={18} />}</button><button className="icon-button" onClick={logout} aria-label="Sign out"><LogOut size={18} /></button><span className="top-avatar">{displayName.slice(0, 2).toUpperCase()}</span><span className="top-name">{displayName}</span></div></header>
      <main className="app-content" onClick={() => mobileOpen && setMobileOpen(false)}>{children}</main>
    </div>
  </div>;
}

export function DataTable({ columns, rows, rowKey = 'id', empty, onRowClick }) {
  if (!rows?.length) return empty || <EmptyState title="Nothing here yet" description="There are no records to show." />;
  return <div className="table-scroll"><table className="data-table"><thead><tr>{columns.map((column) => <th key={column.key}>{column.label}</th>)}</tr></thead><tbody>{rows.map((row, index) => <tr key={row[rowKey] ?? index} onClick={() => onRowClick?.(row)} className={onRowClick ? 'row-clickable' : ''}>{columns.map((column) => <td key={column.key}>{column.render ? column.render(row) : row[column.key] || '—'}</td>)}</tr>)}</tbody></table></div>;
}

export function StatusBadge({ status }) {
  const normalized = String(status || 'UNKNOWN').toUpperCase();
  const tone = ['ACTIVE', 'APPROVED', 'CONFIRMED', 'COMPLETED', 'AVAILABLE', 'FULFILLED'].includes(normalized) ? 'success'
    : ['PENDING', 'IN_PROGRESS', 'SCHEDULED', 'BOOKED', 'NEW'].includes(normalized) ? 'warning'
      : ['CANCELLED', 'REJECTED', 'SUSPENDED', 'INACTIVE', 'NO_SHOW', 'EXPIRED'].includes(normalized) ? 'danger' : 'neutral';
  return <Badge tone={tone}>{normalized.replaceAll('_', ' ')}</Badge>;
}

export function SectionTitle({ title, description, action }) { return <div className="section-title"><div><h2>{title}</h2>{description ? <p>{description}</p> : null}</div>{action}</div>; }

export function Avatar({ name = 'AC', photo, size = 'md' }) { return photo ? <img className={`avatar-img avatar-${size}`} src={photo} alt={name} /> : <span className={`avatar avatar-${size}`} aria-label={name}>{String(name).split(/\s+/).map((part) => part[0]).slice(0, 2).join('').toUpperCase()}</span>; }

export function BackLink({ to = '/', children = 'Back' }) { return <Link className="back-link" to={to}><ArrowLeft size={16} />{children}</Link>; }
