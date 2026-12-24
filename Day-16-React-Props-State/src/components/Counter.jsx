import { useState } from 'react'

// Exercise 2: STATE. useState returns the current value and a function to change it.
// When the setter is called, React re-renders the component with the new value.
function Counter() {
  const [count, setCount] = useState(0)

  return (
    <div className="card counter">
      <p className="count" aria-label="count">{count}</p>
      <div className="row">
        <button onClick={() => setCount((c) => c - 1)} disabled={count === 0}>
          - Decrease
        </button>
        <button onClick={() => setCount((c) => c + 1)}>+ Increase</button>
        <button className="secondary" onClick={() => setCount(0)}>
          Reset
        </button>
      </div>
    </div>
  )
}

export default Counter
