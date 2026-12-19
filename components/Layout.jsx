import { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

const LINKS = {
  EMPLOYEE: [
    { to: '/employee', label: 'Dashboard', end: true },
    { to: '/employee/projects', label: 'My projects' },
  ],
  MANAGER: [
    { to: '/manager', label: 'Dashboard', end: true },
    { to: '/manager/projects', label: 'Projects', end: true },
    { to: '/manager/projects/new', label: 'Add project' },
    { to: '/manager/progress', label: 'Employee progress' },
  ],
};

export default function Layout() {
  const { user, signOut } = useAuth();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);

  const logout = () => {
    signOut();
    navigate('/login', { replace: true });
  };

  return (
    <div className="shell">
      <aside className={`sidebar ${open ? 'open' : ''}`}>
        <div className="brand">TaskFlow</div>
        <nav>
          {LINKS[user.role].map((l) => (
            <NavLink key={l.to} to={l.to} end={l.end} onClick={() => setOpen(false)}>
              {l.label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-foot">
          <div className="who">
            <strong>{user.username}</strong>
            <span>{user.role === 'MANAGER' ? 'Manager' : 'Employee'}</span>
          </div>
          <button className="btn ghost" onClick={logout}>Log out</button>
        </div>
      </aside>
      <div className="main">
        <header className="topbar">
          <button className="menu-btn" aria-label="Toggle menu" onClick={() => setOpen((o) => !o)}>☰</button>
          <span className="brand-sm">TaskFlow</span>
        </header>
        <main className="content"><Outlet /></main>
      </div>
    </div>
  );
}
