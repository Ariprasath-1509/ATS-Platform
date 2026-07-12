import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createOrganization, getOrganizations } from '../api/client'
import type { PlanTier } from '../api/types'
import { ModuleHeader } from '../components/ui/module-header'
import { OrgRow } from './OrgRow'

const PLAN_TIER_OPTIONS: PlanTier[] = ['STANDARD', 'PROFESSIONAL', 'ENTERPRISE']

// SYS_ADMIN accounts have no home org (see infra/keycloak fixtures), so they have
// no AppUser row and GET /api/identity/me 404s for them — read the realm role
// straight off the access token instead, the same source @PreAuthorize checks server-side.
function hasSysAdminRole(accessToken: string): boolean {
  try {
    const payload = accessToken.split('.')[1]
    const json = atob(payload.replace(/-/g, '+').replace(/_/g, '/'))
    const roles: string[] = JSON.parse(json).realm_access?.roles ?? []
    return roles.includes('SYS_ADMIN')
  } catch {
    return false
  }
}

export function Admin() {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const queryClient = useQueryClient()
  const isSysAdmin = !!token && hasSysAdminRole(token)

  const [showForm, setShowForm] = useState(false)
  const [name, setName] = useState('')
  const [slug, setSlug] = useState('')
  const [planTier, setPlanTier] = useState<PlanTier>('STANDARD')

  const { data: organizations, isLoading, error } = useQuery({
    queryKey: ['organizations'],
    queryFn: () => getOrganizations(token),
    enabled: !!token && isSysAdmin,
  })

  const createMutation = useMutation({
    mutationFn: () => createOrganization(token, { name, slug, planTier }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['organizations'] })
      setName('')
      setSlug('')
      setPlanTier('STANDARD')
      setShowForm(false)
    },
  })

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    createMutation.mutate()
  }

  if (!isSysAdmin) {
    return (
      <div className="mx-auto max-w-3xl">
        <ModuleHeader title="Admin" description="Admin access is restricted to SYS_ADMIN." />
      </div>
    )
  }

  return (
    <div className="mx-auto max-w-3xl">
      <ModuleHeader
        title="Admin"
        description="Manage organizations and provision users into them."
        actions={
          isSysAdmin && (
            <button
              onClick={() => setShowForm((s) => !s)}
              className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
            >
              {showForm ? 'Cancel' : 'New Organization'}
            </button>
          )
        }
      />

      {showForm && (
        <form onSubmit={handleSubmit} className="mb-6 flex flex-col gap-3 rounded-lg border border-slate-200 bg-white p-4">
          <input
            required
            placeholder="Organization name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          <input
            required
            placeholder="Slug (lowercase, hyphenated)"
            pattern="^[a-z0-9-]{2,100}$"
            value={slug}
            onChange={(e) => setSlug(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          <select
            value={planTier}
            onChange={(e) => setPlanTier(e.target.value as PlanTier)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          >
            {PLAN_TIER_OPTIONS.map((t) => (
              <option key={t} value={t}>
                {t}
              </option>
            ))}
          </select>
          {createMutation.isError && <p className="text-sm text-red-600">{(createMutation.error as Error).message}</p>}
          <button
            type="submit"
            disabled={createMutation.isPending}
            className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
          >
            {createMutation.isPending ? 'Saving…' : 'Create Organization'}
          </button>
        </form>
      )}

      {isLoading && <p className="text-slate-500">Loading…</p>}
      {error && <p className="text-red-600">Failed to load organizations.</p>}
      {organizations?.length === 0 && <p className="text-slate-500">No organizations yet.</p>}

      <div className="flex flex-col gap-2">
        {organizations?.map((org) => (
          <OrgRow key={org.id} organization={org} />
        ))}
      </div>
    </div>
  )
}
