import { type ReactNode } from 'react'

export function ModuleHeader({
  title,
  description,
  actions,
}: {
  title: string
  description: string
  actions?: ReactNode
}) {
  return (
    <div className="mb-6 flex flex-wrap items-start justify-between gap-4">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">{title}</h1>
        <p className="mt-1 max-w-2xl text-slate-500">{description}</p>
      </div>
      {actions}
    </div>
  )
}
