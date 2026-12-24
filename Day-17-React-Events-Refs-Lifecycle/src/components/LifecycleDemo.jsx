import { useCallback, useState } from 'react'

// Mounts and unmounts the given component and shows the lifecycle messages it logs.
function LifecycleDemo({ title, Component }) {
  const [visible, setVisible] = useState(true)
  const [logs, setLogs] = useState([])

  // useCallback keeps the same function between renders, so the effects of the child do not restart
  const log = useCallback((message) => {
    setLogs((previous) => [...previous, `${new Date().toLocaleTimeString()}  ${message}`])
  }, [])

  return (
    <div className="card">
      <h3>{title}</h3>
      <div className="row">
        <button onClick={() => setVisible((v) => !v)}>{visible ? 'Unmount component' : 'Mount component'}</button>
        <button className="secondary" onClick={() => setLogs([])}>Clear log</button>
      </div>

      {visible && <Component log={log} />}

      <ol className="log" aria-label={`${title} log`}>
        {logs.map((line, index) => (
          <li key={index}>{line}</li>
        ))}
      </ol>
    </div>
  )
}

export default LifecycleDemo
