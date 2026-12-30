'use client'

import Link from 'next/link'
import { useState } from 'react'
import { useAuth } from '@/lib/auth'
import { AuthCard, AuthShell, CardHeading, ErrorMessage, primaryButtonClass } from '@/components/AuthShell'

export default function HomePage() {
  const { user, status, logout } = useAuth()

  const [logoutError, setLogoutError] = useState<string | null>(null)

  async function handleLogout() {
    setLogoutError(null)
    try {
      await logout()
    } catch {
      setLogoutError("We couldn't sign you out. Check your connection and try again.")
    }
  }

  if (status === 'loading') {
    return (
      <AuthShell>
        <p className="text-center text-sm text-white/45">Loading...</p>
      </AuthShell>
    )
  }

  if (!user) {
    return (
      <AuthShell>
        <AuthCard>
          <CardHeading
            eyebrow="Travely"
            text="Discover destinations, save your favorite places and plan your trips."
            title="Discover. Save. Travel."
          />
          <Link className={`${primaryButtonClass} block text-center`} href="/login">
            Sign in
          </Link>
        </AuthCard>
      </AuthShell>
    )
  }

  return (
      <AuthShell>
        <AuthCard>
          <CardHeading
              eyebrow={user.role === 'ADMIN' ? 'Administrator' : 'Traveler'}
              text={`Signed in as ${user.email}.`}
              title={`Hi, ${user.firstName}!`}
          />
          <div className="space-y-4">
            <ErrorMessage message={logoutError} />
            <button className={primaryButtonClass} onClick={handleLogout} type="button">
              Sign out
            </button>
          </div>
        </AuthCard>
      </AuthShell>
  )
}
