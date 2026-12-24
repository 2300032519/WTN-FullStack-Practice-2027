import { Component } from 'react'

// Exercise 3: lifecycle methods of a CLASS component.
class LifecycleClass extends Component {
  state = { count: 0, seconds: 0 }

  // Runs ONCE, after the component has been added to the page (mounted).
  // Typical use: start a timer, call an API, add an event listener.
  componentDidMount() {
    this.props.log('componentDidMount: component is on the page, timer started')
    this.timer = setInterval(() => {
      this.setState((state) => ({ seconds: state.seconds + 1 }))
    }, 1000)
  }

  // Runs after EVERY update (state or props changed), but not for the first render.
  componentDidUpdate(prevProps, prevState) {
    if (prevState.count !== this.state.count) {
      this.props.log(`componentDidUpdate: count changed from ${prevState.count} to ${this.state.count}`)
    }
  }

  // Runs ONCE, just before the component is removed from the page. Typical use: clean up.
  componentWillUnmount() {
    clearInterval(this.timer)
    this.props.log('componentWillUnmount: timer stopped, component is leaving')
  }

  render() {
    return (
      <div>
        <p>Seconds since mounted: <strong>{this.state.seconds}</strong></p>
        <button onClick={() => this.setState((state) => ({ count: state.count + 1 }))}>
          Count: {this.state.count}
        </button>
      </div>
    )
  }
}

export default LifecycleClass
