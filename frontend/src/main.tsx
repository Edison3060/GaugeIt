import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router';
import { App } from './App';
import { initTheme } from './theme';
import './styles.css';

initTheme();

const root = document.getElementById('root');
if (!root) throw new Error('GaugeIt root element is missing');
createRoot(root).render(<StrictMode><BrowserRouter><App /></BrowserRouter></StrictMode>);
