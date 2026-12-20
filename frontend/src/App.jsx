import React from 'react';
import {Routes,Route,Navigate} from 'react-router-dom';
import Layout from './components/Layout';
import Dashboard from './pages/Dashboard';
import Farms from './pages/Farms';
import Soil from './pages/Soil';
import Irrigation from './pages/Irrigation';
import Advisories,{Notifications} from './pages/Advisories';
import Assistant from './pages/Assistant';
export default function App(){return <Routes><Route element={<Layout/>}><Route index element={<Dashboard/>}/><Route path="farms" element={<Farms/>}/><Route path="soil" element={<Soil/>}/><Route path="irrigation" element={<Irrigation/>}/><Route path="advisories" element={<Advisories/>}/><Route path="assistant" element={<Assistant/>}/><Route path="notifications" element={<Notifications/>}/><Route path="*" element={<Navigate to="/" replace/>}/></Route></Routes>}
