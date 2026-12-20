import React,{useState} from 'react';
import {MessageCircle,Sparkles,Send,Sprout,ShieldCheck} from 'lucide-react';
import {useApp} from '../context/AppContext';
import {useAction} from '../hooks';
import {plotPath} from '../api';
import {Card,Button,Field,PageHeading,Notice,Empty,Badge,ActionBadge,num} from '../components/UI';
export function AssistantPanel({plotId,client,action}){
  const [question,setQuestion]=useState(''),[history,setHistory]=useState([]);
  const ask=(e)=>{e.preventDefault();const q=question.trim();if(!q)return;
    action.run(()=>client.post(plotPath(plotId,'/assistant'),{question:q}),null,r=>{setHistory(h=>[...h,{id:crypto.randomUUID(),question:q,...r}]);setQuestion('')},{refreshData:false});
  };
  return <div className="assistant-panel"><div className="assistant-intro"><span className="assistant-avatar"><Sparkles size={26}/></span><h2>Ask about this plot</h2><p>Get an explanation of the available soil, weather, irrigation data and existing advisories.</p><div className="suggestions">{['Why is this irrigation decision recommended?','What data is missing?','What should I monitor over the next two days?'].map(q=><button key={q} type="button" onClick={()=>setQuestion(q)}>{q}</button>)}</div></div>
  <div className="messages" aria-live="polite">{history.map(m=><div key={m.id} className="message-pair"><div className="message-user">{m.question}</div><div className="message-ai"><div className="flex gap-2 items-center"><Sparkles size={17}/><strong>AgriSense</strong><Badge tone={m.status==='AI'?'green':'amber'}>{m.status==='AI'?'Gemini explanation':'Rule-based fallback'}</Badge></div><p>{m.answer.explanation}</p><ul className="reason-list">{m.answer.nextSteps.map((n,i)=><li key={i}>{n}</li>)}</ul><div className="authoritative"><p className="small muted">Authoritative calculation · unchanged</p><ActionBadge action={m.authoritativeRecommendation.action}/><strong> ETc: {num(m.authoritativeRecommendation.etcMm,2)} mm/day</strong></div><details><summary>Limitations and context used</summary><ul className="reason-list">{m.answer.limitations.map((n,i)=><li key={i}>{n}</li>)}</ul><p className="muted small">{m.contextUsed.join(', ')}</p></details></div></div>)}</div>
  <form onSubmit={ask} className="assistant-form"><Field label="Question" as="textarea" rows={2} placeholder="Ask about this plot…" maxLength={1200} required value={question} onChange={e=>setQuestion(e.target.value)}/><div className="form-actions"><span className="muted small">{question.length}/1200</span><Button type="submit" icon={Send} busy={action.busy} disabled={!question.trim()}>Ask assistant</Button></div></form>
  {action.error&&<Notice tone="warning">{action.error}</Notice>}</div>
}
export default function Assistant(){
  const {selectedId,selected,client,userId}=useApp(),action=useAction();
  return <><PageHeading title="Agricultural AI assistant" description={selected?'Plot-aware assistant · '+selected.plot.name:'Select a plot first'}/><Notice>The assistant can explain—not override—the deterministic irrigation engine. With a missing API key or provider error, rule-based information remains available.</Notice>
  {!selectedId?<Card><Empty message="Select a plot to ask a question."/></Card>:<div className="assistant-layout"><Card><AssistantPanel key={userId+'-'+selectedId} plotId={selectedId} client={client} action={action}/></Card><Card title="Context available to AI"><div className="context-list">{['Selected plot, crop and stage','Latest demo soil data and trend','Current and forecast weather','Recorded irrigation events','Deterministic recommendation','Existing advisories'].map(t=><div key={t}><ShieldCheck size={17}/>{t}</div>)}</div><Notice>Questions and selected plot context may be sent to Gemini. Do not enter private personal data.</Notice></Card></div>}</>
}
