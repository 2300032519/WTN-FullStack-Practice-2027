// Exercise 3: loading message
function Loading({ text = 'Loading...' }) {
  return (
    <p className="loading" role="status">
      <span className="spinner" aria-hidden="true" /> {text}
    </p>
  )
}

export default Loading
