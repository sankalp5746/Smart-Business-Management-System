// =============================================
// Layout Component — App Shell
// =============================================
// Wraps authenticated pages with Sidebar + content area.

import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import { HiOutlineBars3 } from 'react-icons/hi2';
import Sidebar from './Sidebar';

export default function Layout() {
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);

  const toggleSidebar = () => setIsSidebarOpen(!isSidebarOpen);
  const closeSidebar = () => setIsSidebarOpen(false);

  return (
    <div className="app-layout">
      {/* Mobile Top Header */}
      <header className="mobile-header">
        <div className="mobile-header-brand">
          <div className="mobile-header-brand-icon">📊</div>
          <h2>BMS</h2>
        </div>
        <button className="mobile-menu-btn" onClick={toggleSidebar} aria-label="Open Menu">
          <HiOutlineBars3 />
        </button>
      </header>

      {/* Sidebar Overlay */}
      <div 
        className={`sidebar-backdrop ${isSidebarOpen ? 'show' : ''}`}
        onClick={closeSidebar}
      />

      <Sidebar isOpen={isSidebarOpen} closeSidebar={closeSidebar} />
      
      <main className="main-content fade-in">
        <Outlet />
      </main>
    </div>
  );
}
