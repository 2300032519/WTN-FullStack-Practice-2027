// A tiny store where the withLogger HOC writes its messages and the LogViewer reads them.
let entries = []
const listeners = new Set()

export function addLog(message) {
  const time = new Date().toLocaleTimeString()
  entries = [...entries, `${time}  ${message}`] // a NEW array each time, so React can see the change
  console.log(`[withLogger] ${message}`) // also visible in the browser console
  listeners.forEach((listener) => listener())
}

export function clearLogs() {
  entries = []
  listeners.forEach((listener) => listener())
}

// Functions required by useSyncExternalStore
export function subscribe(listener) {
  listeners.add(listener)
  return () => listeners.delete(listener)
}

export function getSnapshot() {
  return entries
}
