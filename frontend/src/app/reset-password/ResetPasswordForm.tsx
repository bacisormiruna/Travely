'use client'

import Link from 'next/link'
import { useSearchParams } from 'next/navigation'
import { useState } from 'react'
import { apiFetch } from '@/lib/api'
import { errorMessage, passwordProblem } from '@/lib/errors'
import {
  AuthCard,
  CardHeading,
  ErrorMessage,
  FieldLabel,
  SuccessMessage,
  inputClass,
  primaryButtonClass,
} from '@/components/AuthShell'

export function ResetPasswordForm() {
  const token = useSearchParams().get('token')

  const [password, setPassword] = useState('')
  const [confirmation, setConfirmation] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [done, setDone] = useState(false)
  const [pending, setPending] = useState(false)

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)

    if (password !== confirmation) {
      setError('Passwords do not match.')
      return
    }

    const problem = passwordProblem(password)
    if (problem) {
      setError(problem)
      return
    }

    setPending(true)
    try {
      await apiFetch('/api/auth/reset-password', {
        method: 'POST',
        body: { token, newPassword: password },
      })
      setDone(true)
    } catch (err) {
      setError(errorMessage(err, 'reset'))
    } finally {
      setPending(false)
    }
  }

  return (
    <AuthCard>
      <CardHeading
        eyebrow="Password reset"
        text="Choose a new password for your account. You will be signed out on all devices."
        title="New password."
      />

      {!token ? (
        <ErrorMessage message="This reset link is incomplete. Open the link from your email again." />
      ) : done ? (
        <SuccessMessage message="Your password has been changed. You can now sign in with your new password." />
      ) : (
        <form className="space-y-4" onSubmit={handleSubmit}>
          <label className="block">
            <FieldLabel>New password</FieldLabel>
            <input
              autoComplete="new-password"
              className={inputClass}
              minLength={8}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="At least 8 characters, a letter and a number"
              required
              type="password"
              value={password}
            />
          </label>
          <label className="block">
            <FieldLabel>Confirm password</FieldLabel>
            <input
              autoComplete="new-password"
              className={inputClass}
              minLength={8}
              onChange={(e) => setConfirmation(e.target.value)}
              placeholder="Type the password again"
              required
              type="password"
              value={confirmation}
            />
          </label>

          <ErrorMessage message={error} />

          <button className={primaryButtonClass} disabled={pending} type="submit">
            {pending ? 'Saving...' : 'Save password'}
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
  )
}
