import { useSyncExternalStore } from 'react'
import { clearLogs, getSnapshot, subscribe } from '../logger/logStore'

// Shows the messages written by withLogger.
function LogViewer() {
  const logs = useSyncExternalStore(subscribe, getSnapshot)

  return (
    <div className="card">
      <div className="row">
        <h3>Logger output</h3>
        <button className="secondary" onClick={clearLogs}>
          Clear
        </button>
      </div>
      <ol className="log" aria-label="Logger output">
        {logs.map((line, index) => (
          <li key={index}>{line}</li>
        ))}
      </ol>
    </div>
  )
}

export default LogViewer
