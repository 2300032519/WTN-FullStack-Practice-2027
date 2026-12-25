import { useState } from 'react'

// Exercise 2 - Student Search: the text is sent to the backend (GET /api/students/search?q=...)
function SearchBar({ onSearch, onClear }) {
  const [text, setText] = useState('')

  const handleSubmit = (event) => {
    event.preventDefault()
    onSearch(text.trim())
  }

  const handleClear = () => {
    setText('')
    onClear()
  }

  return (
    <form className="row search-bar" onSubmit={handleSubmit} role="search">
      <input value={text} onChange={(event) => setText(event.target.value)} placeholder="Search by name or email" aria-label="Search students" />
      <button type="submit">Search</button>
      <button type="button" className="secondary" onClick={handleClear}>
        Clear
      </button>
    </form>
  )
}

export default SearchBar
