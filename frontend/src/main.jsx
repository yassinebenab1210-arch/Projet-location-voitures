import React from 'react'
import ReactDOM from 'react-dom/client'
import App from './App.jsx'
import { ToastProvider } from './components/ui.jsx'
import { AuthProvider } from './auth.jsx'
import './style.css'

ReactDOM.createRoot(document.getElementById('root')).render(
  <AuthProvider><ToastProvider><App /></ToastProvider></AuthProvider>
)
