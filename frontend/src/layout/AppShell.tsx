import { type ReactNode } from 'react'
import { NavLink } from 'react-router-dom'
import { useAuth } from 'react-oidc-context'
import {
  LayoutDashboard,
  Search,
  Briefcase,
  Users,
  Calendar,
  FileCheck,
  Layers,
  Target,
  Rocket,
  BarChart3,
  Settings,
  LogOut,
  type LucideIcon,
} from 'lucide-react'
import { useMe } from '../api/useMe'
import { NotificationsBell } from './NotificationsBell'
import { cn } from '../lib/utils'
import { PRODUCT_INITIAL, PRODUCT_NAME, PRODUCT_TAGLINE } from '../lib/brand'

type ModuleCode = 'DRM' | 'STA' | 'ISW' | 'OBO' | 'DPA' | 'PKG' | 'HTD'

/** Full class strings so Tailwind includes every gradient at build time. */
const MODULE_GRADIENTS: Record<ModuleCode, string> = {
  DRM: 'bg-gradient-to-br from-violet-600 to-indigo-600',
  STA: 'bg-gradient-to-br from-blue-600 to-cyan-600',
  ISW: 'bg-gradient-to-br from-emerald-600 to-teal-600',
  OBO: 'bg-gradient-to-br from-amber-600 to-orange-600',
  DPA: 'bg-gradient-to-br from-rose-600 to-pink-600',
  PKG: 'bg-gradient-to-br from-fuchsia-600 to-purple-600',
  HTD: 'bg-gradient-to-br from-teal-600 to-cyan-600',
}

const TOP_LINKS: { to: string; label: string; icon: LucideIcon; end?: boolean }[] = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard, end: true },
]

const LIFECYCLE_MODULES: { to: string; label: string; code: ModuleCode; icon: LucideIcon }[] = [
  { to: '/candidates/search', label: 'Candidate Search', code: 'STA', icon: Search },
  { to: '/clients', label: 'Clients & Demand', code: 'DRM', icon: Briefcase },
  { to: '/candidates', label: 'Candidates', code: 'STA', icon: Users },
  { to: '/pipeline', label: 'Pipeline & Interviews', code: 'ISW', icon: Calendar },
  { to: '/offers', label: 'Offers & BGV', code: 'OBO', icon: FileCheck },
  { to: '/dpa', label: 'Deployment & Allocation', code: 'DPA', icon: Layers },
  { to: '/pkg', label: 'Performance & Growth', code: 'PKG', icon: Target },
]

const SETTINGS_LINKS: { to: string; label: string; icon: LucideIcon }[] = [
  { to: '/reports', label: 'Reports', icon: BarChart3 },
  { to: '/admin', label: 'Admin', icon: Settings },
]

function plainLinkClass(isActive: boolean) {
  return cn(
    'mb-1 flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition-colors',
    isActive ? 'bg-indigo-50 text-indigo-700' : 'text-slate-600 hover:bg-slate-50',
  )
}

function SectionLabel({ children }: { children: ReactNode }) {
  return <p className="mb-2 mt-5 px-3 text-xs font-semibold uppercase tracking-wider text-slate-400">{children}</p>
}

export function AppShell({ children }: { children: ReactNode }) {
  const auth = useAuth()
  const { data: me } = useMe()

  return (
    <div className="flex h-screen bg-slate-50">
      <aside className="flex w-72 shrink-0 flex-col border-r border-slate-200 bg-white">
        <div className="border-b border-slate-100 px-5 py-5">
          <div className="flex items-center gap-2">
            <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-gradient-to-br from-indigo-600 to-violet-600 text-sm font-bold text-white">
              {PRODUCT_INITIAL}
            </div>
            <div>
              <p className="text-sm font-bold text-slate-900">{PRODUCT_NAME}</p>
              <p className="text-xs text-slate-500">{PRODUCT_TAGLINE}</p>
            </div>
          </div>
        </div>

        <nav className="flex-1 overflow-y-auto px-3 py-4">
          {TOP_LINKS.map((item) => (
            <NavLink key={item.to} to={item.to} end={item.end} className={({ isActive }) => plainLinkClass(isActive)}>
              <item.icon className="h-4 w-4 shrink-0" />
              <span>{item.label}</span>
            </NavLink>
          ))}

          <SectionLabel>Talent lifecycle</SectionLabel>
          {LIFECYCLE_MODULES.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) =>
                cn(
                  'mb-0.5 flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm transition-colors',
                  isActive ? 'bg-indigo-50 text-indigo-800' : 'text-slate-600 hover:bg-slate-50',
                )
              }
            >
              {({ isActive }) => (
                <>
                  <span className={cn('flex h-8 w-8 shrink-0 items-center justify-center rounded-lg text-white', MODULE_GRADIENTS[item.code])}>
                    <item.icon className="h-4 w-4" />
                  </span>
                  <span className="min-w-0 flex-1 leading-snug">
                    <span className={cn('block font-medium', isActive && 'text-indigo-800')}>{item.label}</span>
                    <span className="block text-[11px] text-slate-400">{item.code} module</span>
                  </span>
                </>
              )}
            </NavLink>
          ))}

          <SectionLabel>HTD operations</SectionLabel>
          <NavLink
            to="/htd"
            className={({ isActive }) =>
              cn(
                'mb-0.5 flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm transition-colors',
                isActive ? 'bg-teal-50 text-teal-800' : 'text-slate-600 hover:bg-slate-50',
              )
            }
          >
            {({ isActive }) => (
              <>
                <span className={cn('flex h-8 w-8 shrink-0 items-center justify-center rounded-lg text-white', MODULE_GRADIENTS.HTD)}>
                  <Rocket className="h-4 w-4" />
                </span>
                <span className="min-w-0 flex-1 leading-snug">
                  <span className={cn('block font-medium', isActive && 'text-teal-800')}>Hire-Train-Deploy</span>
                  <span className="block text-[11px] text-slate-400">Internal talent pipeline</span>
                </span>
              </>
            )}
          </NavLink>

          <SectionLabel>Settings</SectionLabel>
          {SETTINGS_LINKS.map((item) => (
            <NavLink key={item.to} to={item.to} className={({ isActive }) => plainLinkClass(isActive)}>
              <item.icon className="h-4 w-4 shrink-0" />
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>

        <div className="border-t border-slate-100 p-4">
          <NotificationsBell />
          {me && (
            <div className="mb-3 mt-3 rounded-lg bg-slate-50 px-3 py-2">
              <p className="truncate text-sm font-medium text-slate-900">{me.displayName}</p>
              <p className="truncate text-xs text-slate-500">{me.role}</p>
            </div>
          )}
          <button
            onClick={() => auth.signoutRedirect()}
            className="flex w-full items-center gap-2 rounded-lg px-3 py-2 text-sm text-slate-600 hover:bg-slate-100"
          >
            <LogOut className="h-4 w-4" />
            Sign out
          </button>
        </div>
      </aside>

      <main className="flex-1 overflow-y-auto">
        <div className="p-8">{children}</div>
      </main>
    </div>
  )
}
