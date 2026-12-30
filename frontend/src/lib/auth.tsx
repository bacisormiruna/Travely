'use client'

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import {
  apiFetch,
  refreshSession,
  setAccessToken,
  setSessionExpiredHandler,
  type AuthResponse,
  type LoginResponse,
  type User,
} from './api'

type AuthStatus = 'loading' | 'authenticated' | 'anonymous'

export type LoginOutcome = { mfaRequired: true; mfaToken: string } | { mfaRequired: false }

export type RegisterData = {
  firstName: string
  lastName: string
  email: string
  password: string
}

type AuthContextValue = {
  user: User | null
  status: AuthStatus
  login: (email: string, password: string) => Promise<LoginOutcome>
  verifyMfa: (mfaToken: string, code: string) => Promise<void>
  register: (data: RegisterData) => Promise<LoginOutcome>
  logout: () => Promise<void>
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [status, setStatus] = useState<AuthStatus>('loading')

  const applySession = useCallback((auth: AuthResponse) => {
    setAccessToken(auth.accessToken)
    setUser(auth.user)
    setStatus('authenticated')
  }, [])

  useEffect(() => {
    refreshSession().then((auth) => {
      if (auth) {
        applySession(auth)
      } else {
        setStatus('anonymous')
      }
    })
  }, [applySession])

  useEffect(() => {
    setSessionExpiredHandler(() => {
      setUser(null)
      setStatus('anonymous')
    })
    return () => setSessionExpiredHandler(null)
  }, [])

  const login = useCallback(
    async (email: string, password: string): Promise<LoginOutcome> => {
      const response = await apiFetch<LoginResponse>('/api/auth/login', {
        method: 'POST',
        body: { email, password },
      })
      if (response.mfaRequired) {
        return { mfaRequired: true, mfaToken: response.mfaToken }
      }
      applySession(response)
      return { mfaRequired: false }
    },
    [applySession],
  )

  const verifyMfa = useCallback(
    async (mfaToken: string, code: string) => {
      const auth = await apiFetch<AuthResponse>('/api/auth/login/2fa', {
        method: 'POST',
        body: { mfaToken, code },
      })
      applySession(auth)
    },
    [applySession],
  )

  const register = useCallback(
    async (data: RegisterData): Promise<LoginOutcome> => {
      await apiFetch('/api/auth/register', { method: 'POST', body: data })
      return login(data.email, data.password)
    },
    [login],
  )

  const logout = useCallback(async () => {
    await apiFetch('/api/auth/logout', { method: 'POST' })
    setAccessToken(null)
    setUser(null)
    setStatus('anonymous')
  }, [])

  const value = useMemo(
    () => ({ user, status, login, verifyMfa, register, logout }),
    [user, status, login, verifyMfa, register, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used inside <AuthProvider>')
  }
  return context
}
