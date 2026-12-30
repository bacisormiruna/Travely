'use client'

import Link from 'next/link'
import { useState } from 'react'
import { apiFetch } from '@/lib/api'
import { errorMessage } from '@/lib/errors'
import {
  AuthCard,
  AuthShell,
  CardHeading,
  ErrorMessage,
  FieldLabel,
  SuccessMessage,
  inputClass,
  primaryButtonClass,
} from '@/components/AuthShell'

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [sent, setSent] = useState(false)
  const [pending, setPending] = useState(false)

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)
    setPending(true)
    try {
      await apiFetch('/api/auth/forgot-password', { method: 'POST', body: { email: email.trim() } })
      setSent(true)
    } catch (err) {
      setError(errorMessage(err, 'forgot'))
    } finally {
      setPending(false)
    }
  }

  return (
    <AuthShell>
      <AuthCard>
        <CardHeading
          eyebrow="Password reset"
          text="Enter your account email and we'll send you a link to choose a new password."
          title="Forgot your password?"
        />

        {sent ? (
          <SuccessMessage message="If an account exists for this email, you will receive a reset link in a few moments. The link is valid for 30 minutes." />
        ) : (
          <form className="space-y-4" onSubmit={handleSubmit}>
            <label className="block">
              <FieldLabel>Email</FieldLabel>
              <input
                autoComplete="email"
                className={inputClass}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="alex@email.com"
                required
                type="email"
                value={email}
              />
            </label>

            <ErrorMessage message={error} />

            <button className={primaryButtonClass} disabled={pending} type="submit">
              {pending ? 'Sending...' : 'Send reset link'}
            </button>
          </form>
        )}

        <Link
          className="mt-5 block text-center text-xs font-medium text-white/35 transition hover:text-white"
          href="/login"
        >
          Back to sign in
        </Link>
      </AuthCard>
    </AuthShell>
  )
}
