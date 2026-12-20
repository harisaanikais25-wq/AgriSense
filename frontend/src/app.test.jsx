import React from 'react';
import {describe,it,expect,vi,afterEach} from 'vitest';
import {render,screen,fireEvent,waitFor} from '@testing-library/react';
import {MemoryRouter} from 'react-router-dom';
import {PlotForm} from './pages/Farms';
import {AssistantPanel} from './pages/Assistant';
import {AppProvider} from './context/AppContext';
import App from './App';
import {DataState} from './components/UI';
import {request} from './api';
const farms=[{id:1,name:'Demo Farm',farmerId:1,location:'Athani'}];
const crops=[{id:1,name:'Sugarcane'}];
afterEach(()=>vi.restoreAllMocks());
describe('Plot management',()=>{
  it('submits controlled inputs with numeric values',()=>{
    const save=vi.fn();
    render(<PlotForm farms={farms} crops={crops} onSave={save} onCancel={()=>{}}/>);
    fireEvent.change(screen.getByLabelText('Plot name'),{target:{value:'New demo plot'}});
    fireEvent.change(screen.getByLabelText('Location'),{target:{value:'Athani'}});
    fireEvent.change(screen.getByLabelText('Area (hectares)'),{target:{value:'1.5'}});
    fireEvent.change(screen.getByLabelText('Latitude'),{target:{value:'16.73'}});
    fireEvent.change(screen.getByLabelText('Longitude'),{target:{value:'75.06'}});
    fireEvent.click(screen.getByRole('button',{name:'Save plot'}));
    expect(save).toHaveBeenCalledWith(expect.objectContaining({name:'New demo plot',farmId:1,cropId:1,areaHectares:1.5,latitude:16.73}));
  });
  it('cancels an edit',()=>{
    const cancel=vi.fn();render(<PlotForm farms={farms} crops={crops} onSave={()=>{}} onCancel={cancel}/>);
    fireEvent.click(screen.getByRole('button',{name:'Cancel'}));expect(cancel).toHaveBeenCalledOnce();
  });
});
describe('API and conditional states',()=>{
  it('shows loading, empty and error',()=>{
    const {rerender}=render(<DataState state={{loading:true}}>{()=><div>Data</div>}</DataState>);
    expect(screen.getByRole('status')).toBeInTheDocument();
    rerender(<DataState state={{data:[]}} empty="No plots">{()=>null}</DataState>);expect(screen.getByText('No plots')).toBeInTheDocument();
    rerender(<DataState state={{error:'Server down'}}>{()=>null}</DataState>);expect(screen.getByRole('alert')).toHaveTextContent('Server down');
  });
  it('normalizes validation errors and passes demo identity',async()=>{
    vi.stubGlobal('fetch',vi.fn(async()=>({ok:false,status:400,json:async()=>({fields:{moisture:'invalid'}})})));
    await expect(request('/plots/1/readings',{userId:2,method:'POST',body:{moisture:200}})).rejects.toThrow('moisture: invalid');
    expect(fetch).toHaveBeenCalledWith(expect.stringContaining('/plots/1/readings'),expect.objectContaining({headers:expect.objectContaining({'X-Demo-User':'2'})}));
    vi.unstubAllGlobals();
  });
  it('navigates with context-backed demo user and empty plot list',async()=>{
    vi.stubGlobal('fetch',vi.fn(async url=>({ok:true,status:200,json:async()=>url.endsWith('/demo-users')?[{id:2,name:'Demo Farmer',role:'FARMER'}]:url.endsWith('/farms')?farms:url.endsWith('/farmers')?[{id:1,name:'Fictional'}]:url.endsWith('/crops')?crops:[]})));
    render(<MemoryRouter><AppProvider><App/></AppProvider></MemoryRouter>);
    expect(await screen.findByText('Your farm overview')).toBeInTheDocument();
    fireEvent.click(screen.getByRole('link',{name:'Farms & plots'}));
    expect(await screen.findByRole('heading',{name:'Farms & plots'})).toBeInTheDocument();
    expect(screen.getByText('Demo Farm')).toBeInTheDocument();
    vi.unstubAllGlobals();
  });
});
describe('AI assistant',()=>{
  it('renders the fallback with separate authoritative recommendation',async()=>{
    const result={status:'FALLBACK',answer:{explanation:'AI unavailable.',nextSteps:['Review soil data.'],limitations:['Demo only']},authoritativeRecommendation:{action:'REVIEW',etcMm:null},contextUsed:['plot']};
    const client={post:vi.fn(async()=>result)};
    const action={busy:false,run:async(fn,msg,after)=>after(await fn())};
    render(<AssistantPanel plotId={1} client={client} action={action}/>);
    fireEvent.change(screen.getByLabelText('Question'),{target:{value:'Should I water?'}});
    fireEvent.click(screen.getByRole('button',{name:'Ask assistant'}));
    expect(await screen.findByText('Rule-based fallback')).toBeInTheDocument();
    expect(screen.getByText('Authoritative calculation · unchanged')).toBeInTheDocument();
    expect(client.post).toHaveBeenCalledWith('/plots/1/assistant',{question:'Should I water?'});
  });
});
