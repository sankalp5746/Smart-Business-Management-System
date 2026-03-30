// =============================================
// Notifications Page — Alert Center
// =============================================
// Shows low stock warnings and system alerts.

import { useState, useEffect } from 'react';
import API from '../api/axios';
import { HiOutlineBell, HiOutlineExclamationTriangle, HiOutlineCheckCircle } from 'react-icons/hi2';

export default function NotificationsPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    API.get('/notifications').then((res) => setData(res.data)).catch(console.error).finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="loading-page"><div className="spinner" /></div>;

  return (
    <div className="fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Notifications</h1>
          <p className="page-subtitle">Stay on top of important alerts</p>
        </div>
      </div>

      {data?.hasAlerts ? (
        <div className="glass-card" style={{ padding: 'var(--space-6)' }}>
          <h3 style={{ marginBottom: 'var(--space-4)', display: 'flex', alignItems: 'center', gap: '8px' }}>
            <HiOutlineExclamationTriangle style={{ color: 'var(--warning-400)' }} />
            Low Stock Warnings ({data.lowStockCount})
          </h3>
          {data.lowStockProducts.map((p) => (
            <div key={p.id} className="alert-item">
              <div className="alert-icon"><HiOutlineExclamationTriangle /></div>
              <div className="alert-text">
                <strong>{p.name}</strong>
                <span>Only {p.quantity} units remaining (threshold: {p.lowStockThreshold})</span>
              </div>
              <span className="badge badge-danger">{p.quantity} left</span>
            </div>
          ))}
        </div>
      ) : (
        <div className="glass-card empty-state">
          <HiOutlineCheckCircle style={{ color: 'var(--success-400)' }} />
          <h3>All Clear!</h3>
          <p>No alerts at this time. All stock levels are healthy.</p>
        </div>
      )}
    </div>
  );
}
