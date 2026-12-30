# Travely – frontend

Next.js + React + TypeScript + Tailwind CSS. The design was generated with Figma Make; data and authentication come from the Travely backend (Spring microservices) through `api-gateway`.

## Run

Requires Node.js 20+ and the backend running (Docker, `auth-service`, `api-gateway`).

```bash
npm install
npm run dev
```

The app runs on **http://localhost:5173** (the origin allowed by the gateway's CORS config).

To use another API address, create `.env.local` (see `.env.example`):

```
NEXT_PUBLIC_API_URL=http://localhost:8080
```

## Pages

| Route | Purpose |
|---|---|
| `/login` | sign in, create account, 2FA step (app code or recovery code) |
| `/forgot-password` | request a password reset email |
| `/reset-password?token=...` | page opened from the reset email |
| `/` | home page (temporary: greeting + sign out) |

## How authentication works

- `src/lib/api.ts`: API client. The access token is kept **in memory only**; the refresh token is the `HttpOnly` cookie sent automatically (`credentials: 'include'`). On 401 it performs **a single** refresh, then retries the request.
- `src/lib/auth.tsx`: `AuthProvider` + `useAuth()`. Restores the session from the cookie on page load.
- `src/lib/errors.ts`: maps API errors (401, 409, 429, ...) to user-friendly messages.
