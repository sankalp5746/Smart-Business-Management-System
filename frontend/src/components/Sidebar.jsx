// =============================================
// Sidebar Component — Navigation
// =============================================
// Persistent sidebar with navigation links, icons,
// and user profile section.

import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import {
  HiOutlineChartPie,
  HiOutlineBuildingOffice2,
  HiOutlineUsers,
  HiOutlineCube,
  HiOutlineShoppingCart,
  HiOutlineBell,
  HiOutlineArrowRightOnRectangle,
  HiOutlineXMark,
} from 'react-icons/hi2';

export default function Sidebar({ isOpen, closeSidebar }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
    if (window.innerWidth <= 768 && closeSidebar) {
      closeSidebar();
    }
  };

  const handleLinkClick = () => {
    if (window.innerWidth <= 768 && closeSidebar) {
      closeSidebar();
    }
  };

  const links = [
    { to: '/dashboard', icon: <HiOutlineChartPie />, label: 'Dashboard' },
    { to: '/company', icon: <HiOutlineBuildingOffice2 />, label: 'Company' },
    { to: '/employees', icon: <HiOutlineUsers />, label: 'Employees' },
    { to: '/products', icon: <HiOutlineCube />, label: 'Products' },
    { to: '/orders', icon: <HiOutlineShoppingCart />, label: 'Orders' },
    { to: '/notifications', icon: <HiOutlineBell />, label: 'Notifications' },
  ];

  // Get initials for avatar
  const initials = user?.name
    ?.split(' ')
    .map((n) => n[0])
    .join('')
    .toUpperCase()
    .slice(0, 2) || '??';

  return (
    <aside className={`sidebar ${isOpen ? 'open' : ''}`}>
      {/* Mobile Close Button */}
      <button className="sidebar-close-btn" onClick={closeSidebar}>
        <HiOutlineXMark />
      </button>

      {/* Brand */}
      <div className="sidebar-brand">
        <div className="sidebar-brand-icon">📊</div>
        <div>
          <h2>BMS</h2>
          <span>Business Manager</span>
        </div>
      </div>

      {/* Navigation Links */}
      <nav className="sidebar-nav">
        <div className="sidebar-section">Main Menu</div>
        {links.map((link) => (
          <NavLink
            key={link.to}
            to={link.to}
            onClick={handleLinkClick}
            className={({ isActive }) =>
              `sidebar-link ${isActive ? 'active' : ''}`
            }
          >
            {link.icon}
            {link.label}
          </NavLink>
        ))}

        <div className="sidebar-section">Account</div>
        <div className="sidebar-link" onClick={handleLogout}>
          <HiOutlineArrowRightOnRectangle />
          Logout
        </div>
      </nav>

      {/* User Profile */}
      <div className="sidebar-footer">
        <div className="sidebar-user">
          <div className="sidebar-avatar">{initials}</div>
          <div className="sidebar-user-info">
            <div className="sidebar-user-name">{user?.name}</div>
            <div className="sidebar-user-role">
              {user?.role} · {user?.companyName}
            </div>
          </div>
        </div>
      </div>
    </aside>
  );
}
