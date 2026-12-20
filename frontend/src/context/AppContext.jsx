import React,{createContext,useCallback,useContext,useEffect,useMemo,useState} from 'react';
import {api,request} from '../api';
const AppContext=createContext(null);
const initialFilters={farmer:'',crop:'',location:'',plot:''};
export function AppProvider({children}){
  const [users,setUsers]=useState([]),[userId,setUserId]=useState(2),[selectedId,setSelectedId]=useState(null),[plots,setPlots]=useState([]),[farms,setFarms]=useState([]),[farmers,setFarmers]=useState([]),[crops,setCrops]=useState([]),[filters,setFilters]=useState(initialFilters),[toasts,setToasts]=useState([]),[version,setVersion]=useState(0),[loading,setLoading]=useState(true),[error,setError]=useState('');
  const refresh=useCallback(()=>setVersion(v=>v+1),[]);
  const notify=useCallback((message,type='success')=>{
    const id=crypto.randomUUID();setToasts(items=>[...items,{id,message,type}]);setTimeout(()=>setToasts(items=>items.filter(x=>x.id!==id)),5000);
  },[]);
  const dismiss=useCallback(id=>setToasts(items=>items.filter(x=>x.id!==id)),[]);
  const switchUser=useCallback(id=>{setUserId(Number(id));setSelectedId(null);setPlots([]);setFarms([]);setFarmers([]);setFilters(initialFilters);setLoading(true)},[]);
  useEffect(()=>{
    const controller=new AbortController();setLoading(true);setError('');
    const client=api(userId);
    Promise.all([request('/demo-users',{signal:controller.signal}),client.get('/plots',controller.signal),client.get('/farms',controller.signal),client.get('/farmers',controller.signal),client.get('/crops',controller.signal)])
      .then(([u,p,f,fa,c])=>{if(controller.signal.aborted)return;setUsers(u);setPlots(p);setFarms(f);setFarmers(fa);setCrops(c);setSelectedId(previous=>p.some(x=>x.plot.id===previous)?previous:(p[0]?.plot.id??null));setLoading(false)})
      .catch(e=>{if(e.name!=='AbortError'){setError(e.message);setLoading(false)}});
    return ()=>controller.abort();
  },[userId,version]);
  const user=users.find(u=>u.id===userId),selected=plots.find(p=>p.plot.id===selectedId);
  const value=useMemo(()=>({users,user,userId,switchUser,selectedId,setSelectedId,selected,plots,farms,farmers,crops,filters,setFilters,toasts,notify,dismiss,version,refresh,loading,error,client:api(userId)}),[users,user,userId,switchUser,selectedId,selected,plots,farms,farmers,crops,filters,toasts,notify,dismiss,version,refresh,loading,error]);
  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
}
export function useApp(){const value=useContext(AppContext);if(!value)throw new Error('Use AppProvider');return value}
