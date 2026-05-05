import { useState } from 'react';
import { BriefcaseBusiness, LockKeyhole, Mail, UserRound } from 'lucide-react';
import { Navigate, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function AuthPage() {
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState({ name: '', email: '', password: '', role: 'STUDENT' });
  const [error, setError] = useState('');
  const { login, register, isAuthenticated, user } = useAuth();
  const navigate = useNavigate();

  if (isAuthenticated) {
    const path = user?.role === 'EMPLOYER' ? '/employer' : user?.role === 'ADMIN' ? '/admin' : '/student';
    return <Navigate to={path} replace />;
  }

  const submit = async (event) => {
    event.preventDefault();
    setError('');
    try {
      const loggedUser = mode === 'login'
        ? await login({ email: form.email, password: form.password })
        : await register(form);
      navigate(loggedUser.role === 'EMPLOYER' ? '/employer' : loggedUser.role === 'ADMIN' ? '/admin' : '/student', { replace: true });
    } catch (err) {
      setError(err.response?.data?.message || 'Authentication failed');
    }
  };

  return (
    <main className="auth-page">
      <section className="auth-panel">
        <div className="auth-brand">
          <BriefcaseBusiness size={34} />
          <div>
            <h1>JobPortal</h1>
            <p>Secure career management for students, employers, and admins.</p>
          </div>
        </div>

        <div className="mode-switch">
          <button className={mode === 'login' ? 'active' : ''} onClick={() => setMode('login')}>Login</button>
          <button className={mode === 'register' ? 'active' : ''} onClick={() => setMode('register')}>Register</button>
        </div>

        <form onSubmit={submit} className="auth-form">
          {mode === 'register' && (
            <label><UserRound size={18} /><input placeholder="Full name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required /></label>
          )}
          <label><Mail size={18} /><input type="email" placeholder="Email address" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required /></label>
          <label><LockKeyhole size={18} /><input type="password" placeholder="Password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required /></label>
          {mode === 'register' && (
            <select value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })}>
              <option value="STUDENT">Student</option>
              <option value="EMPLOYER">Employer</option>
              <option value="ADMIN">Admin</option>
            </select>
          )}
          {error && <div className="error">{error}</div>}
          <button className="primary-button" type="submit">{mode === 'login' ? 'Login' : 'Create account'}</button>
        </form>
      </section>
    </main>
  );
}
