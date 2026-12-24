import { useState } from 'react'

// The classic render props example: the tracking logic is reused, the display is chosen by the caller.
function MouseTracker({ render }) {
  const [position, setPosition] = useState({ x: 0, y: 0 })

  return (
    <div className="tracker" onMouseMove={(event) => setPosition({ x: event.clientX, y: event.clientY })}>
      {render(position)}
    </div>
  )
}

export default MouseTracker
