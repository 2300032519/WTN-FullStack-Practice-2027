import { useEffect, useRef, useState } from 'react'

// Exercise 4: the SAME behaviour as LifecycleClass, written as a function component with useEffect.
function LifecycleHooks({ log }) {
  const [count, setCount] = useState(0)
  const [seconds, setSeconds] = useState(0)
  const isFirstRender = useRef(true)

  // componentDidMount + componentWillUnmount:
  // an effect with an EMPTY dependency array runs once after the first render,
  // and the function it returns (the cleanup) runs when the component is removed.
  useEffect(() => {
    log('useEffect (empty array): component is on the page, timer started')
    const timer = setInterval(() => setSeconds((s) => s + 1), 1000)

    return () => {
      clearInterval(timer)
      log('cleanup of useEffect: timer stopped, component is leaving')
    }
  }, [log])

  // componentDidUpdate: an effect with [count] runs after every change of count.
  // It also runs after the first render, so the first run is skipped to behave like componentDidUpdate.
  useEffect(() => {
    if (isFirstRender.current) {
      isFirstRender.current = false
      return
    }
    log(`useEffect ([count]): count changed to ${count}`)
  }, [count, log])

  return (
    <div>
      <p>Seconds since mounted: <strong>{seconds}</strong></p>
      <button onClick={() => setCount((c) => c + 1)}>Count: {count}</button>
    </div>
  )
}

export default LifecycleHooks
