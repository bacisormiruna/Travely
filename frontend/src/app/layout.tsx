import type { Metadata } from 'next'
import '@fontsource-variable/manrope'
import { AuthProvider } from '@/lib/auth'
import './styles.css'

export const metadata: Metadata = {
  title: 'Travely — Discover. Save. Travel.',
  description: 'Discover destinations, save your favorite places and plan your trips.',
  icons: { icon: '/favicon.svg' },
}

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body className="min-h-screen bg-[#090b0a] text-white antialiased">
        <AuthProvider>{children}</AuthProvider>
      </body>
    </html>
  )
}
