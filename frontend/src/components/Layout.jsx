import { BriefcaseBusiness, Bookmark, LayoutDashboard, LogOut, Search, Shield, UserRound } from 'lucide-react';
import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Layout() {
  const { user, logout } = useAuth();
  const dashboardPath = user?.role === 'EMPLOYER' ? '/employer' : user?.role === 'ADMIN' ? '/admin' : '/student';

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <BriefcaseBusiness size={28} />
          <div>
            <strong>JobPortal</strong>
            <span>{user?.role}</span>
          </div>
        </div>
        <nav className="nav">
          <NavLink to={dashboardPath}><LayoutDashboard size={18} />Dashboard</NavLink>
          <NavLink to="/jobs"><Search size={18} />Jobs</NavLink>
          {user?.role === 'STUDENT' && <NavLink to="/saved"><Bookmark size={18} />Saved</NavLink>}
          {user?.role === 'ADMIN' && <NavLink to="/admin"><Shield size={18} />Admin</NavLink>}
        </nav>
        <div className="account">
          <UserRound size={18} />
          <div>
            <strong>{user?.name}</strong>
            <span>{user?.email}</span>
          </div>
        </div>
        <button className="ghost-button" onClick={logout}><LogOut size={18} /> Logout</button>
      </aside>
      <main className="content">
        <Outlet />
      </main>
    </div>
  );
}
