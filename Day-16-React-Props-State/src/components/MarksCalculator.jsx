import { useState } from 'react'

const SUBJECTS = ['Java', 'DBMS', 'Web Technologies', 'Data Structures', 'Operating Systems']
const PASS_MARK = 35 // a student passes when EVERY subject has at least 35

// Exercise 3: marks calculator.
// Only the typed values are state. Total, average and result are DERIVED from the state on every render,
// so they can never get out of sync with the inputs.
function MarksCalculator() {
  const [marks, setMarks] = useState(Array(SUBJECTS.length).fill(''))

  const handleChange = (index, value) => {
    // keep the field empty, otherwise limit the value to 0..100
    const cleaned = value === '' ? '' : Math.min(100, Math.max(0, Number(value)))
    setMarks((previous) => previous.map((m, i) => (i === index ? cleaned : m)))
  }

  const allEntered = marks.every((m) => m !== '')
  const numbers = marks.map(Number)
  const total = numbers.reduce((sum, m) => sum + m, 0)
  const average = total / SUBJECTS.length
  const passed = allEntered && numbers.every((m) => m >= PASS_MARK)

  return (
    <div className="card calculator">
      <div className="calc-grid">
        {SUBJECTS.map((subject, index) => (
          <label key={subject}>
            {subject}
            <input
              type="number"
              min="0"
              max="100"
              value={marks[index]}
              onChange={(event) => handleChange(index, event.target.value)}
              placeholder="0 - 100"
            />
          </label>
        ))}
      </div>

      <p>
        Total: <strong data-testid="total">{total}</strong> / {SUBJECTS.length * 100}
      </p>
      <p>
        Average: <strong data-testid="average">{average.toFixed(2)}</strong>
      </p>

      {allEntered ? (
        <span className={passed ? 'badge pass' : 'badge fail'}>{passed ? 'Pass' : 'Fail'}</span>
      ) : (
        <p className="muted">Enter the marks of all 5 subjects to see Pass or Fail (pass mark {PASS_MARK} in each subject).</p>
      )}

      <div className="row">
        <button className="secondary" onClick={() => setMarks(Array(SUBJECTS.length).fill(''))}>
          Clear
        </button>
      </div>
    </div>
  )
}

export default MarksCalculator
