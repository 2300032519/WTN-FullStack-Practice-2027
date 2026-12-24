import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.jsx'

// NOTE: <StrictMode> is left out on purpose in this project.
// In development StrictMode runs every effect twice (mount, cleanup, mount) to find bugs,
// which would show each lifecycle message twice and confuse the lifecycle demo.
// In all other projects StrictMode is kept.
createRoot(document.getElementById('root')).render(<App />)
