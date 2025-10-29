import React, { createContext, useContext, useEffect, useState } from 'react'
import { login as apiLogin, register as apiRegister, me as apiMe } from '../api/auth.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [token, setToken] = useState(localStorage.getItem('token'))

  const roles = user?.roles ?? []

  const persist = (resp) => {
    localStorage.setItem('token', resp.accessToken)
    setToken(resp.accessToken)
    setUser(resp.user)
  }

  const login = async (email, password) => {
    const resp = await apiLogin(email, password)
    persist(resp)
  }

  const register = async (email, fullName, password) => {
    const resp = await apiRegister(email, fullName, password)
    persist(resp)
  }

  const refreshMe = async () => {
    if (!localStorage.getItem('token')) return
    try {
      const me = await apiMe()
      setUser(me)
    } catch {
      logout()
    }
  }

  const logout = () => {
    localStorage.removeItem('token')
    setUser(null)
    setToken(null)
  }

  useEffect(() => { if (token && !user) refreshMe() }, [token])

  const hasRole = (r) => roles.includes(r)

  return (
    <AuthContext.Provider value={{ user, token, roles, login, register, logout, refreshMe, hasRole }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
