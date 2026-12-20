import React from 'react';
import {ClipboardList,RefreshCw,Bell,CheckCheck} from 'lucide-react';
import {useApp} from '../context/AppContext';
import {useLoad,useAction} from '../hooks';
import {plotPath} from '../api';
import {Card,Button,PageHeading,DataState,Empty,Notice,Badge,formatDate} from '../components/UI';
export default function Advisories(){
  const {selected,selectedId,client}=useApp(),action=useAction(),path=selectedId?plotPath(selectedId,'/advisories'):null;
  const state=useLoad(path);
  return <><PageHeading title="Agricultural advisories" description={selected?'Contextual, rule-based actions for '+selected.plot.name:'Select a plot'} action={<Button icon={RefreshCw} busy={action.busy} disabled={!path} onClick={()=>action.run(()=>client.post(path),'Advisories generated')}>Generate advisories</Button>}/>
    <Notice>Advisories are historical snapshots of deterministic rules using available demo and weather data. Generate again after updating inputs.</Notice>
    {!path?<Card><Empty message="Select a plot."/></Card>:<DataState state={state} empty="No advisories yet. Generate advisories to see prioritized actions.">{advisories=><div className="vertical-stack">{advisories.map(a=><Card key={a.id} title={a.title} subtitle={formatDate(a.createdAt)} action={<Badge tone={a.priority==='HIGH'?'red':a.priority==='MEDIUM'?'amber':'green'}>{a.priority}</Badge>}><p>{a.explanation}</p><details><summary>Data used</summary><p className="muted small break-words">{a.dataUsed}</p></details></Card>)}</div>}</DataState>}</>
}
export function Notifications(){
  const {client}=useApp(),action=useAction(),state=useLoad('/notifications');
  return <><PageHeading title="Notifications" description="Review advisory alerts generated for your demo account."/><Card><DataState state={state} empty="No notifications yet. Generate an advisory for your plot.">{rows=>rows.map(n=><div className="list-row" key={n.id}><div className="flex gap-3 items-center"><span className="metric-icon green"><Bell size={18}/></span><div><strong>{n.message}</strong><p className="muted small">{formatDate(n.createdAt)}</p></div></div>{n.read?<Badge>Read</Badge>:<Button variant="secondary" icon={CheckCheck} busy={action.busy} onClick={()=>action.run(()=>client.put('/notifications/'+n.id+'/read'),'Marked as read')}>Mark read</Button>}</div>)}</DataState></Card></>
}
