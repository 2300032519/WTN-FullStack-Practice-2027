import { useRef, useState } from 'react'

// Exercise 2: useRef gives direct access to a DOM element, without causing a re-render.
function RefsDemo() {
  const inputRef = useRef(null)
  const boxRef = useRef(null)
  const [readValue, setReadValue] = useState('')
  const [boxInfo, setBoxInfo] = useState('')

  const focusInput = () => inputRef.current.focus() // 1. focus an input field

  const readInput = () => setReadValue(inputRef.current.value) // 2. read an input value (uncontrolled input)

  const inspectBox = () => {
    // 3. access a DOM element: read its properties and change it directly
    const box = boxRef.current
    box.classList.toggle('highlight')
    setBoxInfo(`<${box.tagName.toLowerCase()}> element, ${box.offsetWidth}px wide, class="${box.className}"`)
  }

  return (
    <div className="card">
      <div className="row">
        <input ref={inputRef} placeholder="Type something" aria-label="Ref input" />
        <button onClick={focusInput}>Focus the input</button>
        <button onClick={readInput}>Read the value</button>
      </div>
      <p>Value read through the ref: <strong data-testid="read-value">{readValue}</strong></p>

      <div ref={boxRef} className="demo-box">
        I am a DOM element
      </div>
      <div className="row">
        <button onClick={inspectBox}>Access the DOM element</button>
      </div>
      <p className="muted" data-testid="box-info">{boxInfo}</p>
    </div>
  )
}

export default RefsDemo
