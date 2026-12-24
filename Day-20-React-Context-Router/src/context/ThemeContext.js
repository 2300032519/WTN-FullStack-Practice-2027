import { createContext } from 'react'

// A context is a "channel" for data that many components need, so it does not have to be passed
// through every level as props ("prop drilling").
export const ThemeContext = createContext(null)
