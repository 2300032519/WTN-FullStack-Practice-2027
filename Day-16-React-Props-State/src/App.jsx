import StudentCard from './components/StudentCard'
import Counter from './components/Counter'
import MarksCalculator from './components/MarksCalculator'
import StudentSearch from './components/StudentSearch'
import './App.css'

function App() {
  return (
    <div className="app">
      <h1>React Props and State</h1>

      <section className="exercise">
        <h2>Exercise 1 - StudentCard with props</h2>
        <div className="grid">
          {/* The parent passes the four values as props */}
          <StudentCard id={101} name="Himasri" department="CSE" marks={95} />
          <StudentCard id={102} name="Ravi Kumar" department="ECE" marks={72} />
          <StudentCard id={103} name="Kiran Teja" department="ECE" marks={38} />
        </div>
      </section>

      <section className="exercise">
        <h2>Exercise 2 - Counter with useState</h2>
        <Counter />
      </section>

      <section className="exercise">
        <h2>Exercise 3 - Marks calculator</h2>
        <MarksCalculator />
      </section>

      <section className="exercise">
        <h2>Exercise 4 - Student search</h2>
        <StudentSearch />
      </section>
    </div>
  )
}

export default App
