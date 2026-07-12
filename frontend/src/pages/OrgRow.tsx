import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  createOrgUser,
  deactivateOrgUser,
  deleteOrganization,
  getOrgUsers,
  updateOrganization,
  updateOrgUser,
} from '../api/client'
import { Card } from '../components/ui/card'
import type { AtsRole, AppUserResponse, OrganizationResponse, OrganizationStatus, PlanTier } from '../api/types'

const ATS_ROLE_OPTIONS: AtsRole[] = [
  'HR_ADMIN',
  'RECRUITER',
  'HIRING_MANAGER',
  'CHRO',
  'SALES_HEAD',
  'BU_HEAD',
  'BD_MANAGER',
  'BDE',
  'RC_MANAGER',
  'RC_LEAD',
  'MENTOR',
  'ASSOCIATE',
  'CLIENT',
  'SYS_ADMIN',
]

const PLAN_TIER_OPTIONS: PlanTier[] = ['STANDARD', 'PROFESSIONAL', 'ENTERPRISE']
const ORG_STATUS_OPTIONS: OrganizationStatus[] = ['ACTIVE', 'SUSPENDED']

export function OrgRow({ organization }: { organization: OrganizationResponse }) {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const queryClient = useQueryClient()

  const [expanded, setExpanded] = useState(false)
  const [showForm, setShowForm] = useState(false)
  const [email, setEmail] = useState('')
  const [displayName, setDisplayName] = useState('')
  const [role, setRole] = useState<AtsRole>('RECRUITER')
  const [temporaryPassword, setTemporaryPassword] = useState('')
  const [clientId, setClientId] = useState('')

  const [editingOrg, setEditingOrg] = useState(false)
  const [orgName, setOrgName] = useState(organization.name)
  const [orgPlanTier, setOrgPlanTier] = useState<PlanTier>(organization.planTier)
  const [orgStatus, setOrgStatus] = useState<OrganizationStatus>(organization.status)

  const [editingUserId, setEditingUserId] = useState<string | null>(null)
  const [editDisplayName, setEditDisplayName] = useState('')
  const [editRole, setEditRole] = useState<AtsRole>('RECRUITER')
  const [editClientId, setEditClientId] = useState('')

  const { data: users, isLoading } = useQuery({
    queryKey: ['org-users', organization.id],
    queryFn: () => getOrgUsers(token, organization.id),
    enabled: expanded && !!token,
  })

  const createUserMutation = useMutation({
    mutationFn: () =>
      createOrgUser(token, organization.id, { email, displayName, role, temporaryPassword, clientId: clientId || undefined }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['org-users', organization.id] })
      setEmail('')
      setDisplayName('')
      setRole('RECRUITER')
      setTemporaryPassword('')
      setClientId('')
      setShowForm(false)
    },
  })

  const updateOrgMutation = useMutation({
    mutationFn: () => updateOrganization(token, organization.id, { name: orgName, planTier: orgPlanTier, status: orgStatus }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['organizations'] })
      setEditingOrg(false)
    },
  })

  const deleteOrgMutation = useMutation({
    mutationFn: () => deleteOrganization(token, organization.id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['organizations'] })
    },
  })

  const updateUserMutation = useMutation({
    mutationFn: (id: string) =>
      updateOrgUser(token, organization.id, id, {
        displayName: editDisplayName,
        role: editRole,
        clientId: editRole === 'CLIENT' ? editClientId || undefined : undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['org-users', organization.id] })
      setEditingUserId(null)
    },
  })

  const toggleUserStatusMutation = useMutation({
    mutationFn: (user: AppUserResponse) =>
      user.status === 'ACTIVE'
        ? deactivateOrgUser(token, organization.id, user.id)
        : updateOrgUser(token, organization.id, user.id, { status: 'ACTIVE' }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['org-users', organization.id] })
    },
  })

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    createUserMutation.mutate()
  }

  function startEditOrg() {
    setOrgName(organization.name)
    setOrgPlanTier(organization.planTier)
    setOrgStatus(organization.status)
    setEditingOrg(true)
  }

  function handleOrgEditSubmit(e: FormEvent) {
    e.preventDefault()
    updateOrgMutation.mutate()
  }

  function handleDeleteOrg() {
    if (window.confirm(`Delete organization "${organization.name}"? This only succeeds if it has no provisioned users.`)) {
      deleteOrgMutation.mutate()
    }
  }

  function startEditUser(user: AppUserResponse) {
    setEditDisplayName(user.displayName)
    setEditRole(user.role)
    setEditClientId(user.clientId ?? '')
    setEditingUserId(user.id)
  }

  function handleUserEditSubmit(e: FormEvent, id: string) {
    e.preventDefault()
    updateUserMutation.mutate(id)
  }

  function handleToggleUserStatus(user: AppUserResponse) {
    if (user.status === 'ACTIVE' && !window.confirm(`Deactivate ${user.displayName}? They will be signed out and unable to log in.`)) {
      return
    }
    toggleUserStatusMutation.mutate(user)
  }

  return (
    <Card>
      <div className="flex w-full items-center justify-between p-4">
        <button onClick={() => setExpanded((x) => !x)} className="flex-1 text-left">
          <div className="font-medium text-slate-900">{organization.name}</div>
          <div className="text-sm text-slate-500">
            {organization.slug} · {organization.planTier} · {organization.status}
          </div>
        </button>
        <div className="flex shrink-0 items-center gap-3">
          <button onClick={startEditOrg} className="text-sm font-medium text-indigo-600 hover:text-indigo-700">
            Edit
          </button>
          <button
            onClick={handleDeleteOrg}
            disabled={deleteOrgMutation.isPending}
            className="text-sm font-medium text-red-600 hover:text-red-700 disabled:opacity-50"
          >
            Delete
          </button>
        </div>
      </div>

      {deleteOrgMutation.isError && (
        <p className="border-t border-slate-100 px-4 py-2 text-sm text-red-600">
          {(deleteOrgMutation.error as Error).message}
        </p>
      )}

      {editingOrg && (
        <form
          onSubmit={handleOrgEditSubmit}
          className="flex flex-col gap-2 border-t border-slate-100 bg-slate-50 p-4"
        >
          <input
            required
            placeholder="Organization name"
            value={orgName}
            onChange={(e) => setOrgName(e.target.value)}
            className="rounded-md border border-slate-300 px-2 py-1 text-sm"
          />
          <select
            value={orgPlanTier}
            onChange={(e) => setOrgPlanTier(e.target.value as PlanTier)}
            className="rounded-md border border-slate-300 px-2 py-1 text-sm"
          >
            {PLAN_TIER_OPTIONS.map((t) => (
              <option key={t} value={t}>
                {t}
              </option>
            ))}
          </select>
          <select
            value={orgStatus}
            onChange={(e) => setOrgStatus(e.target.value as OrganizationStatus)}
            className="rounded-md border border-slate-300 px-2 py-1 text-sm"
          >
            {ORG_STATUS_OPTIONS.map((s) => (
              <option key={s} value={s}>
                {s}
              </option>
            ))}
          </select>
          {updateOrgMutation.isError && (
            <span className="text-sm text-red-600">{(updateOrgMutation.error as Error).message}</span>
          )}
          <div className="flex gap-2">
            <button
              type="submit"
              disabled={updateOrgMutation.isPending}
              className="rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              Save
            </button>
            <button
              type="button"
              onClick={() => setEditingOrg(false)}
              className="rounded-md border border-slate-300 px-3 py-1 text-sm text-slate-600 hover:bg-slate-100"
            >
              Cancel
            </button>
          </div>
        </form>
      )}

      {expanded && (
        <div className="border-t border-slate-100 p-4">
          <div className="mb-2 flex items-center justify-between">
            <h3 className="text-xs font-semibold uppercase text-slate-400">Users</h3>
            <button
              onClick={() => setShowForm((s) => !s)}
              className="text-sm font-medium text-indigo-600 hover:text-indigo-700"
            >
              {showForm ? 'Cancel' : '+ New User'}
            </button>
          </div>

          {showForm && (
            <form onSubmit={handleSubmit} className="mb-3 flex flex-col gap-2 rounded-md border border-slate-200 p-3">
              <input
                required
                type="email"
                placeholder="Email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="rounded-md border border-slate-300 px-2 py-1 text-sm"
              />
              <input
                required
                placeholder="Display name"
                value={displayName}
                onChange={(e) => setDisplayName(e.target.value)}
                className="rounded-md border border-slate-300 px-2 py-1 text-sm"
              />
              <select
                value={role}
                onChange={(e) => setRole(e.target.value as AtsRole)}
                className="rounded-md border border-slate-300 px-2 py-1 text-sm"
              >
                {ATS_ROLE_OPTIONS.map((r) => (
                  <option key={r} value={r}>
                    {r}
                  </option>
                ))}
              </select>
              {role === 'CLIENT' && (
                <input
                  required
                  placeholder="Client ID (which Client this user represents)"
                  value={clientId}
                  onChange={(e) => setClientId(e.target.value)}
                  className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                />
              )}
              <input
                required
                minLength={8}
                placeholder="Temporary password (min 8 chars)"
                value={temporaryPassword}
                onChange={(e) => setTemporaryPassword(e.target.value)}
                className="rounded-md border border-slate-300 px-2 py-1 text-sm"
              />
              {createUserMutation.isError && (
                <span className="text-sm text-red-600">{(createUserMutation.error as Error).message}</span>
              )}
              <button
                type="submit"
                disabled={createUserMutation.isPending}
                className="self-start rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                Save
              </button>
            </form>
          )}

          {isLoading && <p className="text-sm text-slate-400">Loading…</p>}
          {users?.length === 0 && <p className="text-sm text-slate-400">No users provisioned yet.</p>}
          <div className="flex flex-col gap-2">
            {users?.map((u) =>
              editingUserId === u.id ? (
                <form
                  key={u.id}
                  onSubmit={(e) => handleUserEditSubmit(e, u.id)}
                  className="flex flex-col gap-2 rounded-md border border-indigo-200 bg-indigo-50/40 p-3"
                >
                  <input
                    required
                    placeholder="Display name"
                    value={editDisplayName}
                    onChange={(e) => setEditDisplayName(e.target.value)}
                    className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                  />
                  <select
                    value={editRole}
                    onChange={(e) => setEditRole(e.target.value as AtsRole)}
                    className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                  >
                    {ATS_ROLE_OPTIONS.map((r) => (
                      <option key={r} value={r}>
                        {r}
                      </option>
                    ))}
                  </select>
                  {editRole === 'CLIENT' && (
                    <input
                      required
                      placeholder="Client ID (which Client this user represents)"
                      value={editClientId}
                      onChange={(e) => setEditClientId(e.target.value)}
                      className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                    />
                  )}
                  {updateUserMutation.isError && (
                    <span className="text-sm text-red-600">{(updateUserMutation.error as Error).message}</span>
                  )}
                  <div className="flex gap-2">
                    <button
                      type="submit"
                      disabled={updateUserMutation.isPending}
                      className="rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                    >
                      Save
                    </button>
                    <button
                      type="button"
                      onClick={() => setEditingUserId(null)}
                      className="rounded-md border border-slate-300 px-3 py-1 text-sm text-slate-600 hover:bg-slate-100"
                    >
                      Cancel
                    </button>
                  </div>
                </form>
              ) : (
                <div key={u.id} className="flex items-center justify-between rounded-md border border-slate-200 p-2">
                  <div>
                    <div className="text-sm font-medium">{u.displayName}</div>
                    <div className="text-xs text-slate-400">{u.email}</div>
                  </div>
                  <div className="flex items-center gap-3">
                    <div className="text-right text-xs text-slate-500">
                      <div>{u.role}</div>
                      <div className={u.status === 'ACTIVE' ? 'text-slate-400' : 'font-medium text-red-500'}>{u.status}</div>
                    </div>
                    <button
                      onClick={() => startEditUser(u)}
                      className="text-xs font-medium text-indigo-600 hover:text-indigo-700"
                    >
                      Edit
                    </button>
                    <button
                      onClick={() => handleToggleUserStatus(u)}
                      disabled={toggleUserStatusMutation.isPending}
                      className="text-xs font-medium text-red-600 hover:text-red-700 disabled:opacity-50"
                    >
                      {u.status === 'ACTIVE' ? 'Deactivate' : 'Reactivate'}
                    </button>
                  </div>
                </div>
              )
            )}
          </div>
        </div>
      )}
    </Card>
  )
}
