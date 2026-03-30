// =============================================
// Layout Component — App Shell
// =============================================
// Wraps authenticated pages with Sidebar + content area.

import { Outlet } from 'react-router-dom';
import Sidebar from './Sidebar';

export default function Layout() {
  return (
    <div className="app-layout">
      <Sidebar />
      <main className="main-content fade-in">
        <Outlet />
      </main>
    </div>
  );
}
