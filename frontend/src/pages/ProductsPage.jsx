// =============================================
// Products Page — Inventory Management
// =============================================
// Full CRUD for products with:
// - Stock level indicators (color-coded bars)
// - Low stock badges
// - Search and add/edit modals
// - Delete with confirmation

import { useState, useEffect } from 'react';
import API from '../api/axios';
import { toast } from 'react-toastify';
import {
  HiOutlinePlus, HiOutlinePencil, HiOutlineTrash,
  HiOutlineCube, HiOutlineMagnifyingGlass,
} from 'react-icons/hi2';

export default function ProductsPage() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [search, setSearch] = useState('');
  const [form, setForm] = useState({
    name: '', price: '', quantity: '', lowStockThreshold: '10',
  });

  useEffect(() => { loadProducts(); }, []);

  const loadProducts = async () => {
    try {
      const { data } = await API.get('/products/all');
      setProducts(data);
    } catch (err) { console.error(err); }
    finally { setLoading(false); }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const payload = {
      ...form,
      price: parseFloat(form.price),
      quantity: parseInt(form.quantity),
      lowStockThreshold: parseInt(form.lowStockThreshold) || 10,
    };

    try {
      if (editingId) {
        await API.put(`/products/${editingId}`, payload);
        toast.success('Product updated!');
      } else {
        await API.post('/products', payload);
        toast.success('Product added!');
      }
      closeModal();
      loadProducts();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Operation failed');
    }
  };

  const handleDelete = async (id, name) => {
    if (!window.confirm(`Delete "${name}"? This cannot be undone.`)) return;
    try {
      await API.delete(`/products/${id}`);
      toast.success('Product deleted');
      loadProducts();
    } catch (err) { toast.error('Delete failed'); }
  };

  const openEdit = (p) => {
    setEditingId(p.id);
    setForm({
      name: p.name,
      price: p.price.toString(),
      quantity: p.quantity.toString(),
      lowStockThreshold: p.lowStockThreshold.toString(),
    });
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setEditingId(null);
    setForm({ name: '', price: '', quantity: '', lowStockThreshold: '10' });
  };

  // Stock level helper
  const getStockLevel = (qty, threshold) => {
    if (qty <= threshold) return 'low';
    if (qty <= threshold * 2) return 'medium';
    return 'high';
  };

  const filtered = products.filter((p) =>
    p.name.toLowerCase().includes(search.toLowerCase())
  );

  if (loading) return <div className="loading-page"><div className="spinner" /></div>;

  return (
    <div className="fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Products</h1>
          <p className="page-subtitle">Manage inventory and stock levels</p>
        </div>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>
          <HiOutlinePlus /> Add Product
        </button>
      </div>

      {/* Search */}
      <div style={{ marginBottom: 'var(--space-6)', maxWidth: '360px', position: 'relative' }}>
        <HiOutlineMagnifyingGlass style={{
          position: 'absolute', left: 12, top: '50%', transform: 'translateY(-50%)',
          color: 'var(--text-muted)', fontSize: '1.1rem'
        }} />
        <input
          className="form-input"
          placeholder="Search products..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          style={{ paddingLeft: '36px' }}
        />
      </div>

      {/* Product Table */}
      {filtered.length > 0 ? (
        <div className="data-table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Product</th>
                <th>Price</th>
                <th>Stock</th>
                <th>Level</th>
                <th>Threshold</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((p) => {
                const level = getStockLevel(p.quantity, p.lowStockThreshold);
                return (
                  <tr key={p.id}>
                    <td style={{ fontWeight: 600, color: 'var(--text-primary)' }}>{p.name}</td>
                    <td>₹{parseFloat(p.price).toLocaleString('en-IN', { minimumFractionDigits: 2 })}</td>
                    <td>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
                        <span>{p.quantity}</span>
                        <div className="stock-bar">
                          <div
                            className={`stock-bar-fill ${level}`}
                            style={{ width: `${Math.min(100, (p.quantity / Math.max(p.lowStockThreshold * 3, 1)) * 100)}%` }}
                          />
                        </div>
                      </div>
                    </td>
                    <td>
                      <span className={`badge ${
                        level === 'low' ? 'badge-danger' :
                        level === 'medium' ? 'badge-warning' : 'badge-success'
                      }`}>
                        {level === 'low' ? '⚠ Low' : level === 'medium' ? 'Medium' : 'Good'}
                      </span>
                    </td>
                    <td>{p.lowStockThreshold}</td>
                    <td>
                      <div style={{ display: 'flex', gap: '8px' }}>
                        <button className="btn btn-secondary btn-sm" onClick={() => openEdit(p)}>
                          <HiOutlinePencil />
                        </button>
                        <button className="btn btn-danger btn-sm" onClick={() => handleDelete(p.id, p.name)}>
                          <HiOutlineTrash />
                        </button>
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      ) : (
        <div className="glass-card empty-state">
          <HiOutlineCube />
          <h3>No products yet</h3>
          <p>Add your first product to start managing inventory.</p>
        </div>
      )}

      {/* Add/Edit Modal */}
      {showModal && (
        <div className="modal-overlay" onClick={(e) => e.target.className === 'modal-overlay' && closeModal()}>
          <div className="modal">
            <div className="modal-header">
              <h2 className="modal-title">{editingId ? 'Edit Product' : 'Add Product'}</h2>
              <button className="modal-close" onClick={closeModal}>✕</button>
            </div>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label className="form-label">Product Name</label>
                <input
                  className="form-input" placeholder="e.g. Laptop Stand"
                  value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label className="form-label">Price (₹)</label>
                <input
                  type="number" step="0.01" min="0.01"
                  className="form-input" placeholder="0.00"
                  value={form.price}
                  onChange={(e) => setForm({ ...form, price: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label className="form-label">Quantity</label>
                <input
                  type="number" min="0"
                  className="form-input" placeholder="0"
                  value={form.quantity}
                  onChange={(e) => setForm({ ...form, quantity: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label className="form-label">Low Stock Threshold</label>
                <input
                  type="number" min="1"
                  className="form-input" placeholder="10"
                  value={form.lowStockThreshold}
                  onChange={(e) => setForm({ ...form, lowStockThreshold: e.target.value })}
                />
              </div>
              <div className="modal-actions">
                <button type="button" className="btn btn-secondary" onClick={closeModal}>Cancel</button>
                <button type="submit" className="btn btn-primary">
                  {editingId ? 'Update' : 'Add Product'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
