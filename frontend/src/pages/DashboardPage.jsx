// =============================================
// Dashboard Page — Business Analytics Overview
// =============================================
// Displays key metrics: sales, orders, employees, products.
// Includes charts (Recharts) and low-stock alerts.

import { useState, useEffect } from 'react';
import API from '../api/axios';
import {
  HiOutlineCurrencyDollar,
  HiOutlineShoppingCart,
  HiOutlineUsers,
  HiOutlineCube,
  HiOutlineExclamationTriangle,
} from 'react-icons/hi2';
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip,
  ResponsiveContainer, PieChart, Pie, Cell, Legend,
} from 'recharts';

// Chart color palette
const COLORS = ['#6366f1', '#06b6d4', '#22c55e', '#f59e0b', '#ef4444', '#8b5cf6'];

export default function DashboardPage() {
  const [data, setData] = useState(null);
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadDashboard();
  }, []);

  const loadDashboard = async () => {
    try {
      const [dashRes, ordersRes] = await Promise.all([
        API.get('/dashboard'),
        API.get('/orders'),
      ]);
      setData(dashRes.data);
      setOrders(ordersRes.data);
    } catch (err) {
      console.error('Dashboard load error:', err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="loading-page"><div className="spinner" /></div>;
  }

  // Prepare chart data from recent orders
  const recentOrders = orders.slice(0, 7).map((o, i) => ({
    name: `Order #${o.id}`,
    total: parseFloat(o.totalAmount),
  }));

  // Product distribution for pie chart
  const lowStockData = [
    { name: 'Low Stock', value: data?.lowStockProducts?.length || 0 },
    { name: 'In Stock', value: Math.max(0, (data?.totalProducts || 0) - (data?.lowStockProducts?.length || 0)) },
  ];

  return (
    <div className="fade-in">
      {/* Page Header */}
      <div className="page-header">
        <div>
          <h1 className="page-title">Dashboard</h1>
          <p className="page-subtitle">Your business performance at a glance</p>
        </div>
      </div>

      {/* Stat Cards */}
      <div className="stats-grid">
        <div className="glass-card stat-card slide-up">
          <div className="stat-icon blue"><HiOutlineCurrencyDollar /></div>
          <div className="stat-label">Total Revenue</div>
          <div className="stat-value">
            ₹{parseFloat(data?.totalSales || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
          </div>
        </div>

        <div className="glass-card stat-card slide-up">
          <div className="stat-icon cyan"><HiOutlineShoppingCart /></div>
          <div className="stat-label">Total Orders</div>
          <div className="stat-value">{data?.totalOrders || 0}</div>
        </div>

        <div className="glass-card stat-card slide-up">
          <div className="stat-icon green"><HiOutlineUsers /></div>
          <div className="stat-label">Active Employees</div>
          <div className="stat-value">{data?.totalEmployees || 0}</div>
        </div>

        <div className="glass-card stat-card slide-up">
          <div className="stat-icon amber"><HiOutlineCube /></div>
          <div className="stat-label">Total Products</div>
          <div className="stat-value">{data?.totalProducts || 0}</div>
        </div>
      </div>

      {/* Charts */}
      <div className="charts-grid">
        {/* Revenue Bar Chart */}
        <div className="glass-card chart-card">
          <h3>Recent Order Revenue</h3>
          {recentOrders.length > 0 ? (
            <ResponsiveContainer width="100%" height={280}>
              <BarChart data={recentOrders}>
                <CartesianGrid strokeDasharray="3 3" stroke="#2a2a4a" />
                <XAxis dataKey="name" tick={{ fill: '#94a3b8', fontSize: 12 }} />
                <YAxis tick={{ fill: '#94a3b8', fontSize: 12 }} />
                <Tooltip
                  contentStyle={{
                    background: '#1e1e3a',
                    border: '1px solid rgba(99,102,241,0.15)',
                    borderRadius: '8px',
                    color: '#f1f5f9',
                  }}
                />
                <Bar dataKey="total" fill="#6366f1" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          ) : (
            <div className="empty-state">
              <p>No orders yet. Create your first order!</p>
            </div>
          )}
        </div>

        {/* Inventory Pie Chart */}
        <div className="glass-card chart-card">
          <h3>Inventory Health</h3>
          {data?.totalProducts > 0 ? (
            <ResponsiveContainer width="100%" height={280}>
              <PieChart>
                <Pie
                  data={lowStockData}
                  cx="50%"
                  cy="50%"
                  innerRadius={60}
                  outerRadius={100}
                  paddingAngle={5}
                  dataKey="value"
                >
                  {lowStockData.map((_, index) => (
                    <Cell key={index} fill={index === 0 ? '#ef4444' : '#22c55e'} />
                  ))}
                </Pie>
                <Legend
                  formatter={(value) => <span style={{ color: '#94a3b8' }}>{value}</span>}
                />
                <Tooltip
                  contentStyle={{
                    background: '#1e1e3a',
                    border: '1px solid rgba(99,102,241,0.15)',
                    borderRadius: '8px',
                    color: '#f1f5f9',
                  }}
                />
              </PieChart>
            </ResponsiveContainer>
          ) : (
            <div className="empty-state">
              <p>Add products to see inventory health.</p>
            </div>
          )}
        </div>
      </div>

      {/* Low Stock Alerts */}
      {data?.lowStockProducts?.length > 0 && (
        <div className="glass-card" style={{ padding: 'var(--space-6)' }}>
          <h3 style={{ marginBottom: 'var(--space-4)', display: 'flex', alignItems: 'center', gap: '8px' }}>
            <HiOutlineExclamationTriangle style={{ color: 'var(--warning-400)' }} />
            Low Stock Alerts ({data.lowStockProducts.length})
          </h3>
          {data.lowStockProducts.map((p) => (
            <div key={p.id} className="alert-item">
              <div className="alert-icon"><HiOutlineExclamationTriangle /></div>
              <div className="alert-text">
                <strong>{p.name}</strong>
                <span>Only {p.quantity} left (threshold: {p.lowStockThreshold})</span>
              </div>
              <span className="badge badge-danger">{p.quantity} units</span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
