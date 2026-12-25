// A success message that the user can close
function Notice({ message, onClose }) {
  if (!message) return null
  return (
    <div className="alert alert-success" role="status">
      <span>{message}</span>
      <button className="secondary" onClick={onClose} aria-label="Close message">
        x
      </button>
    </div>
  )
}

export default Notice
