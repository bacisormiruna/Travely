import Image from 'next/image'
import Link from 'next/link'
import { TravelyLogo } from '@/components/TravelyLogo'

export function AuthShell({ children }: { children: React.ReactNode }) {
  return (
    <main className="relative flex min-h-screen items-center justify-center overflow-hidden bg-[#090b0a] px-5 py-12">
      <Image
        alt="Alpine lake at dusk"
        className="object-cover opacity-25"
        fill
        priority
        src="/images/travely-hero.png"
      />
      <div className="absolute inset-0 bg-[radial-gradient(circle_at_70%_20%,rgba(124,196,43,0.12),transparent_35%),linear-gradient(to_bottom,rgba(9,11,10,0.2),#090b0a_90%)]" />
      <Link
        className="absolute left-6 top-6 z-10 flex items-center gap-2 text-sm font-semibold text-white sm:left-10 sm:top-8"
        href="/"
      >
        <TravelyLogo className="size-10" title="Travely" />
        Travely
      </Link>
      <div className="relative z-10 w-full max-w-md">{children}</div>
    </main>
  )
}

export function AuthCard({ children }: { children: React.ReactNode }) {
  return (
    <div className="w-full max-w-md rounded-[2rem] border border-white/10 bg-[#111413]/95 p-7 shadow-2xl shadow-black/40 backdrop-blur-xl sm:p-9">
      {children}
    </div>
  )
}

export const inputClass =
  'w-full rounded-xl border border-white/10 bg-white/[0.04] px-4 py-3.5 text-sm text-white outline-none transition placeholder:text-white/20 focus:border-[#b7f24a]/60'

export const primaryButtonClass =
  'mt-2 w-full rounded-xl bg-[#b7f24a] px-4 py-3.5 text-sm font-bold text-[#10120f] transition hover:bg-[#c8ff63] disabled:cursor-wait disabled:opacity-60'

export function FieldLabel({ children }: { children: React.ReactNode }) {
  return <span className="mb-2 block text-xs font-medium text-white/60">{children}</span>
}

export function ErrorMessage({ message }: { message: string | null }) {
  if (!message) return null
  return (
    <p className="rounded-xl border border-red-400/15 bg-red-400/8 px-4 py-3 text-sm text-red-200" role="alert">
      {message}
    </p>
  )
}

export function SuccessMessage({ message }: { message: string | null }) {
  if (!message) return null
  return (
    <p className="rounded-xl border border-[#b7f24a]/20 bg-[#b7f24a]/8 px-4 py-3 text-sm text-[#d9fb9c]" role="status">
      {message}
    </p>
  )
}

export function CardHeading({ eyebrow, title, text }: { eyebrow: string; title: string; text: string }) {
  return (
    <div className="mb-7">
      <p className="mb-2 text-xs font-bold uppercase tracking-[0.2em] text-[#b7f24a]">{eyebrow}</p>
      <h1 className="text-3xl font-semibold tracking-tight text-white">{title}</h1>
      <p className="mt-2 text-sm leading-6 text-white/45">{text}</p>
    </div>
  )
}
