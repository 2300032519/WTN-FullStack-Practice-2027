import { useState } from 'react'

// Exercise 3: RENDER PROPS. ListFilter owns the logic (the search text and the filtering) and
// does NOT decide how the result looks: it calls the function it received as "children" (the render prop).
function ListFilter({ items, fields, children }) {
  const [query, setQuery] = useState('')
  const text = query.trim().toLowerCase()
  const filtered = items.filter((item) => fields.some((field) => String(item[field]).toLowerCase().includes(text)))

  return (
    <div>
      <input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Type to filter" aria-label="Filter" />
      {/* the parent decides what to draw with the filtered data */}
      {children(filtered)}
    </div>
  )
}

export default ListFilter
