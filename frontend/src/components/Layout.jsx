import React,{useState} from 'react';
import {NavLink,Outlet} from 'react-router-dom';
import {Sprout,LayoutDashboard,MapPinned,Droplets,CloudSun,Activity,ClipboardList,Bell,MessageCircle,Menu,X,ChevronDown,CheckCircle2,AlertCircle,RefreshCw,Leaf} from 'lucide-react';
import {useApp} from '../context/AppContext';
import {Button,Loading,ErrorState} from './UI';
const nav=[['/','Overview',LayoutDashboard],['/farms','Farms & plots',MapPinned],['/soil','Soil & weather',CloudSun],['/irrigation','Irrigation',Droplets],['/advisories','Advisories',ClipboardList],['/assistant','AI assistant',MessageCircle],['/notifications','Notifications',Bell]];
export default function Layout(){
  const {users,user,userId,switchUser,plots,selectedId,setSelectedId,toasts,dismiss,loading,error,refresh}=useApp();
  const [open,setOpen]=useState(false);
  return <div className="shell">
    {open&&<button className="overlay" aria-label="Close navigation" onClick={()=>setOpen(false)}/>}
    <aside className={'sidebar '+(open?'open':'')}>
      <div className="brand"><span className="brand-mark"><Sprout size={27}/></span><div><strong>AgriSense</strong><span>Farm intelligence</span></div><button className="mobile-close" aria-label="Close menu" onClick={()=>setOpen(false)}><X size={20}/></button></div>
      <div className="nav-section">WORKSPACE</div>
      <nav aria-label="Main navigation">{nav.map(([to,label,Icon])=><NavLink key={to} to={to} end={to==='/'} onClick={()=>setOpen(false)} className={({isActive})=>'nav-link '+(isActive?'active':'')}><Icon size={19}/><span>{label}</span></NavLink>)}</nav>
      <div className="sidebar-bottom"><div className="demo-info"><Leaf size={18}/><strong>College prototype</strong><p>Fictional farms · software only</p></div><div className="sidebar-footer">Belagavi, Karnataka</div></div>
    </aside>
    <div className="main">
      <header className="topbar">
        <div className="top-left"><button className="mobile-menu" onClick={()=>setOpen(true)} aria-label="Open menu"><Menu/></button><span className="top-label">AgriSense workspace</span><span className="demo-chip">DEMO MODE</span></div>
        <div className="top-controls">
          <div className="top-select"><label htmlFor="demoUser">Demo account</label><select id="demoUser" value={userId} onChange={e=>switchUser(e.target.value)}>{!users.length&&<option value={userId}>Loading accounts</option>}{users.map(u=><option key={u.id} value={u.id}>{u.name} · {u.role}</option>)}</select></div>
          <div className="top-select"><label htmlFor="selectedPlot">Selected plot</label><select id="selectedPlot" value={selectedId??''} onChange={e=>setSelectedId(Number(e.target.value))}><option value="" disabled>Select a plot</option>{plots.map(s=><option key={s.plot.id} value={s.plot.id}>{s.plot.name}</option>)}</select></div>
        </div>
      </header>
      <main className="content">{error?<ErrorState message={error} onRetry={refresh}/>:loading&&!user?<Loading/>:<Outlet/>}</main>
    </div>
    <div className="toasts" aria-live="polite">{toasts.map(t=><div key={t.id} className={'toast '+t.type}>{t.type==='error'?<AlertCircle size={20}/>:<CheckCircle2 size={20}/>}<span>{t.message}</span><button aria-label="Dismiss notification" onClick={()=>dismiss(t.id)}><X size={17}/></button></div>)}</div>
  </div>
}
