import { ApiError } from './api'

export type ErrorContext = 'login' | 'register' | 'mfa' | 'forgot' | 'reset'

const FIELD_MESSAGES: Record<string, string> = {
  email: 'Please enter a valid email address.',
  password: 'Your password must have at least 8 characters.',
  newPassword: 'Your password must have at least 8 characters.',
  firstName: 'Please enter your first name.',
  lastName: 'Please enter your last name.',
  code: 'Please enter the code from your authenticator app.',
}

export function errorMessage(error: unknown, context: ErrorContext): string {
  if (!(error instanceof ApiError)) {
    return "We can't reach the server. Check that the backend is running."
  }

  if (error.status === 429) {
    return `Too many attempts. Please try again in ${formatWait(error.retryAfterSeconds)}.`
  }

  if (error.status === 400 && error.fieldErrors) {
    const field = Object.keys(error.fieldErrors)[0]
    if (field && FIELD_MESSAGES[field]) return FIELD_MESSAGES[field]
  }

  switch (context) {
    case 'login':
      if (error.status === 401) return 'Incorrect email or password.'
      break
    case 'register':
      if (error.status === 409) return 'An account with this email already exists.'
      break
    case 'mfa':
      if (error.status === 400) return 'Invalid code. Check your app and try again.'
      if (error.status === 401) return 'Your verification session has expired. Please sign in again.'
      break
    case 'reset':
      if (error.status === 400) return 'This reset link is invalid or has expired.'
      break
  }

  return 'Something went wrong. Please try again.'
}

function formatWait(seconds?: number): string {
  if (!seconds || seconds < 60) return `${seconds ?? 60} seconds`
  const minutes = Math.ceil(seconds / 60)
  return minutes === 1 ? '1 minute' : `${minutes} minutes`
}

export function passwordProblem(password: string): string | null {
  if (password.length < 8 || password.length > 72 || !/[A-Za-z]/.test(password) || !/\d/.test(password)) {
    return 'Password must be 8-72 characters long and contain at least one letter and one number.'
  }
  return null
}