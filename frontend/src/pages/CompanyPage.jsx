// =============================================
// Company Page — Organization Management
// =============================================
// View and edit company details.

import { useState, useEffect } from 'react';
import API from '../api/axios';
import { toast } from 'react-toastify';
import { HiOutlineBuildingOffice2, HiOutlinePencil } from 'react-icons/hi2';

export default function CompanyPage() {
  const [company, setCompany] = useState(null);
  const [editing, setEditing] = useState(false);
  const [form, setForm] = useState({ name: '', industry: '' });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadCompany();
  }, []);

  const loadCompany = async () => {
    try {
      const { data } = await API.get('/company');
      setCompany(data);
      setForm({ name: data.name, industry: data.industry || '' });
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleSave = async () => {
    try {
      const { data } = await API.put('/company', form);
      setCompany(data);
      setEditing(false);
      toast.success('Company updated!');
    } catch (err) {
      toast.error('Update failed');
    }
  };

  if (loading) return <div className="loading-page"><div className="spinner" /></div>;

  return (
    <div className="fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Company</h1>
          <p className="page-subtitle">Manage your organization details</p>
        </div>
        {!editing && (
          <button className="btn btn-primary" onClick={() => setEditing(true)}>
            <HiOutlinePencil /> Edit
          </button>
        )}
      </div>

      <div className="glass-card" style={{ padding: 'var(--space-8)', maxWidth: '600px' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-4)', marginBottom: 'var(--space-6)' }}>
          <div className="stat-icon blue" style={{ width: 56, height: 56, fontSize: '1.5rem' }}>
            <HiOutlineBuildingOffice2 />
          </div>
          <div>
            <h2 style={{ fontSize: '1.3rem', fontWeight: 700 }}>{company?.name}</h2>
            <span className="badge badge-primary">{company?.industry || 'No Industry'}</span>
          </div>
        </div>

        {editing ? (
          <>
            <div className="form-group">
              <label className="form-label">Company Name</label>
              <input
                className="form-input"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label className="form-label">Industry</label>
              <select
                className="form-select"
                value={form.industry}
                onChange={(e) => setForm({ ...form, industry: e.target.value })}
              >
                <option value="">Select industry</option>
                <option value="Retail">Retail</option>
                <option value="Manufacturing">Manufacturing</option>
                <option value="Technology">Technology</option>
                <option value="Healthcare">Healthcare</option>
                <option value="Food & Beverage">Food & Beverage</option>
                <option value="Services">Services</option>
                <option value="Other">Other</option>
              </select>
            </div>
            <div className="modal-actions">
              <button className="btn btn-secondary" onClick={() => setEditing(false)}>Cancel</button>
              <button className="btn btn-primary" onClick={handleSave}>Save Changes</button>
            </div>
          </>
        ) : (
          <div style={{ color: 'var(--text-secondary)', fontSize: '0.9rem' }}>
            <p style={{ marginBottom: 'var(--space-2)' }}>
              <strong>Company ID:</strong> {company?.id}
            </p>
            <p>
              <strong>Industry:</strong> {company?.industry || 'Not specified'}
            </p>
          </div>
        )}
      </div>
    </div>
  );
}
