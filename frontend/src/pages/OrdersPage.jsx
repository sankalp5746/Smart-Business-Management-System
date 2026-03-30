// =============================================
// Orders Page — Order Management
// =============================================
import { useState, useEffect, Fragment } from 'react';
import API from '../api/axios';
import { toast } from 'react-toastify';
import { HiOutlinePlus, HiOutlineShoppingCart, HiOutlineTrash, HiOutlineChevronDown, HiOutlineChevronUp } from 'react-icons/hi2';

export default function OrdersPage() {
  const [orders, setOrders] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreate, setShowCreate] = useState(false);
  const [expandedOrder, setExpandedOrder] = useState(null);
  const [orderItems, setOrderItems] = useState([{ productId: '', quantity: 1 }]);

  useEffect(() => { loadData(); }, []);

  const loadData = async () => {
    try {
      const [o, p] = await Promise.all([API.get('/orders'), API.get('/products/all')]);
      setOrders(o.data);
      setProducts(p.data);
    } catch (err) { console.error(err); }
    finally { setLoading(false); }
  };

  const addItem = () => setOrderItems([...orderItems, { productId: '', quantity: 1 }]);
  const removeItem = (i) => { if (orderItems.length > 1) setOrderItems(orderItems.filter((_, idx) => idx !== i)); };
  const updateItem = (i, f, v) => { const u = [...orderItems]; u[i][f] = v; setOrderItems(u); };

  const calcTotal = () => orderItems.reduce((t, item) => {
    const p = products.find((pr) => pr.id === parseInt(item.productId));
    return t + (p ? p.price * item.quantity : 0);
  }, 0);

  const handleCreate = async () => {
    const valid = orderItems.filter((i) => i.productId && i.quantity > 0);
    if (!valid.length) { toast.error('Add at least one product'); return; }
    try {
      await API.post('/orders', { items: valid.map((i) => ({ productId: parseInt(i.productId), quantity: parseInt(i.quantity) })) });
      toast.success('Order created! Inventory updated.');
      setShowCreate(false);
      setOrderItems([{ productId: '', quantity: 1 }]);
      loadData();
    } catch (err) { toast.error(err.response?.data?.message || 'Order failed'); }
  };

  if (loading) return <div className="loading-page"><div className="spinner" /></div>;

  return (
    <div className="fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Orders</h1>
          <p className="page-subtitle">Create and view sales orders</p>
        </div>
        <button className="btn btn-primary" onClick={() => setShowCreate(!showCreate)}>
          <HiOutlinePlus /> New Order
        </button>
      </div>

      {showCreate && (
        <div className="glass-card slide-up" style={{ padding: 'var(--space-6)', marginBottom: 'var(--space-6)' }}>
          <h3 style={{ marginBottom: 'var(--space-5)' }}>Create New Order</h3>
          {orderItems.map((item, i) => (
            <div key={i} className="order-item-row">
              <div style={{ flex: 2 }}>
                <select className="form-select" value={item.productId} onChange={(e) => updateItem(i, 'productId', e.target.value)}>
                  <option value="">Select product...</option>
                  {products.map((p) => <option key={p.id} value={p.id}>{p.name} — ₹{parseFloat(p.price).toFixed(2)} (Stock: {p.quantity})</option>)}
                </select>
              </div>
              <div style={{ width: '100px' }}>
                <input type="number" min="1" className="form-input" value={item.quantity} onChange={(e) => updateItem(i, 'quantity', e.target.value)} />
              </div>
              <div style={{ width: '100px', textAlign: 'right', fontWeight: 600 }}>
                ₹{((products.find((p) => p.id === parseInt(item.productId))?.price || 0) * item.quantity).toFixed(2)}
              </div>
              <button className="btn btn-danger btn-icon" onClick={() => removeItem(i)} disabled={orderItems.length === 1}><HiOutlineTrash /></button>
            </div>
          ))}
          <button className="btn btn-secondary btn-sm" onClick={addItem} style={{ marginTop: 'var(--space-3)' }}><HiOutlinePlus /> Add Item</button>
          <div className="order-total"><span>Total</span><span>₹{calcTotal().toLocaleString('en-IN', { minimumFractionDigits: 2 })}</span></div>
          <div className="modal-actions">
            <button className="btn btn-secondary" onClick={() => { setShowCreate(false); setOrderItems([{ productId: '', quantity: 1 }]); }}>Cancel</button>
            <button className="btn btn-primary" onClick={handleCreate}>Place Order</button>
          </div>
        </div>
      )}

      {orders.length > 0 ? (
        <div className="data-table-wrapper">
          <table className="data-table">
            <thead><tr><th>Order #</th><th>Date</th><th>Items</th><th>Total</th><th></th></tr></thead>
            <tbody>
              {orders.map((order) => (
                <Fragment key={order.id}>
                  <tr>
                    <td style={{ fontWeight: 600, color: 'var(--text-primary)' }}>#{order.id}</td>
                    <td>{new Date(order.orderDate).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' })}</td>
                    <td><span className="badge badge-primary">{order.items?.length || 0} items</span></td>
                    <td style={{ fontWeight: 600, color: 'var(--success-400)' }}>₹{parseFloat(order.totalAmount).toFixed(2)}</td>
                    <td><button className="btn btn-secondary btn-sm" onClick={() => setExpandedOrder(expandedOrder === order.id ? null : order.id)}>{expandedOrder === order.id ? <HiOutlineChevronUp /> : <HiOutlineChevronDown />}</button></td>
                  </tr>
                  {expandedOrder === order.id && order.items?.map((item, idx) => (
                    <tr key={`${order.id}-${idx}`} style={{ background: 'rgba(99,102,241,0.03)' }}>
                      <td></td>
                      <td style={{ color: 'var(--text-muted)', fontSize: '0.82rem' }}>{item.productName}</td>
                      <td style={{ fontSize: '0.82rem' }}>Qty: {item.quantity}</td>
                      <td style={{ fontSize: '0.82rem' }}>₹{parseFloat(item.subtotal).toFixed(2)}</td>
                      <td></td>
                    </tr>
                  ))}
                </Fragment>
              ))}
            </tbody>
          </table>
        </div>
      ) : (
        <div className="glass-card empty-state"><HiOutlineShoppingCart /><h3>No orders yet</h3><p>Create your first order above.</p></div>
      )}
    </div>
  );
}
