// =============================================
// Employees Page — Workforce CRUD
// =============================================
// Full CRUD: Add, Edit, Toggle active/inactive.
// Uses modal for add/edit forms.
// Table view with role badges and status indicators.

import { useState, useEffect } from 'react';
import API from '../api/axios';
import { toast } from 'react-toastify';
import {
  HiOutlinePlus, HiOutlinePencil,
  HiOutlineUserMinus, HiOutlineUserPlus,
  HiOutlineUsers, HiOutlineMagnifyingGlass,
} from 'react-icons/hi2';

export default function EmployeesPage() {
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [search, setSearch] = useState('');
  const [form, setForm] = useState({ name: '', email: '', role: 'EMPLOYEE' });

  useEffect(() => { loadEmployees(); }, []);

  const loadEmployees = async () => {
    try {
      const { data } = await API.get('/employees/all');
      setEmployees(data);
    } catch (err) { console.error(err); }
    finally { setLoading(false); }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingId) {
        await API.put(`/employees/${editingId}`, form);
        toast.success('Employee updated!');
      } else {
        await API.post('/employees', form);
        toast.success('Employee added!');
      }
      closeModal();
      loadEmployees();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Operation failed');
    }
  };

  const toggleActive = async (id) => {
    try {
      await API.patch(`/employees/${id}/toggle`);
      toast.success('Status updated');
      loadEmployees();
    } catch (err) { toast.error('Toggle failed'); }
  };

  const openEdit = (emp) => {
    setEditingId(emp.id);
    setForm({ name: emp.name, email: emp.email, role: emp.role });
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setEditingId(null);
    setForm({ name: '', email: '', role: 'EMPLOYEE' });
  };

  // Filter employees by search query
  const filtered = employees.filter((e) =>
    e.name.toLowerCase().includes(search.toLowerCase()) ||
    e.email.toLowerCase().includes(search.toLowerCase())
  );

  if (loading) return <div className="loading-page"><div className="spinner" /></div>;

  return (
    <div className="fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Employees</h1>
          <p className="page-subtitle">Manage your team members</p>
        </div>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>
          <HiOutlinePlus /> Add Employee
        </button>
      </div>

      {/* Search Bar */}
      <div style={{ marginBottom: 'var(--space-6)', maxWidth: '360px', position: 'relative' }}>
        <HiOutlineMagnifyingGlass style={{
          position: 'absolute', left: 12, top: '50%', transform: 'translateY(-50%)',
          color: 'var(--text-muted)', fontSize: '1.1rem'
        }} />
        <input
          className="form-input"
          placeholder="Search employees..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          style={{ paddingLeft: '36px' }}
        />
      </div>

      {/* Employee Table */}
      {filtered.length > 0 ? (
        <div className="data-table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Role</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((emp) => (
                <tr key={emp.id}>
                  <td style={{ fontWeight: 600, color: 'var(--text-primary)' }}>{emp.name}</td>
                  <td>{emp.email}</td>
                  <td>
                    <span className={`badge ${emp.role === 'ADMIN' ? 'badge-primary' : 'badge-muted'}`}>
                      {emp.role}
                    </span>
                  </td>
                  <td>
                    <span className={`badge ${emp.active ? 'badge-success' : 'badge-danger'}`}>
                      {emp.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td>
                    <div style={{ display: 'flex', gap: '8px' }}>
                      <button className="btn btn-secondary btn-sm" onClick={() => openEdit(emp)}>
                        <HiOutlinePencil />
                      </button>
                      <button
                        className={`btn btn-sm ${emp.active ? 'btn-danger' : 'btn-primary'}`}
                        onClick={() => toggleActive(emp.id)}
                        title={emp.active ? 'Deactivate' : 'Activate'}
                      >
                        {emp.active ? <HiOutlineUserMinus /> : <HiOutlineUserPlus />}
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : (
        <div className="glass-card empty-state">
          <HiOutlineUsers />
          <h3>No employees found</h3>
          <p>Add your first team member to get started.</p>
        </div>
      )}

      {/* Add/Edit Modal */}
      {showModal && (
        <div className="modal-overlay" onClick={(e) => e.target.className === 'modal-overlay' && closeModal()}>
          <div className="modal">
            <div className="modal-header">
              <h2 className="modal-title">{editingId ? 'Edit Employee' : 'Add Employee'}</h2>
              <button className="modal-close" onClick={closeModal}>✕</button>
            </div>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label className="form-label">Name</label>
                <input
                  className="form-input"
                  placeholder="Employee name"
                  value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label className="form-label">Email</label>
                <input
                  type="email"
                  className="form-input"
                  placeholder="employee@company.com"
                  value={form.email}
                  onChange={(e) => setForm({ ...form, email: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label className="form-label">Role</label>
                <select
                  className="form-select"
                  value={form.role}
                  onChange={(e) => setForm({ ...form, role: e.target.value })}
                >
                  <option value="EMPLOYEE">Employee</option>
                  <option value="ADMIN">Admin</option>
                </select>
              </div>
              <div className="modal-actions">
                <button type="button" className="btn btn-secondary" onClick={closeModal}>Cancel</button>
                <button type="submit" className="btn btn-primary">
                  {editingId ? 'Update' : 'Add Employee'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
