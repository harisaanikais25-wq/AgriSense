import React,{useState} from 'react';
import {Plus,Pencil,Trash2,MapPin,Sprout} from 'lucide-react';
import {useApp} from '../context/AppContext';
import {useAction} from '../hooks';
import {Card,PageHeading,Button,Empty,Field,Table,Badge,Notice,stageLabel,num} from '../components/UI';
const today=()=>new Intl.DateTimeFormat('en-CA',{timeZone:'Asia/Kolkata',year:'numeric',month:'2-digit',day:'2-digit'}).format(new Date());
const blankPlot={name:'',location:'',areaHectares:'',latitude:'',longitude:'',soilType:'Loam',irrigationMethod:'DRIP',farmId:'',cropId:'',stage:'INITIAL',plantedOn:''};
export function PlotForm({initial,farms,crops,onSave,onCancel,busy=false,error=''}){
  const [form,setForm]=useState({...blankPlot,farmId:farms[0]?.id||'',cropId:crops[0]?.id||'',plantedOn:today(),...initial});
  const [validation,setValidation]=useState('');
  const update=key=>e=>setForm(s=>({...s,[key]:e.target.value}));
  const submit=e=>{e.preventDefault();
    if(!form.name.trim()||!form.location.trim()||!form.farmId||!form.cropId||form.areaHectares===''||Number(form.areaHectares)<=0||form.latitude===''||form.longitude===''||Math.abs(Number(form.latitude))>90||Math.abs(Number(form.longitude))>180){setValidation('Enter a name, location, farm, crop, positive area and valid coordinates.');return}
    setValidation('');onSave({...form,farmId:Number(form.farmId),cropId:Number(form.cropId),areaHectares:Number(form.areaHectares),latitude:Number(form.latitude),longitude:Number(form.longitude)});
  };
  return <form onSubmit={submit} className="form-stack"><div className="form-grid">
    <Field label="Plot name" value={form.name} onChange={update('name')} required maxLength={120}/>
    <Field label="Farm" as="select" value={form.farmId} onChange={update('farmId')} required><option value="">Choose farm</option>{farms.map(f=><option key={f.id} value={f.id}>{f.name}</option>)}</Field>
    <Field label="Location" value={form.location} onChange={update('location')} required maxLength={120}/>
    <Field label="Area (hectares)" type="number" min=".01" max="10000" step=".01" required value={form.areaHectares} onChange={update('areaHectares')}/>
    <Field label="Latitude" type="number" min="-90" max="90" step="any" required value={form.latitude} onChange={update('latitude')}/>
    <Field label="Longitude" type="number" min="-180" max="180" step="any" required value={form.longitude} onChange={update('longitude')}/>
    <Field label="Soil type" value={form.soilType} onChange={update('soilType')} required maxLength={80}/>
    <Field label="Irrigation method" as="select" value={form.irrigationMethod} onChange={update('irrigationMethod')}><option>DRIP</option><option>SPRINKLER</option><option>FLOOD</option></Field>
    <Field label="Crop" as="select" required value={form.cropId} onChange={update('cropId')}><option value="">Choose crop</option>{crops.map(c=><option key={c.id} value={c.id}>{c.name}</option>)}</Field>
    <Field label="Crop stage" as="select" value={form.stage} onChange={update('stage')}>{['INITIAL','DEVELOPMENT','MID','LATE'].map(s=><option key={s} value={s}>{stageLabel(s)}</option>)}</Field>
    <Field label="Planting date" type="date" max={today()} value={form.plantedOn} onChange={update('plantedOn')} required/>
    </div>{(validation||error)&&<p role="alert" className="error-text">{validation||error}</p>}<div className="form-actions"><Button variant="secondary" onClick={onCancel}>Cancel</Button><Button type="submit" busy={busy}>Save plot</Button></div></form>
}
function FarmForm({initial,farmers,onSave,onCancel,busy,error}){
  const [form,setForm]=useState({farmerId:farmers[0]?.id||'',name:'',location:'',...initial});
  const change=k=>e=>setForm(s=>({...s,[k]:e.target.value}));
  return <form className="form-stack" onSubmit={e=>{e.preventDefault();onSave({...form,farmerId:Number(form.farmerId)})}}><div className="form-grid"><Field label="Farmer" as="select" value={form.farmerId} required onChange={change('farmerId')}><option value="">Select farmer</option>{farmers.map(f=><option key={f.id} value={f.id}>{f.name}</option>)}</Field><Field label="Farm name" required value={form.name} onChange={change('name')} maxLength={120}/><Field label="Location" required value={form.location} onChange={change('location')} maxLength={120}/></div>{error&&<p role="alert" className="error-text">{error}</p>}<div className="form-actions"><Button variant="secondary" onClick={onCancel}>Cancel</Button><Button type="submit" busy={busy}>Save farm</Button></div></form>
}
export default function Farms(){
  const {farms,farmers,crops,plots,client,setSelectedId}=useApp();const [editor,setEditor]=useState(null);const action=useAction();
  const remove=(type,id,name)=>{if(window.confirm('Delete '+name+'? Associated plot records will be removed permanently.'))action.run(()=>client.remove('/'+type+'/'+id),'Deleted '+name,()=>setEditor(null))};
  const save=(data)=>action.run(()=>editor.id?client.put('/'+editor.type+'/'+editor.id,data):client.post('/'+editor.type,data),'Saved successfully',result=>{if(editor.type==='plots')setSelectedId(result.plot.id);setEditor(null)});
  return <><PageHeading title="Farms & plots" description="Create and maintain demonstration farm records." action={<div className="button-row"><Button variant="secondary" icon={Plus} onClick={()=>setEditor({type:'farms'})}>New farm</Button><Button icon={Plus} disabled={!farms.length} onClick={()=>setEditor({type:'plots'})}>New plot</Button></div>}/>
  {editor&&<Card title={(editor.id?'Edit ':'Create ')+(editor.type==='farms'?'farm':'plot')}>{editor.type==='farms'?<FarmForm key={editor.id||'new-farm'} initial={editor.initial} farmers={farmers} onSave={save} onCancel={()=>setEditor(null)} busy={action.busy} error={action.error}/>:<PlotForm key={editor.id||'new-plot'} initial={editor.initial} farms={farms} crops={crops} onSave={save} onCancel={()=>setEditor(null)} busy={action.busy} error={action.error}/>}</Card>}
  <Card title="Your farms" subtitle={farms.length+' records within this demo account'}>{farms.length?<Table rows={farms} columns={[{key:'name',label:'Farm',render:f=><strong>{f.name}</strong>},{key:'location',label:'Location'},{key:'farmer',label:'Farmer',render:f=>farmers.find(x=>x.id===f.farmerId)?.name},{key:'count',label:'Plots',render:f=>plots.filter(s=>s.plot.farmId===f.id).length},{key:'actions',label:'Actions',render:f=><div className="button-row"><Button variant="ghost" icon={Pencil} onClick={()=>setEditor({type:'farms',id:f.id,initial:{farmerId:f.farmerId,name:f.name,location:f.location}})}>Edit</Button><Button variant="danger" icon={Trash2} onClick={()=>remove('farms',f.id,f.name)}>Delete</Button></div>}]}/>:<Empty message="No farms yet. Create one to add plots."/>}</Card>
  <h2 className="section-title">Your plots</h2><div className="plot-grid">{plots.map(({plot:p,crop,cycle,farmer,latestReading})=><Card key={p.id} className="plot-card"><div className="flex justify-between items-start"><span className="metric-icon green"><Sprout size={22}/></span><Badge tone="neutral">Demo</Badge></div><h3>{p.name}</h3><div className="muted small flex gap-1 items-center"><MapPin size={14}/>{p.location} · {farmer.name}</div><div className="detail-grid"><span>Crop <b>{crop?.name||'—'}</b></span><span>Area <b>{num(p.areaHectares)} ha</b></span><span>Stage <b>{stageLabel(cycle?.stage)}</b></span><span>Moisture <b>{num(latestReading?.moisture)}%</b></span></div><div className="button-row"><Button variant="secondary" onClick={()=>setSelectedId(p.id)}>Select</Button><Button variant="ghost" icon={Pencil} onClick={()=>setEditor({type:'plots',id:p.id,initial:{farmId:p.farmId,name:p.name,location:p.location,areaHectares:p.areaHectares,latitude:p.latitude,longitude:p.longitude,soilType:p.soilType,irrigationMethod:p.irrigationMethod,cropId:crop?.id,stage:cycle?.stage,plantedOn:cycle?.plantedOn}})}>Edit</Button><Button variant="danger" icon={Trash2} onClick={()=>remove('plots',p.id,p.name)}>Delete</Button></div></Card>)}</div>{!plots.length&&<Card><Empty message="No plots yet."/></Card>}
  <Notice>New plots need a soil profile and soil readings. Set these in Soil & weather. All entries here are for demonstration.</Notice></>
}
