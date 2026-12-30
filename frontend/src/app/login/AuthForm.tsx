'use client'

import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useEffect, useState } from 'react'
import { ApiError } from '@/lib/api'
import { useAuth, type LoginOutcome } from '@/lib/auth'
import { errorMessage, passwordProblem } from '@/lib/errors'
import {
  AuthCard,
  CardHeading,
  ErrorMessage,
  FieldLabel,
  inputClass,
  primaryButtonClass,
} from '@/components/AuthShell'

type Mode = 'login' | 'register' | 'mfa'

export function AuthForm() {
  const router = useRouter()
  const { status, login, register, verifyMfa } = useAuth()

  const [mode, setMode] = useState<Mode>('login')
  const [firstName, setFirstName] = useState('')
  const [lastName, setLastName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [code, setCode] = useState('')
  const [mfaToken, setMfaToken] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)

  useEffect(() => {
    if (status === 'authenticated') router.replace('/')
  }, [status, router])

  function switchMode(next: Mode) {
    setMode(next)
    setError(null)
    setCode('')
  }

  function handleOutcome(outcome: LoginOutcome) {
    if (outcome.mfaRequired) {
      setMfaToken(outcome.mfaToken)
      switchMode('mfa')
    }
  }

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)

    if (mode === 'register') {
      const problem = passwordProblem(password)
      if (problem) {
        setError(problem)
        return
      }
    }

    setPending(true)

    try {
      if (mode === 'login') {
        handleOutcome(await login(email.trim(), password))
      } else if (mode === 'register') {
        handleOutcome(
          await register({
            firstName: firstName.trim(),
            lastName: lastName.trim(),
            email: email.trim(),
            password,
          }),
        )
      } else if (mfaToken) {
        await verifyMfa(mfaToken, code.trim())
      }
    } catch (err) {
      const context = mode === 'mfa' ? 'mfa' : mode
      setError(errorMessage(err, context))

      if (mode === 'mfa' && err instanceof ApiError && err.status === 401) {
        setMfaToken(null)
        setMode('login')
      }
    } finally {
      setPending(false)
    }
  }

  if (mode === 'mfa') {
    return (
      <AuthCard>
        <CardHeading
          eyebrow="Two-step verification"
          text="Enter the 6-digit code from your authenticator app, or one of your recovery codes."
          title="One more step."
        />

        <form className="space-y-4" onSubmit={handleSubmit}>
          <label className="block">
            <FieldLabel>Verification code</FieldLabel>
            <input
              autoComplete="one-time-code"
              autoFocus
              className={`${inputClass} text-center text-lg tracking-[0.4em]`}
              inputMode="text"
              maxLength={12}
              onChange={(e) => setCode(e.target.value)}
              placeholder="123456"
              required
              type="text"
              value={code}
            />
          </label>

          <ErrorMessage message={error} />

          <button className={primaryButtonClass} disabled={pending} type="submit">
            {pending ? 'Verifying...' : 'Verify'}
          </button>
        </form>

        <button
          className="mt-5 block w-full text-center text-xs font-medium text-white/35 transition hover:text-white"
          onClick={() => {
            setMfaToken(null)
            switchMode('login')
          }}
          type="button"
        >
          Back to sign in
        </button>
      </AuthCard>
    )
  }

  return (
    <AuthCard>
      <div className="mb-8 flex rounded-xl border border-white/8 bg-black/20 p-1">
        <button
          className={`flex-1 rounded-lg px-4 py-2.5 text-sm font-semibold transition ${mode === 'login' ? 'bg-[#b7f24a] text-[#10120f]' : 'text-white/55 hover:text-white'}`}
          onClick={() => switchMode('login')}
          type="button"
        >
          Sign in
        </button>
        <button
          className={`flex-1 rounded-lg px-4 py-2.5 text-sm font-semibold transition ${mode === 'register' ? 'bg-[#b7f24a] text-[#10120f]' : 'text-white/55 hover:text-white'}`}
          onClick={() => switchMode('register')}
          type="button"
        >
          Create account
        </button>
      </div>

      <CardHeading
        eyebrow="Welcome"
        text={
          mode === 'login'
            ? 'Sign in to see your wishlist and the places you have visited.'
            : 'Create a traveler account for lists, reviews and itineraries.'
        }
        title={mode === 'login' ? 'Continue the journey.' : 'Start exploring.'}
      />

      <form className="space-y-4" onSubmit={handleSubmit}>
        {mode === 'register' && (
          <div className="grid grid-cols-2 gap-3">
            <label className="block">
              <FieldLabel>First name</FieldLabel>
              <input
                autoComplete="given-name"
                className={inputClass}
                onChange={(e) => setFirstName(e.target.value)}
                placeholder="John"
                required
                type="text"
                value={firstName}
              />
            </label>
            <label className="block">
              <FieldLabel>Last name</FieldLabel>
              <input
                autoComplete="family-name"
                className={inputClass}
                onChange={(e) => setLastName(e.target.value)}
                placeholder="Doe"
                required
                type="text"
                value={lastName}
              />
            </label>
          </div>
        )}

        <label className="block">
          <FieldLabel>Email</FieldLabel>
          <input
            autoComplete="email"
            className={inputClass}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="johndoe@email.com"
            required
            type="email"
            value={email}
          />
        </label>

        <label className="block">
          <FieldLabel>Password</FieldLabel>
          <input
            autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
            className={inputClass}
            minLength={8}
            onChange={(e) => setPassword(e.target.value)}
            placeholder={'••••••••'}
            required
            type="password"
            value={password}
          />
          {mode === 'register' && (
              <p className="mt-1.5 text-xs text-white/45">At least 8 characters, with a letter and a number.</p>
          )}
        </label>

        <ErrorMessage message={error} />

        <button className={primaryButtonClass} disabled={pending} type="submit">
          {pending ? 'Please wait...' : mode === 'login' ? 'Sign in' : 'Create account'}
        </button>
      </form>

      {mode === 'login' && (
        <Link
          className="mt-5 block text-center text-xs font-medium text-white/35 transition hover:text-white"
          href="/forgot-password"
        >
          Forgot your password?
        </Link>
      )}
    </AuthCard>
  )
}
