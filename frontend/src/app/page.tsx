'use client'

import Link from 'next/link'
import { useAuth } from '@/lib/auth'
import { AuthCard, AuthShell, CardHeading, primaryButtonClass } from '@/components/AuthShell'

export default function HomePage() {
  const { user, status, logout } = useAuth()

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
        <button className={primaryButtonClass} onClick={() => logout()} type="button">
          Sign out
        </button>
      </AuthCard>
    </AuthShell>
  )
}
