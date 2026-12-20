import {useEffect,useState,useCallback} from 'react';
import {useApp} from './context/AppContext';
import {api} from './api';
export function useLoad(path){
  const {userId,version}=useApp();
  const [state,setState]=useState({data:null,error:'',loading:!!path});
  const [revision,setRevision]=useState(0);
  const reload=useCallback(()=>setRevision(v=>v+1),[]);
  useEffect(()=>{
    const controller=new AbortController();
    if(!path){setState({data:null,error:'',loading:false});return;}
    setState({data:null,error:'',loading:true});
    api(userId).get(path,controller.signal).then(data=>{if(!controller.signal.aborted)setState({data,error:'',loading:false})}).catch(e=>{if(e.name!=='AbortError'&&!controller.signal.aborted)setState({data:null,error:e.message,loading:false})});
    return ()=>controller.abort();
  },[path,userId,version,revision]);
  return {...state,reload};
}
export function useAction(){
  const {notify,refresh}=useApp();const [busy,setBusy]=useState(false),[error,setError]=useState('');
  async function run(action,message,after,{refreshData=true}={}){
    setBusy(true);setError('');
    try{const result=await action();if(message)notify(message);if(refreshData)refresh();after?.(result);return result}
    catch(e){setError(e.message);notify(e.message,'error');return null}
    finally{setBusy(false)}
  }
  return {busy,error,run};
}
