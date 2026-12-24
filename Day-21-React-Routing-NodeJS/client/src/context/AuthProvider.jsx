import { useState } from 'react'
import { AuthContext } from './AuthContext'

// Demo users. A real application asks the backend (for example Spring Security with JWT) to check the password;
// this front-end simulation only teaches the React part: sharing the logged in user with every component.
const USERS = [
  { username: 'admin', password: 'admin123', name: 'Admin User', role: 'ADMIN' },
  { username: 'student', password: 'student123', name: 'Anitha Reddy', role: 'STUDENT' },
]
const STORAGE_KEY = 'sms-user'

function readStoredUser() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY))
  } catch {
    return null
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(readStoredUser) // a function: read localStorage only once, on the first render

  const login = (username, password) => {
    const found = USERS.find((u) => u.username === username && u.password === password)
    if (!found) return false
    const loggedIn = { username: found.username, name: found.name, role: found.role } // never keep the password
    setUser(loggedIn)
    localStorage.setItem(STORAGE_KEY, JSON.stringify(loggedIn)) // the login survives a page refresh
    return true
  }

  const logout = () => {
    setUser(null)
    localStorage.removeItem(STORAGE_KEY)
  }

  return <AuthContext.Provider value={{ user, login, logout }}>{children}</AuthContext.Provider>
}
