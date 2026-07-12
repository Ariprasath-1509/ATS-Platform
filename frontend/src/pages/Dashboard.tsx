import { useAuth } from 'react-oidc-context'
import { useQuery } from '@tanstack/react-query'
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { Briefcase, Calendar, FileCheck, Rocket, Users, type LucideIcon } from 'lucide-react'
import { getCostPerHire, getFunnel, getHireQuality } from '../api/client'
import type { FunnelStage, HireQualityBand } from '../api/types'
import { useMe } from '../api/useMe'
import { Card, CardContent, CardHeader, CardTitle } from '../components/ui/card'
import { StatCard } from '../components/ui/stat-card'
import { ModuleHeader } from '../components/ui/module-header'

const STAGE_ICONS: Record<string, LucideIcon> = {
  Sourced: Users,
  Applied: FileCheck,
  Interviewed: Calendar,
  Offered: Briefcase,
  Deployed: Rocket,
}

export function Dashboard() {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const { data: me } = useMe()

  const { data: stages, isLoading, error } = useQuery({
    queryKey: ['funnel'],
    queryFn: () => getFunnel(token),
    enabled: !!token,
  })

  const { data: hireQuality, isLoading: hireQualityLoading } = useQuery({
    queryKey: ['hireQuality'],
    queryFn: () => getHireQuality(token),
    enabled: !!token,
  })

  const { data: costPerHire, isLoading: costPerHireLoading } = useQuery({
    queryKey: ['costPerHire'],
    queryFn: () => getCostPerHire(token),
    enabled: !!token,
  })

  return (
    <div className="mx-auto max-w-5xl">
      <ModuleHeader
        title="Executive Dashboard"
        description={
          me ? `Welcome back, ${me.displayName}. Trailing 30 days across the ATS pipeline.` : 'Trailing 30 days across the ATS pipeline.'
        }
      />

      {isLoading && <p className="text-slate-500">Loading…</p>}
      {error && <p className="text-red-600">Failed to load funnel data.</p>}

      {stages && (
        <div className="mb-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
          {stages.map((s) => (
            <StatCard key={s.stage} label={s.stage} value={s.total} icon={STAGE_ICONS[s.stage]} sub="Trailing 30 days" />
          ))}
        </div>
      )}

      <div className="grid gap-6 lg:grid-cols-2">
        <Card className="lg:col-span-2">
          <CardHeader>
            <CardTitle>Hiring funnel</CardTitle>
          </CardHeader>
          <CardContent>{stages && <FunnelChart stages={stages} />}</CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Hire Quality Forecast</CardTitle>
            <p className="text-xs text-slate-500">Screened applications, bucketed by match score.</p>
          </CardHeader>
          <CardContent>
            {hireQualityLoading && <p className="text-slate-500">Loading…</p>}
            {hireQuality && <HireQualityBars bands={hireQuality} />}
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Cost per Hire</CardTitle>
            <p className="text-xs text-slate-500">Average fixed CTC across accepted offers.</p>
          </CardHeader>
          <CardContent>
            {costPerHireLoading && <p className="text-slate-500">Loading…</p>}
            {costPerHire && (
              <>
                <div className="text-3xl font-bold text-slate-900">
                  {costPerHire.sampleSize > 0 ? costPerHire.averageCtcFixed.toLocaleString() : '—'}
                </div>
                <div className="mt-1 text-sm text-slate-500">
                  {costPerHire.sampleSize} accepted offer{costPerHire.sampleSize === 1 ? '' : 's'}
                </div>
              </>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  )
}

function FunnelChart({ stages }: { stages: FunnelStage[] }) {
  return (
    <ResponsiveContainer width="100%" height={260}>
      <BarChart data={stages}>
        <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
        <XAxis dataKey="stage" tick={{ fontSize: 12 }} />
        <YAxis tick={{ fontSize: 12 }} allowDecimals={false} />
        <Tooltip />
        <Bar dataKey="total" fill="#4f46e5" radius={[4, 4, 0, 0]} />
      </BarChart>
    </ResponsiveContainer>
  )
}

function HireQualityBars({ bands }: { bands: HireQualityBand[] }) {
  const max = Math.max(...bands.map((b) => b.count), 1)
  const colors: Record<string, string> = { High: 'bg-emerald-500', Standard: 'bg-amber-500', Review: 'bg-red-500' }

  return (
    <div className="flex flex-col gap-3">
      {bands.map((b) => (
        <div key={b.band}>
          <div className="mb-1 flex items-baseline justify-between text-sm">
            <span className="font-medium text-slate-700">{b.band}</span>
            <span className="text-slate-500">{b.count}</span>
          </div>
          <div className="h-4 w-full overflow-hidden rounded bg-slate-100">
            <div
              className={`h-full rounded transition-all ${colors[b.band] ?? 'bg-indigo-500'}`}
              style={{ width: `${Math.max((b.count / max) * 100, b.count > 0 ? 4 : 0)}%` }}
            />
          </div>
        </div>
      ))}
    </div>
  )
}
