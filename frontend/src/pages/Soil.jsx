import React,{useState} from 'react';
import {RefreshCw,Plus,FlaskConical,CloudSun,Droplets} from 'lucide-react';
import {useApp} from '../context/AppContext';
import {useLoad,useAction} from '../hooks';
import {plotPath} from '../api';
import {Card,Button,Field,PageHeading,DataState,Empty,Notice,Badge,Table,formatDate,sourceLabel,num,Metric} from '../components/UI';
import {SoilChart,WeatherChart} from '../components/Charts';
function ReadingForm({onSave,busy}){
  const [form,setForm]=useState({moisture:'',temperature:'',ph:'',source:'USER_ENTERED'});
  const change=k=>e=>setForm(v=>({...v,[k]:e.target.value}));
  return <form className="form-stack" onSubmit={e=>{e.preventDefault();onSave({...form,moisture:Number(form.moisture),temperature:Number(form.temperature),ph:Number(form.ph)},()=>setForm({moisture:'',temperature:'',ph:'',source:'USER_ENTERED'}))}}><div className="form-grid">
    <Field label="Moisture (%)" type="number" min="0" max="100" step="0.1" required value={form.moisture} onChange={change('moisture')}/>
    <Field label="Soil temperature (°C)" type="number" min="-30" max="80" step="0.1" required value={form.temperature} onChange={change('temperature')}/>
    <Field label="pH" type="number" min="0" max="14" step="0.1" required value={form.ph} onChange={change('ph')}/>
    <Field label="Data source" as="select" value={form.source} onChange={change('source')}><option value="USER_ENTERED">User-entered demo</option><option value="SIMULATED">Simulated</option></Field>
  </div><Button type="submit" busy={busy} icon={Plus}>Save reading</Button></form>
}
function ProfileForm({profile,onSave,busy}){
  const [form,setForm]=useState({lowerMoisture:profile?.lowerMoisture??'',upperMoisture:profile?.upperMoisture??''});const [error,setError]=useState('');
  return <form className="form-stack" onSubmit={e=>{e.preventDefault();if(Number(form.upperMoisture)<=Number(form.lowerMoisture)){setError('Upper threshold must exceed lower threshold.');return}setError('');onSave({lowerMoisture:Number(form.lowerMoisture),upperMoisture:Number(form.upperMoisture)})}}><div className="form-grid"><Field label="Lower demo threshold (%)" type="number" min="0" max="100" step=".1" required value={form.lowerMoisture} onChange={e=>setForm(f=>({...f,lowerMoisture:e.target.value}))}/><Field label="Upper demo threshold (%)" type="number" min="0" max="100" step=".1" required value={form.upperMoisture} onChange={e=>setForm(f=>({...f,upperMoisture:e.target.value}))}/></div>{error&&<p role="alert" className="error-text">{error}</p>}<Button type="submit" busy={busy}>Save profile</Button></form>
}
export default function Soil(){
  const {selected,selectedId,client,notify}=useApp();const [from,setFrom]=useState(''),[to,setTo]=useState(''),[weatherMessage,setWeatherMessage]=useState('');
  const path=selectedId?plotPath(selectedId):null;
  const dateQuery=new URLSearchParams();if(from)dateQuery.set('from',new Date(from+'T00:00:00+05:30').toISOString());if(to)dateQuery.set('to',new Date(to+'T23:59:59+05:30').toISOString());
  const readings=useLoad(path?path+'/readings?'+dateQuery.toString():null),weather=useLoad(path?path+'/weather':null);const action=useAction();
  return <><PageHeading title="Soil & weather" description={selected?'Monitoring '+selected.plot.name:'Select a plot to see monitoring data.'}/>{!path?<Card><Empty message="Select a plot."/></Card>:<>
  <Notice>All soil readings are simulated or user-entered demo values. Open-Meteo supplies modeled weather; sample weather is explicitly labelled.</Notice>
  <div className="two-col"><Card title="Log a soil reading" action={<Button variant="secondary" icon={FlaskConical} busy={action.busy} onClick={()=>action.run(()=>client.post(path+'/readings/simulate'),'Simulated reading added')}>Simulate</Button>}><ReadingForm key={path} busy={action.busy} onSave={(inValue,done)=>action.run(()=>client.post(path+'/readings',inValue),'Reading saved',done)}/></Card><Card title="Soil profile" subtitle="Set illustrative lower and upper moisture thresholds."><ProfileForm key={path+JSON.stringify(selected.soilProfile)} profile={selected.soilProfile} busy={action.busy} onSave={v=>action.run(()=>client.put(path+'/soil-profile',v),'Soil profile updated')}/></Card></div>
  <Card title="Soil history" action={<div className="button-row"><Field label="From" type="date" value={from} onChange={e=>setFrom(e.target.value)}/><Field label="To" type="date" min={from||undefined} value={to} onChange={e=>setTo(e.target.value)}/></div>}>
  {from&&to&&from>to?<Notice tone="warning">Start date must be before end date.</Notice>:<DataState state={readings} empty="No readings in this date range.">{rows=><><SoilChart readings={rows}/><Table rows={rows} columns={[{key:'time',label:'Time',render:r=>formatDate(r.observedAt)},{key:'moisture',label:'Moisture (%)'},{key:'temperature',label:'Temperature (°C)'},{key:'ph',label:'pH'},{key:'source',label:'Source',render:r=><Badge>{sourceLabel(r.source)}</Badge>}]}/></>}</DataState>}</Card>
  <Card title="Weather history and forecast" action={<Button icon={RefreshCw} busy={action.busy} onClick={()=>action.run(()=>client.post(path+'/weather/refresh'),null,r=>{setWeatherMessage(r.message);notify(r.message,r.message.includes('failed')?'error':'success')})}>Refresh Open-Meteo</Button>}>
    {weatherMessage&&<Notice>{weatherMessage}</Notice>}<DataState state={weather}>{w=><><div className="flex flex-wrap gap-2 items-center mb-3"><Badge tone={w.status==='LIVE'?'green':'neutral'}>{sourceLabel(w.status)}</Badge><span className="muted small">Last successful live update: {formatDate(w.lastSuccessfulUpdate)}</span></div><p className="muted small">{w.message}</p><WeatherChart records={w.records.slice(-10)}/>{w.records.length?<Table rows={w.records.slice(-14)} columns={[{key:'weatherDate',label:'Date'},{key:'temperature',label:'Max temp (°C)',render:r=>num(r.temperature)},{key:'rainfall',label:'Rain (mm)',render:r=>num(r.rainfall)},{key:'et0',label:'ET₀ (mm)',render:r=>num(r.et0)},{key:'source',label:'Data source',render:r=>sourceLabel(r.source)}]}/>:<Empty message="No weather records yet."/>}</>}</DataState>
  </Card>{action.error&&<Notice tone="warning">{action.error}</Notice>}</>}</>
}
