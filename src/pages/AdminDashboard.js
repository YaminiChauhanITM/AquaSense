import React, { useEffect, useState } from 'react';
import { api } from '../api';
import ComplaintStatusChart from '../components/ComplaintStatusChart';

export default function AdminDashboard() {
  const [complaints,setComplaints]=useState([]);
  const [users,setUsers]=useState([]);
  const [loading,setLoading]=useState(true);
  const [loadError,setLoadError]=useState('');
  const [message,setMessage]=useState('');
  const [analytics,setAnalytics]=useState(null);
  const [notifications,setNotifications]=useState([]);
  const [filters,setFilters]=useState({ticketId:'',status:'',priority:'',zone:''});
  const [officerForm,setOfficerForm]=useState({username:'',fullName:'',password:''});

  const load=async()=>{
    setLoading(true);
    setLoadError('');
    try{
      const [c,u,a,n]=await Promise.all([api.get('/complaints/getAll'),api.get('/users'),api.get('/admin/analytics'),api.get('/notifications')]);
      setComplaints(c.data);setUsers(u.data);setAnalytics(a.data);setNotifications(n.data);
    }catch(error){setLoadError(error.response?.data?.message||'Could not load administration data. Please try again.');}
    finally{setLoading(false);}
  };
  useEffect(()=>{load();},[]);
  const officers=users.filter(user=>user.role==='WATER_OFFICER');

  const assign=async(id,officerId)=>{
    if(!officerId)return;
    try{await api.put(`/admin/complaints/${id}/assign`,{officerId:Number(officerId),remarks:'Assigned by administrator'});setMessage('Complaint assigned.');load();}
    catch(error){setMessage(error.response?.data?.message||'Assignment failed.');}
  };
  const transition=async(id,status)=>{
    try{await api.put(`/admin/complaints/${id}/status`,{status,remarks:'Status updated by administrator'});setMessage('Status updated.');load();}
    catch(error){setMessage(error.response?.data?.message||'Status update failed.');}
  };

  const createOfficer=async(event)=>{
    event.preventDefault();
    try{
      await api.post('/users',{...officerForm,role:'WATER_OFFICER',enabled:true});
      setOfficerForm({username:'',fullName:'',password:''});
      setMessage('Water Officer account created.');
      load();
    }catch(error){setMessage(error.response?.data?.message||'Could not create the Water Officer account.');}
  };

  const markNotificationRead=async(id)=>{
    try{await api.put(`/notifications/${id}/read`);load();}
    catch(error){setMessage(error.response?.data?.message||'Could not update the notification.');}
  };

  const downloadReport=async(type)=>{
    try{
      const response=await api.get(`/admin/reports/${type}`,{responseType:'blob'});
      const url=window.URL.createObjectURL(response.data);
      const link=document.createElement('a');link.href=url;link.download=`aquasense-complaints.${type==='csv'?'csv':'pdf'}`;
      document.body.appendChild(link);link.click();link.remove();window.URL.revokeObjectURL(url);
    }catch(error){setMessage(error.response?.data?.message||'Could not download the report.');}
  };

  const search=async()=>{
    try{
      const params={...filters,page:0,size:20};
      const response=await api.get('/admin/complaints/search',{params});
      setComplaints(response.data.content||[]);
    }catch(error){setMessage(error.response?.data?.message||'Search failed.');}
  };
  const recentComplaints=[...complaints].sort((a,b)=>new Date(b.createdAt||0)-new Date(a.createdAt||0)).slice(0,5);

  return (
    <main className="dashboard">
      <section className="dashboard-header"><div><span className="eyebrow">Administration</span><h1>Complaint operations</h1></div><button className="secondary-button" onClick={load}>Refresh dashboard</button></section>
      {message&&<p className="aqua-message">{message}</p>}
      {loadError&&<p className="aqua-error" role="alert">{loadError}</p>}
      {analytics&&<section className="stats-grid">
        <div className="stat-card"><span>Total complaints</span><strong>{analytics.total}</strong></div>
        <div className="stat-card"><span>Resolved</span><strong>{analytics.resolved}</strong></div>
        <div className="stat-card"><span>Rejected</span><strong>{analytics.rejected}</strong></div>
        <div className="stat-card"><span>SLA compliance</span><strong>{analytics.slaCompliance?.toFixed?.(1)||0}%</strong></div>
      </section>}
      {analytics&&<section className="stats-grid">
        <div className="stat-card"><span>Average resolution</span><strong>{analytics.averageResolutionHours == null ? 'N/A' : `${analytics.averageResolutionHours.toFixed?.(1)}h`}</strong></div>
        <div className="stat-card"><span>Resolution rate</span><strong>{analytics.resolutionRate?.toFixed?.(1)||0}%</strong></div>
        <div className="stat-card"><span>Critical</span><strong>{analytics.critical}</strong></div>
        <div className="stat-card"><span>Unread notifications</span><strong>{notifications.filter(n=>!n.read).length}</strong></div>
      </section>}
      <section className="panel">
        <h2>Search and reports</h2>
        <div className="dashboard-grid">
          <input placeholder="Ticket ID" value={filters.ticketId} onChange={e=>setFilters({...filters,ticketId:e.target.value})}/>
          <select value={filters.status} onChange={e=>setFilters({...filters,status:e.target.value})}><option value="">All statuses</option><option>SUBMITTED</option><option>UNDER_REVIEW</option><option>ASSIGNED</option><option>IN_PROGRESS</option><option>RESOLVED</option><option>REJECTED</option></select>
          <select value={filters.priority} onChange={e=>setFilters({...filters,priority:e.target.value})}><option value="">All priorities</option><option>LOW</option><option>MEDIUM</option><option>HIGH</option><option>CRITICAL</option></select>
          <input placeholder="Zone" value={filters.zone} onChange={e=>setFilters({...filters,zone:e.target.value})}/>
        </div>
        <div style={{marginTop:'12px',display:'flex',gap:'8px'}}>
          <button className="secondary-button" onClick={search}>Search</button>
          <button className="secondary-button" onClick={()=>downloadReport('csv')}>Download CSV</button>
          <button className="secondary-button" onClick={()=>downloadReport('pdf')}>Download PDF</button>
        </div>
      </section>
      <section className="stats-grid">
        <div className="stat-card"><span>Total complaints</span><strong>{analytics?.total ?? complaints.length}</strong></div>
        <div className="stat-card"><span>Pending</span><strong>{analytics?.pending ?? complaints.filter(c=>!['RESOLVED','CLOSED','REJECTED'].includes(c.status)).length}</strong></div>
        <div className="stat-card"><span>Resolved</span><strong>{analytics?.resolved ?? complaints.filter(c=>c.status==='RESOLVED'||c.status==='CLOSED').length}</strong></div>
        <div className="stat-card"><span>Officers</span><strong>{officers.length}</strong></div>
      </section>
      <ComplaintStatusChart counts={analytics || {}} />
      <section className="panel">
        <h2>Recent complaints</h2>
        {loading?<p className="aqua-loading">Loading complaints...</p>:loadError?<div className="empty-state">Recent complaints are unavailable.</div>:recentComplaints.length===0?<div className="empty-state">No complaints have been submitted.</div>:<div className="table-wrap"><table><thead><tr><th>Ticket</th><th>Citizen</th><th>Status</th><th>Priority</th></tr></thead><tbody>
          {recentComplaints.map(c=><tr key={c.id}><td>{c.ticketId||c.id}</td><td>{c.name}</td><td><span className="status">{c.status}</span></td><td>{c.priority}</td></tr>)}
        </tbody></table></div>}
      </section>
      <section className="panel" aria-label="Complaint management">
        <h2>Complaint management</h2>
        {loading?<p className="aqua-loading">Loading complaints...</p>:loadError?<div className="empty-state">Complaint management data is unavailable.</div>:<div className="table-wrap"><table><thead><tr><th>Ticket</th><th>Citizen</th><th>Status</th><th>Priority</th><th>Assign</th><th>Review</th></tr></thead><tbody>
          {complaints.map(c=><tr key={c.id}><td>{c.ticketId||c.id}</td><td>{c.name}</td><td>{c.status}</td><td>{c.priority}</td><td>
            <select defaultValue={c.assignedOfficerId||''} onChange={e=>assign(c.id,e.target.value)}><option value="">Select officer</option>{officers.map(o=><option key={o.id} value={o.id}>{o.fullName||o.username}</option>)}</select>
          </td><td><button className="secondary-button" onClick={()=>transition(c.id,'UNDER_REVIEW')}>Under review</button></td></tr>)}
        </tbody></table></div>}
      </section>
      <section className="dashboard-grid">
        <section className="panel">
          <h2>Create Water Officer account</h2>
          <form className="aqua-form" onSubmit={createOfficer}>
            <label>Username<input value={officerForm.username} onChange={e=>setOfficerForm({...officerForm,username:e.target.value})} required maxLength="100" /></label>
            <label>Full name<input value={officerForm.fullName} onChange={e=>setOfficerForm({...officerForm,fullName:e.target.value})} maxLength="150" /></label>
            <label>Temporary password<input type="password" value={officerForm.password} onChange={e=>setOfficerForm({...officerForm,password:e.target.value})} required minLength="8" /></label>
            <button className="primary-button">Create Officer</button>
          </form>
        </section>
        <section className="panel">
          <h2>Notifications</h2>
          {notifications.length===0?<div className="empty-state">No notifications.</div>:notifications.map(n=><div key={n.id} className="stat-card" style={{marginBottom:'8px'}}>
            <strong>{n.title}</strong><p>{n.message}</p>
            {!n.read&&<button className="secondary-button" onClick={()=>markNotificationRead(n.id)}>Mark read</button>}
          </div>)}
        </section>
      </section>
    </main>
  );
}
