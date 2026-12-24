// Reusable form fields (Exercise 1).
// They work in BOTH ways: pass value + onChange (controlled) or defaultValue (uncontrolled).
// Any other prop (type, placeholder, onBlur, ...) is passed to the HTML element.

export function TextField({ label, name, error, ...inputProps }) {
  const id = `field-${name}`
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <input id={id} name={name} aria-invalid={Boolean(error)} aria-describedby={error ? `${id}-error` : undefined} {...inputProps} />
      {error && (
        <p className="error" id={`${id}-error`} role="alert">
          {error}
        </p>
      )}
    </div>
  )
}

export function SelectField({ label, name, options, error, ...selectProps }) {
  const id = `field-${name}`
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <select id={id} name={name} aria-invalid={Boolean(error)} {...selectProps}>
        <option value="">-- Select --</option>
        {options.map((option) => (
          <option key={option} value={option}>
            {option}
          </option>
        ))}
      </select>
      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}
    </div>
  )
}

export function RadioGroupField({ label, name, options, error, value, onChange }) {
  // value === undefined -> uncontrolled radio buttons (the browser keeps the selection)
  const controlled = value !== undefined
  return (
    <fieldset className="field">
      <legend>{label}</legend>
      <div className="radio-row">
        {options.map((option) => (
          <label key={option}>
            <input
              type="radio"
              name={name}
              value={option}
              checked={controlled ? value === option : undefined}
              onChange={controlled ? onChange : undefined}
            />
            {option}
          </label>
        ))}
      </div>
      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}
    </fieldset>
  )
}
