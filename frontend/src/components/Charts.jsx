import React from 'react';
import {ResponsiveContainer,LineChart,Line,AreaChart,Area,BarChart,Bar,XAxis,YAxis,CartesianGrid,Tooltip,Legend} from 'recharts';
import {Empty,sourceLabel} from './UI';
const date=v=>new Date(v).toLocaleDateString('en-IN',{day:'numeric',month:'short',timeZone:'Asia/Kolkata'});
const props={stroke:'#89978f',fontSize:11,tickLine:false,axisLine:false};
export function SoilChart({readings=[]}){
  const data=[...readings].reverse().map(r=>({...r,date:date(r.observedAt)}));
  if(!data.length)return <Empty message="No soil readings to chart."/>;
  return <div className="chart" aria-label="Soil moisture trend"><ResponsiveContainer width="100%" height={244}><AreaChart data={data} margin={{top:14,right:12,left:-20,bottom:0}}><defs><linearGradient id="soilFill" x1="0" y1="0" x2="0" y2="1"><stop offset="0%" stopColor="#57966b" stopOpacity={.35}/><stop offset="100%" stopColor="#57966b" stopOpacity={.04}/></linearGradient></defs><CartesianGrid vertical={false} stroke="#e5e9e4"/><XAxis dataKey="date" {...props}/><YAxis unit="%" {...props}/><Tooltip labelFormatter={v=>v} formatter={(v,k)=>[v+'%',k==='moisture'?'Moisture':k]}/><Area type="monotone" dataKey="moisture" stroke="#3d8658" strokeWidth={2.5} fill="url(#soilFill)" dot={{r:3}}/></AreaChart></ResponsiveContainer></div>;
}
export function WeatherChart({records=[]}){
  const data=records.map(r=>({...r,date:date(r.weatherDate+'T12:00:00+05:30')}));
  if(!data.length)return <Empty message="No weather records available."/>;
  return <div className="chart" aria-label="Weather rainfall and reference evapotranspiration"><ResponsiveContainer width="100%" height={244}><BarChart data={data} margin={{top:8,right:12,left:-20,bottom:0}}><CartesianGrid vertical={false} stroke="#e5e9e4"/><XAxis dataKey="date" {...props}/><YAxis unit=" mm" {...props}/><Tooltip/><Legend wrapperStyle={{fontSize:12}}/><Bar name="Rainfall (mm)" dataKey="rainfall" fill="#87b5ba" radius={[5,5,0,0]}/><Bar name="ET0 (mm)" dataKey="et0" fill="#4d8a58" radius={[5,5,0,0]}/></BarChart></ResponsiveContainer></div>
}
export function CropChart({items=[]}){
  const counts={};for(const item of items){const key=item.summary.crop?.name||'Unassigned';counts[key]=(counts[key]||0)+1}
  const data=Object.entries(counts).map(([crop,plots])=>({crop,plots}));
  if(!data.length)return <Empty/>;
  return <div className="chart"><ResponsiveContainer width="100%" height={230}><BarChart data={data} margin={{top:10,right:15,left:-25,bottom:0}}><CartesianGrid vertical={false} stroke="#e5e9e4"/><XAxis dataKey="crop" {...props}/><YAxis allowDecimals={false} {...props}/><Tooltip/><Bar dataKey="plots" name="Plots" fill="#4d8a58" radius={[7,7,0,0]}/></BarChart></ResponsiveContainer></div>
}
