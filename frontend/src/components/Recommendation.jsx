import React from 'react';
import {Droplets,ArrowRight,Info} from 'lucide-react';
import {ActionBadge,Card,Badge,num,sourceLabel,Notice} from './UI';
export default function Recommendation({rec,compact=false}){
  if(!rec)return null;const i=rec.inputs;
  return <Card className="recommendation" title="Irrigation recommendation" action={<ActionBadge action={rec.action}/>}>
    <div className="rec-hero"><span className="rec-icon"><Droplets size={25}/></span><div><h3>{rec.action==='IRRIGATE'?'Monitor low moisture and consider irrigation':rec.action==='WAIT'?'Wait and reassess': 'Review the plot before acting'}</h3><p>{rec.reasons?.at(-2)||rec.reasons?.[0]}</p></div></div>
    <div className="calc-grid"><div><span>Crop coefficient</span><strong>{num(i?.kc,2)}</strong></div><div><span>Reference ET₀</span><strong>{num(i?.et0,2)} <small>mm</small></strong></div><div><span>Crop ETc</span><strong>{num(rec.etcMm,2)} <small>mm/day</small></strong></div></div>
    {!compact&&<><div className="calc-grid mt-3"><div><span>Net modeled depth</span><strong>{num(rec.netMm,2)} <small>mm</small></strong></div><div><span>Gross modeled demand</span><strong>{num(rec.grossLitres,0)} <small>L</small></strong></div><div><span>Weather source</span><strong className="small">{sourceLabel(i?.weatherSource)}</strong></div></div><h3 className="mt-4">Why this result?</h3><ul className="reason-list">{rec.reasons.map((reason,index)=><li key={index}>{reason}</li>)}</ul><div className="detail-grid"><span>Soil source: <b>{sourceLabel(i?.soilSource)}</b></span><span>Moisture: <b>{num(i?.moisture)}%</b></span><span>Thresholds: <b>{num(i?.lower)}–{num(i?.upper)}%</b></span><span>Tomorrow rain: <b>{num(i?.tomorrowRain)} mm</b></span></div></>}
    <Notice tone="warning">{rec.caveat}</Notice>
  </Card>
}
