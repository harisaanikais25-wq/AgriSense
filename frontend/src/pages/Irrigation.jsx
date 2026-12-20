import React,{useState} from 'react';
import {Plus,Droplets} from 'lucide-react';
import {useApp} from '../context/AppContext';
import {useLoad,useAction} from '../hooks';
import {plotPath} from '../api';
import {Card,Button,Field,PageHeading,DataState,Empty,Notice,Table,formatDate,num} from '../components/UI';
import Recommendation from '../components/Recommendation';
function EventForm({onSave,busy}){
  const [form,setForm]=useState({volumeLitres:'',notes:''});
  return <form className="form-stack" onSubmit={e=>{e.preventDefault();onSave({volumeLitres:Number(form.volumeLitres),notes:form.notes},()=>setForm({volumeLitres:'',notes:''}))}}><Field label="Recorded volume (litres)" type="number" min="0.01" max="1000000000" step=".01" required value={form.volumeLitres} onChange={e=>setForm(f=>({...f,volumeLitres:e.target.value}))}/><Field label="Notes" as="textarea" value={form.notes} maxLength={500} onChange={e=>setForm(f=>({...f,notes:e.target.value}))}/><Button type="submit" icon={Plus} busy={busy}>Log demo event</Button></form>
}
export default function Irrigation(){
  const {selectedId,selected,client}=useApp(),action=useAction(),base=selectedId?plotPath(selectedId):null;
  const rec=useLoad(base?base+'/recommendation':null),events=useLoad(base?base+'/irrigation-events':null);
  return <><PageHeading title="Irrigation intelligence" description={selected?selected.plot.name+' · explainable daily crop demand':'Select a plot to view the deterministic engine.'}/>
  {!base?<Card><Empty message="Select a plot."/></Card>:<><DataState state={rec}>{r=><Recommendation rec={r}/>}</DataState><div className="two-col"><Card title="Log irrigation" subtitle="Record an illustrative irrigation action."><EventForm key={base} busy={action.busy} onSave={(v,done)=>action.run(()=>client.post(base+'/irrigation-events',v),'Irrigation event logged',done)}/>{action.error&&<Notice tone="warning">{action.error}</Notice>}</Card><Card title="Recorded irrigation events"><DataState state={events} empty="No irrigation events recorded.">{rows=><Table rows={rows} columns={[{key:'volumeLitres',label:'Volume (L)',render:e=>num(e.volumeLitres,0)},{key:'time',label:'Date',render:e=>formatDate(e.occurredAt)},{key:'notes',label:'Notes'}]}/>}</DataState></Card></div></>}</>
}
