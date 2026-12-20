const BASE = (import.meta.env.VITE_API_URL || 'http://localhost:8080/api').replace(/\/$/,'');
export async function request(path,{ userId, method='GET', body, signal }={}){
  let response;
  try {
    response = await fetch(BASE+path,{method,signal,headers:{...(userId?{'X-Demo-User':String(userId)}:{}),...(body!==undefined?{'Content-Type':'application/json'}:{})},...(body!==undefined?{body:JSON.stringify(body)}:{})});
  } catch(error) { if(error.name==='AbortError')throw error; throw new Error('Cannot reach AgriSense. Check that the backend is running.'); }
  if(response.status===204)return null;
  const data=await response.json().catch(()=>null);
  if(!response.ok)throw new Error(data?.fields ? Object.entries(data.fields).map(([k,v])=>k+': '+v).join('; ') : data?.message || data?.error || 'Request failed ('+response.status+')');
  return data;
}
export const api=(id)=>({
  get:(path,signal)=>request(path,{userId:id,signal}),
  post:(path,body)=>request(path,{userId:id,method:'POST',body}),
  put:(path,body)=>request(path,{userId:id,method:'PUT',body}),
  remove:path=>request(path,{userId:id,method:'DELETE'})
});
export const plotPath=(id,suffix='')=>'/plots/'+id+suffix;
