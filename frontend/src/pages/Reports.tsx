import { useState } from 'react'
import { useAuth } from 'react-oidc-context'
import { downloadCsv } from '../api/client'
import { useMe } from '../api/useMe'
import { Card, CardContent, CardHeader, CardTitle } from '../components/ui/card'
import { ModuleHeader } from '../components/ui/module-header'

const CAN_ACCESS = ['SYS_ADMIN', 'HR_ADMIN', 'CHRO']

function today() {
  return new Date().toISOString().slice(0, 10)
}

function ReportCard({
  title,
  description,
  showDateRange,
  onDownload,
}: {
  title: string
  description: string
  showDateRange: boolean
  onDownload: (from: string, to: string) => Promise<void>
}) {
  const [from, setFrom] = useState('')
  const [to, setTo] = useState('')
  const [isDownloading, setIsDownloading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  return (
    <Card>
      <CardHeader>
        <CardTitle className="text-sm">{title}</CardTitle>
        <p className="mt-0.5 text-xs text-slate-500">{description}</p>
      </CardHeader>
      <CardContent>
      {showDateRange && (
        <div className="mb-3 flex items-center gap-2">
          <input
            type="date"
            value={from}
            max={to || undefined}
            onChange={(e) => setFrom(e.target.value)}
            className="rounded-md border border-slate-300 px-2 py-1.5 text-xs focus:border-indigo-500 focus:outline-none"
          />
          <span className="text-xs text-slate-400">to</span>
          <input
            type="date"
            value={to}
            min={from || undefined}
            onChange={(e) => setTo(e.target.value)}
            className="rounded-md border border-slate-300 px-2 py-1.5 text-xs focus:border-indigo-500 focus:outline-none"
          />
        </div>
      )}
      {error && <p className="mb-2 text-xs text-red-600">{error}</p>}
      <button
        disabled={isDownloading}
        onClick={async () => {
          setError(null)
          setIsDownloading(true)
          try {
            await onDownload(from, to)
          } catch (e) {
            setError((e as Error).message)
          } finally {
            setIsDownloading(false)
          }
        }}
        className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
      >
        {isDownloading ? 'Downloading…' : 'Download CSV'}
      </button>
      </CardContent>
    </Card>
  )
}

export function Reports() {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const { data: myProfile } = useMe()
  const canAccess = !!myProfile && CAN_ACCESS.includes(myProfile.role)

  if (!canAccess) {
    return (
      <div className="mx-auto max-w-3xl">
        <ModuleHeader title="Reports" description="Access is restricted to SYS_ADMIN, HR_ADMIN, and CHRO." />
      </div>
    )
  }

  return (
    <div className="mx-auto max-w-3xl">
      <ModuleHeader title="Reports" description="Download CSV exports of offers, interviews, and requirement status." />

      <div className="flex flex-col gap-4">
        <ReportCard
          title="Offers"
          description="All offers, optionally filtered by created date."
          showDateRange
          onDownload={(from, to) => {
            const params = new URLSearchParams({ format: 'csv' })
            if (from) params.set('from', from)
            if (to) params.set('to', to)
            return downloadCsv(token, `/api/offer/reports/offers?${params}`, `meridian-offers-report-${today()}.csv`)
          }}
        />
        <ReportCard
          title="Interviews"
          description="All interviews, optionally filtered by created date."
          showDateRange
          onDownload={(from, to) => {
            const params = new URLSearchParams({ format: 'csv' })
            if (from) params.set('from', from)
            if (to) params.set('to', to)
            return downloadCsv(token, `/api/pipeline/reports/interviews?${params}`, `meridian-interviews-report-${today()}.csv`)
          }}
        />
        <ReportCard
          title="Requirement Status"
          description="Client demand counts grouped by status."
          showDateRange={false}
          onDownload={() =>
            downloadCsv(token, '/api/demand/reports/requirement-status?format=csv', `meridian-requirement-status-report-${today()}.csv`)
          }
        />
      </div>
    </div>
  )
}
