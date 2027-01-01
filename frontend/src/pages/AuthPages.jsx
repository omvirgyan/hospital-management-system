import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { ArrowLeft, ArrowRight, ShieldCheck } from 'lucide-react';
import { useAuth } from '../app/AuthProvider.jsx';
import { useTheme } from '../app/theme.jsx';
import { ApiError } from '../lib/api.js';
import { Alert, Brand, Button, Field } from '../components/ui.jsx';
import { Moon, Sun } from 'lucide-react';

function AuthFrame({ eyebrow, title, description, children, note }) {
  const {theme,toggleTheme}=useTheme();
  return <main className="auth-page"><section className="auth-visual"><Brand /><div className="auth-visual-copy"><div className="section-kicker">{eyebrow}</div><h1>Care, connected<br /><em>around you.</em></h1><p>{description}</p><div className="auth-visual-note"><ShieldCheck size={18} /><span>Private access for your hospital care journey.</span></div></div><div className="auth-visual-bottom">AsterCare · Hospital services</div></section><section className="auth-form-area"><div className="auth-top-links"><button className="icon-button" onClick={toggleTheme} aria-label={`Switch to ${theme==='light'?'dark':'light'} mode`}>{theme==='light'?<Moon size={18}/>:<Sun size={18}/>}</button><Link to="/" className="back-link"><ArrowLeft size={15} /> Back to home</Link></div><div className="auth-form-wrap"><div className="section-kicker">{eyebrow}</div><h2>{title}</h2><p>{note}</p>{children}</div><small className="auth-legal">By continuing, you agree to our <Link to="/terms">Terms</Link> and <Link to="/privacy">Privacy notice</Link>.</small></section></main>;
}

export function LoginPage() {
  const { signIn } = useAuth(); const navigate = useNavigate(); const location = useLocation();
  const [error, setError] = useState(''); const [busy, setBusy] = useState(false);
  const destination = location.state?.from || '/';
  async function submit(e) { e.preventDefault(); setBusy(true); setError(''); const form = new FormData(e.currentTarget); try { const user = await signIn(form.get('email'), form.get('password')); navigate(location.state?.from || (user.role === 'DOCTOR' ? '/doctor' : user.role === 'HOSPITAL_ADMIN' ? '/admin' : '/patient'), { replace: true }); } catch (reason) { setError(reason instanceof ApiError && reason.status === 401 ? 'Email or password is incorrect, or this doctor account is still awaiting approval.' : reason.message); } finally { setBusy(false); } }
  return <AuthFrame eyebrow="WELCOME BACK" title="Sign in to AsterCare" description="Your appointments, records, and care team come together in one secure place." note="Use your hospital account to continue."><Alert>{error}</Alert><form className="auth-form" onSubmit={submit}><Field label="Email address"><input name="email" type="email" autoComplete="email" required autoFocus /></Field><Field label="Password"><input name="password" type="password" autoComplete="current-password" required /></Field><Button className="button-block" loading={busy}>Sign in <ArrowRight size={16} /></Button></form><div className="auth-switch">New to AsterCare? <Link to="/register">Create a patient account</Link></div><div className="auth-divider"><span>Joining as a doctor?</span><Link to="/apply/doctor">Apply to join our team</Link></div></AuthFrame>;
}

export function RegisterPage() {
  const { signUp } = useAuth(); const navigate = useNavigate(); const [error, setError] = useState(''); const [busy, setBusy] = useState(false);
  async function submit(e) { e.preventDefault(); setBusy(true); setError(''); const f = new FormData(e.currentTarget); try { await signUp({ firstName: f.get('firstName'), lastName: f.get('lastName'), dateOfBirth: f.get('dateOfBirth'), email: f.get('email'), password: f.get('password') }); navigate('/patient', { replace: true }); } catch (reason) { setError(reason.message); } finally { setBusy(false); } }
  return <AuthFrame eyebrow="PATIENT ACCOUNT" title="Create your account" description="Get a clearer view of your care journey and stay connected with your hospital team." note="For patients. Doctor accounts are created after an application is approved."><Alert>{error}</Alert><form className="auth-form form-grid" onSubmit={submit}><Field label="First name"><input name="firstName" autoComplete="given-name" required /></Field><Field label="Last name"><input name="lastName" autoComplete="family-name" required /></Field><Field label="Date of birth"><input name="dateOfBirth" type="date" required /></Field><Field label="Email address"><input name="email" type="email" autoComplete="email" required /></Field><Field className="field-wide" label="Create a password" hint="At least 8 characters, uppercase, lowercase, number and symbol."><input name="password" type="password" autoComplete="new-password" minLength="8" required /></Field><div className="field-wide"><Button className="button-block" loading={busy}>Create patient account <ArrowRight size={16} /></Button></div></form><div className="auth-switch">Already have an account? <Link to="/login">Sign in</Link></div></AuthFrame>;
}
