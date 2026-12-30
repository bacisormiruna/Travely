const API_URL = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080'

export type Role = 'ADMIN' | 'TOURIST'

export type User = {
  id: number
  email: string
  firstName: string
  lastName: string
  role: Role
}

export type AuthResponse = {
  accessToken: string
  tokenType: string
  expiresIn: number
  user: User
}

export type LoginResponse =
  | { mfaRequired: true; mfaToken: string }
  | ({ mfaRequired: false } & AuthResponse)

export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
    readonly retryAfterSeconds?: number,
    readonly fieldErrors?: Record<string, string>,
  ) {
    super(message)
    this.name = 'ApiError'
  }
}

let accessToken: string | null = null

export function setAccessToken(token: string | null) {
  accessToken = token
}

let onSessionExpired: (() => void) | null = null

export function setSessionExpiredHandler(handler: (() => void) | null) {
  onSessionExpired = handler
}

let refreshInFlight: Promise<AuthResponse | null> | null = null

export function refreshSession(): Promise<AuthResponse | null> {
  if (!refreshInFlight) {
    refreshInFlight = fetch(`${API_URL}/api/auth/refresh`, {
      method: 'POST',
      credentials: 'include',
    })
      .then(async (response) => {
        if (!response.ok) {
          accessToken = null
          onSessionExpired?.()
          return null
        }
        const data = (await response.json()) as AuthResponse
        accessToken = data.accessToken
        return data
      })
      .catch(() => null)
      .finally(() => {
        refreshInFlight = null
      })
  }
  return refreshInFlight
}

type RequestOptions = {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  body?: unknown
  auth?: boolean
}

export async function apiFetch<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const { method = 'GET', body, auth = false } = options

  const send = () =>
    fetch(`${API_URL}${path}`, {
      method,
      credentials: 'include',
      headers: {
        ...(body !== undefined ? { 'Content-Type': 'application/json' } : {}),
        ...(auth && accessToken ? { Authorization: `Bearer ${accessToken}` } : {}),
      },
      body: body !== undefined ? JSON.stringify(body) : undefined,
    })

  let response = await send()

  if (response.status === 401 && auth && accessToken) {
    const refreshed = await refreshSession()
    if (refreshed) {
      response = await send()
    }
  }

  if (!response.ok) {
    throw await toApiError(response)
  }

  const text = await response.text()
  return (text ? JSON.parse(text) : undefined) as T
}

async function toApiError(response: Response): Promise<ApiError> {
  let detail = response.statusText
  let retryAfterSeconds: number | undefined
  let fieldErrors: Record<string, string> | undefined

  try {
    const problem = await response.json()
    detail = problem.detail ?? detail
    retryAfterSeconds = problem.retryAfterSeconds
    fieldErrors = problem.errors
  } catch {
  }

  if (retryAfterSeconds === undefined) {
    const header = response.headers.get('Retry-After')
    if (header) retryAfterSeconds = Number(header)
  }

  return new ApiError(response.status, detail, retryAfterSeconds, fieldErrors)
}
