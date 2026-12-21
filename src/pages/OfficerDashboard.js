import React,{useEffect,useState} from 'react';
import {api} from '../api';

export default function OfficerDashboard(){
  const [items,setItems]=useState([]);const [loading,setLoading]=useState(true);const [message,setMessage]=useState('');
  const [loadError,setLoadError]=useState('');
  const load=async()=>{
    setLoading(true);setLoadError('');
    try{const {data}=await api.get('/officer/complaints');setItems(data);}
    catch(error){setLoadError(error.response?.data?.message||'Could not load assigned complaints. Please try again.');}
    finally{setLoading(false);}
  };
  useEffect(()=>{load();},[]);
  const update=async(id,endpoint,body)=>{
    try{await api.put(`/officer/complaints/${id}/${endpoint}`,body);setMessage('Complaint updated.');load();}catch(error){setMessage(error.response?.data?.message||'Update failed.');}
  };
  return (
    <main className="dashboard">
      <section className="dashboard-header"><div><span className="eyebrow">Water officer</span><h1>Assigned work</h1></div></section>
      {message&&<p className="aqua-message">{message}</p>}
      {loadError&&<p className="aqua-error" role="alert">{loadError}</p>}
      <section className="stats-grid"><div className="stat-card"><span>Assigned</span><strong>{items.length}</strong></div><div className="stat-card"><span>In progress</span><strong>{items.filter(i=>i.status==='IN_PROGRESS'||i.status==='INVESTIGATION').length}</strong></div></section>
      <section className="panel">{loading?<p className="aqua-loading">Loading assignments...</p>:loadError?<div className="empty-state">Assigned complaints are unavailable.</div>:items.length===0?<div className="empty-state">No assigned complaints.</div>:<div className="table-wrap"><table><thead><tr><th>Ticket</th><th>Issue</th><th>Status</th><th>Actions</th></tr></thead><tbody>{items.map(i=><tr key={i.id}><td>{i.ticketId||i.id}</td><td>{i.complaintType}</td><td><span className="status">{i.status}</span></td><td>
        <button className="secondary-button" onClick={()=>update(i.id,'accept')}>Accept</button>{' '}
        <button className="secondary-button" onClick={()=>update(i.id,'investigation',{investigationNotes:'Investigation started',status:'INVESTIGATION',remarks:'Investigation started'})}>Investigate</button>{' '}
        <button className="primary-button" onClick={()=>update(i.id,'resolve',{resolutionDetails:'Issue resolved',resolutionEvidence:'',remarks:'Resolved by officer'})}>Resolve</button>
      </td></tr>)}</tbody></table></div>}</section>
    </main>
  );
}
