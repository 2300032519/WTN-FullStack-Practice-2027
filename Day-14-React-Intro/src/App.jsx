import Welcome from './components/Welcome'
import './App.css'

// App is the root component: the top of the component tree. main.jsx renders it into <div id="root">.
function App() {
  return (
    <div className="app">
      <Welcome />
    </div>
  )
}

export default App
