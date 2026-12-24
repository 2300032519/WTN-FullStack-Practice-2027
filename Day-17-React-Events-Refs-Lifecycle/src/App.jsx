import EventsDemo from './components/EventsDemo'
import RefsDemo from './components/RefsDemo'
import LifecycleDemo from './components/LifecycleDemo'
import LifecycleClass from './components/LifecycleClass'
import LifecycleHooks from './components/LifecycleHooks'
import './App.css'

function App() {
  return (
    <div className="app">
      <h1>React Events, Refs and Lifecycle</h1>

      <section className="exercise">
        <h2>Exercise 1 - onClick, onChange, onSubmit</h2>
        <EventsDemo />
      </section>

      <section className="exercise">
        <h2>Exercise 2 - useRef</h2>
        <RefsDemo />
      </section>

      <section className="exercise">
        <h2>Exercise 3 - Class component lifecycle</h2>
        <LifecycleDemo title="Class component" Component={LifecycleClass} />
      </section>

      <section className="exercise">
        <h2>Exercise 4 - The same with useEffect</h2>
        <LifecycleDemo title="Function component with useEffect" Component={LifecycleHooks} />
      </section>
    </div>
  )
}

export default App
