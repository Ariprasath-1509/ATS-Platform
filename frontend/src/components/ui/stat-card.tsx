import { type LucideIcon } from 'lucide-react'
import { Card, CardContent } from './card'
import { cn } from '../../lib/utils'

export function StatCard({
  label,
  value,
  sub,
  icon: Icon,
  trend,
}: {
  label: string
  value: string | number
  sub?: string
  icon?: LucideIcon
  trend?: 'up' | 'down' | 'neutral'
}) {
  return (
    <Card>
      <CardContent className="flex items-start justify-between gap-3">
        <div>
          <p className="text-sm text-slate-500">{label}</p>
          <p className="mt-1 text-2xl font-bold text-slate-900">{value}</p>
          {sub && (
            <p
              className={cn(
                'mt-1 text-xs',
                trend === 'up' && 'text-emerald-600',
                trend === 'down' && 'text-red-600',
                !trend && 'text-slate-500',
              )}
            >
              {sub}
            </p>
          )}
        </div>
        {Icon && (
          <div className="rounded-lg bg-indigo-50 p-2.5 text-indigo-600">
            <Icon className="h-5 w-5" />
          </div>
        )}
      </CardContent>
    </Card>
  )
}
