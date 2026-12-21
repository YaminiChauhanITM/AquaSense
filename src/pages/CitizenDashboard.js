import React, { useEffect, useState } from 'react';
import { api } from '../api';
import ComplaintStatusChart from '../components/ComplaintStatusChart';

export default function CitizenDashboard() {
  const [complaints, setComplaints] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [message, setMessage] = useState('');
  const [form, setForm] = useState({ name:'', address:'', zone:'', complaintType:'', phoneNumber:'', emailAddress:'', description:'' });
  const [notifications,setNotifications]=useState([]);
  const [severity,setSeverity]=useState('MEDIUM');
  const [affectedHouseholds,setAffectedHouseholds]=useState('');
  const [issueDurationHours,setIssueDurationHours]=useState('');
  const [historyById,setHistoryById]=useState({});
  const [historyError,setHistoryError]=useState('');

  const load = async () => {
    setLoading(true);
    setLoadError('');
    try {
      const [complaintsResponse, notificationsResponse] = await Promise.all([
        api.get('/complaints/my'),
        api.get('/notifications'),
      ]);
      setComplaints(complaintsResponse.data);
      setNotifications(notificationsResponse.data);
    } catch (error) {
      setLoadError(error.response?.data?.message || 'Could not load your dashboard. Please try again.');
    } finally {
      setLoading(false);
    }
  };
  useEffect(() => { load(); }, []);
  const statusCounts = {
    pending: complaints.filter(c => !['RESOLVED', 'CLOSED', 'REJECTED'].includes(c.status)).length,
    resolved: complaints.filter(c => c.status === 'RESOLVED' || c.status === 'CLOSED').length,
    rejected: complaints.filter(c => c.status === 'REJECTED').length,
  };

  const submit = async (event) => {
    event.preventDefault();
    setMessage('');
    try {
      await api.post('/complaints/add', {...form,severity,affectedHouseholds:affectedHouseholds?Number(affectedHouseholds):null,issueDurationHours:issueDurationHours?Number(issueDurationHours):null});
      setForm({ name:'', address:'', zone:'', complaintType:'', phoneNumber:'', emailAddress:'', description:'' });
      setMessage('Complaint submitted successfully.');
      load();
    } catch (error) { setMessage(error.response?.data?.message || 'Could not submit complaint.'); }
  };

  const reopen = async (id) => {
    setMessage('');
    try {
      await api.post(`/complaints/my/${id}/reopen`, { remarks:'Citizen reopened complaint' });
      setMessage('Complaint reopened.');
      load();
    } catch (error) {
      setMessage(error.response?.data?.message || 'Could not reopen complaint.');
    }
  };

  const toggleHistory = async (id) => {
    if (historyById[id]) {
      setHistoryById({ ...historyById, [id]: null });
      return;
    }
    setHistoryError('');
    try {
      const { data } = await api.get(`/complaints/my/${id}/history`);
      setHistoryById({ ...historyById, [id]: data });
    } catch (error) {
      setHistoryError(error.response?.data?.message || 'Could not load complaint updates.');
    }
  };

  const markNotificationRead = async (id) => {
    try {
      await api.put(`/notifications/${id}/read`);
      await load();
    } catch (error) {
      setMessage(error.response?.data?.message || 'Could not update the notification.');
    }
  };

  return (
    <main className="dashboard">
      <section className="dashboard-header"><div><span className="eyebrow">Citizen portal</span><h1>My complaints</h1></div><button className="secondary-button" onClick={load}>Refresh status</button></section>
      {loadError && <p className="aqua-error" role="alert">{loadError}</p>}
      <section className="stats-grid">
        <div className="stat-card"><span>Total complaints</span><strong>{complaints.length}</strong></div>
        <div className="stat-card"><span>Pending</span><strong>{statusCounts.pending}</strong></div>
        <div className="stat-card"><span>Resolved</span><strong>{statusCounts.resolved}</strong></div>
        <div className="stat-card"><span>Rejected</span><strong>{statusCounts.rejected}</strong></div>
      </section>
      <ComplaintStatusChart counts={statusCounts} />
      <div className="dashboard-grid">
        <section className="panel">
          <h2>Submit complaint</h2>
          <form className="aqua-form" onSubmit={submit}>
            <input placeholder="Full name" value={form.name} onChange={e=>setForm({...form,name:e.target.value})} required />
            <input placeholder="Address" value={form.address} onChange={e=>setForm({...form,address:e.target.value})} required />
            <input placeholder="Zone" value={form.zone} onChange={e=>setForm({...form,zone:e.target.value})} required />
            <select value={form.complaintType} onChange={e=>setForm({...form,complaintType:e.target.value})} required>
              <option value="">Select category</option><option>Water Leakage</option><option>Water Contamination</option><option>Low Water Pressure</option><option>No Water Supply</option>
            </select>
            <input placeholder="Phone number" value={form.phoneNumber} onChange={e=>setForm({...form,phoneNumber:e.target.value})} required maxLength={30} />
            <input type="email" placeholder="Email address" value={form.emailAddress} onChange={e=>setForm({...form,emailAddress:e.target.value})} required maxLength={150} />
            <textarea placeholder="Describe the issue" value={form.description} onChange={e=>setForm({...form,description:e.target.value})} />
            <select value={severity} onChange={e=>setSeverity(e.target.value)}><option value="LOW">Low severity</option><option value="MEDIUM">Medium severity</option><option value="HIGH">High severity</option><option value="CRITICAL">Critical severity</option></select>
            <input type="number" min="0" placeholder="Affected households" value={affectedHouseholds} onChange={e=>setAffectedHouseholds(e.target.value)} />
            <input type="number" min="0" placeholder="Issue duration (hours)" value={issueDurationHours} onChange={e=>setIssueDurationHours(e.target.value)} />
            {message && <p className="aqua-message">{message}</p>}
            <button className="primary-button">Submit complaint</button>
          </form>
        </section>
        <section className="panel wide">
          <h2>Complaint history</h2>
          {loading ? <p className="aqua-loading">Loading complaints...</p> : loadError ? <div className="empty-state">Complaint history is unavailable.</div> : complaints.length === 0 ? <div className="empty-state">No complaints submitted.</div> :
            <div className="table-wrap"><table><thead><tr><th>Ticket</th><th>Category</th><th>Status</th><th>Priority</th><th>Actions</th></tr></thead><tbody>
              {complaints.map(item => <React.Fragment key={item.id}>
                <tr><td>{item.ticketId || item.id}</td><td>{item.complaintType}</td><td><span className="status">{item.status}</span></td><td>{item.priority}</td><td>
                  <button className="secondary-button" onClick={() => toggleHistory(item.id)}> {historyById[item.id] ? 'Hide updates' : 'Track updates'}</button>{' '}
                  {(item.status === 'RESOLVED' || item.status === 'CLOSED') && <button className="secondary-button" onClick={() => reopen(item.id)}>Reopen</button>}
                </td></tr>
                {historyById[item.id] && <tr><td colSpan="5"><ol>{historyById[item.id].map(update => <li key={update.id}>{update.newStatus}{update.remarks ? ` — ${update.remarks}` : ''} ({new Date(update.createdAt).toLocaleString()})</li>)}</ol></td></tr>}
              </React.Fragment>)}
            </tbody></table></div>}
          {historyError && <p className="aqua-error" role="alert">{historyError}</p>}
        </section>
        <section className="panel">
          <h2>Notifications</h2>
          {notifications.length === 0 ? <div className="empty-state">No notifications.</div> :
            notifications.map(notification => <div key={notification.id} className="stat-card" style={{marginBottom:'8px'}}>
              <strong>{notification.title}</strong><p>{notification.message}</p>
              {!notification.read && <button className="secondary-button" onClick={()=>markNotificationRead(notification.id)}>Mark read</button>}
            </div>)}
        </section>
      </div>
    </main>
  );
}
