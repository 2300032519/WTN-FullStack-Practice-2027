import { useEffect, useState } from 'react'
import { ThemeContext } from './ThemeContext'

export function ThemeProvider({ children }) {
  const [theme, setTheme] = useState('light')

  const toggleTheme = () => setTheme((current) => (current === 'light' ? 'dark' : 'light'))

  // the CSS reads this attribute (:root[data-theme='dark'])
  useEffect(() => {
    document.documentElement.dataset.theme = theme
  }, [theme])

  // every component below the provider can read { theme, toggleTheme }
  return <ThemeContext.Provider value={{ theme, toggleTheme }}>{children}</ThemeContext.Provider>
}
