import Link from 'next/link'

export default function NotFound() {
  return (
    <main className="mx-auto flex min-h-screen max-w-2xl flex-col items-center justify-center px-8 py-16 text-center">
      <p className="mb-2 text-xs font-bold uppercase tracking-[0.2em] text-[#b7f24a]">404</p>
      <h1 className="text-3xl font-semibold tracking-tight">Page not found.</h1>
      <p className="mt-4 text-white/45">The page you're looking for doesn't exist or has been moved.</p>
      <Link className="mt-6 font-medium text-[#b7f24a] underline-offset-4 hover:underline" href="/">
        &larr; Back to home
      </Link>
    </main>
  )
}
