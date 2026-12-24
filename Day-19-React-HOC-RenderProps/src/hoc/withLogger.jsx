import { useEffect } from 'react'
import { addLog } from '../logger/logStore'

// Exercise 1: a HIGHER ORDER COMPONENT is a function that takes a component and returns a NEW component
// with extra behaviour. withLogger adds logging (mount, every render, unmount) to any component.
function withLogger(WrappedComponent) {
  const name = WrappedComponent.displayName || WrappedComponent.name || 'Component'

  function WithLogger(props) {
    // runs once after the component appears, and its cleanup runs when it disappears
    useEffect(() => {
      addLog(`${name} mounted`)
      return () => addLog(`${name} unmounted`)
    }, [])

    // no dependency array: runs after EVERY render
    useEffect(() => {
      addLog(`${name} rendered with ${describeProps(props)}`)
    })

    // the original component receives all the props unchanged
    return <WrappedComponent {...props} />
  }

  WithLogger.displayName = `withLogger(${name})` // a readable name in React DevTools
  return WithLogger
}

function describeProps(props) {
  const parts = Object.entries(props).map(([key, value]) =>
    Array.isArray(value) ? `${key}: ${value.length} items` : `${key}: ${String(value)}`,
  )
  return parts.length ? parts.join(', ') : 'no props'
}

export default withLogger
