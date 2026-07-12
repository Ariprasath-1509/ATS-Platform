import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  createAllocation,
  createProject,
  getAllocations,
  getAssociates,
  getProjects,
  updateAllocation,
} from '../api/client'
import { useMe } from '../api/useMe'
import { Card, CardContent, CardHeader, CardTitle } from '../components/ui/card'
import { ModuleHeader } from '../components/ui/module-header'

const CAN_ACCESS = ['SYS_ADMIN', 'HR_ADMIN']

function short(id: string) {
  return id.slice(0, 8)
}

export function Dpa() {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const me = auth.user?.profile.sub ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()
  const canAccess = !!myProfile && CAN_ACCESS.includes(myProfile.role)

  const [showProjectForm, setShowProjectForm] = useState(false)
  const [projectCode, setProjectCode] = useState('')
  const [projectName, setProjectName] = useState('')
  const [clientId, setClientId] = useState('')
  const [skillsNeeded, setSkillsNeeded] = useState('')

  const [showAllocationForm, setShowAllocationForm] = useState(false)
  const [associateId, setAssociateId] = useState('')
  const [projectId, setProjectId] = useState('')
  const [billingRate, setBillingRate] = useState('')

  const [editingAllocationId, setEditingAllocationId] = useState<string | null>(null)
  const [editPercent, setEditPercent] = useState('')
  const [editNotes, setEditNotes] = useState('')

  const { data: associates, isLoading: associatesLoading } = useQuery({
    queryKey: ['associates'],
    queryFn: () => getAssociates(token),
    enabled: !!token && canAccess,
  })

  const { data: projects, isLoading: projectsLoading } = useQuery({
    queryKey: ['projects'],
    queryFn: () => getProjects(token),
    enabled: !!token && canAccess,
  })

  const { data: allocations, isLoading: allocationsLoading } = useQuery({
    queryKey: ['allocations'],
    queryFn: () => getAllocations(token),
    enabled: !!token && canAccess,
  })

  const projectMutation = useMutation({
    mutationFn: () => createProject(token, { code: projectCode, name: projectName, clientId, skillsNeeded: skillsNeeded || undefined }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['projects'] })
      setProjectCode('')
      setProjectName('')
      setClientId('')
      setSkillsNeeded('')
      setShowProjectForm(false)
    },
  })

  const allocationMutation = useMutation({
    mutationFn: () =>
      createAllocation(token, {
        associateId,
        projectId,
        approvedById: me,
        billingRate: billingRate ? parseFloat(billingRate) : undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['allocations'] })
      queryClient.invalidateQueries({ queryKey: ['associates'] })
      setAssociateId('')
      setProjectId('')
      setBillingRate('')
      setShowAllocationForm(false)
    },
  })

  const updateAllocationMutation = useMutation({
    mutationFn: (id: string) =>
      updateAllocation(token, id, {
        allocationPercent: editPercent ? parseFloat(editPercent) : undefined,
        notes: editNotes || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['allocations'] })
      setEditingAllocationId(null)
      setEditPercent('')
      setEditNotes('')
    },
  })

  function handleProjectSubmit(e: FormEvent) {
    e.preventDefault()
    projectMutation.mutate()
  }

  function handleAllocationSubmit(e: FormEvent) {
    e.preventDefault()
    allocationMutation.mutate()
  }

  const benchAssociates = associates?.filter((a) => a.status === 'ON_BENCH')

  if (!canAccess) {
    return (
      <div className="mx-auto max-w-3xl">
        <ModuleHeader title="Deployment & Allocation" description="Access is restricted to SYS_ADMIN and HR_ADMIN." />
      </div>
    )
  }

  return (
    <div className="mx-auto max-w-3xl">
      <ModuleHeader title="Deployment & Allocation" description="Bench management, projects, and staffing allocations." />

      <Card className="mb-8">
        <CardHeader>
          <CardTitle>Bench (On Bench Associates)</CardTitle>
        </CardHeader>
        <CardContent>
          {associatesLoading && <p className="text-sm text-slate-500">Loading…</p>}
          {benchAssociates?.length === 0 && <p className="text-sm text-slate-400">No associates on the bench.</p>}
          <div className="flex flex-col gap-2">
            {benchAssociates?.map((a) => (
              <div key={a.id} className="rounded-lg border border-slate-200 p-3 text-sm">
                <div className="flex items-center justify-between">
                  <span className="font-medium">Associate {short(a.id)}</span>
                  <span className="text-xs text-slate-500">{a.status}</span>
                </div>
                <div className="text-xs text-slate-400">
                  Candidate {short(a.candidateId)} · bench since {a.benchSince ? new Date(a.benchSince).toLocaleDateString() : '—'}
                </div>
              </div>
            ))}
          </div>
        </CardContent>
      </Card>

      <Card className="mb-8">
        <CardHeader className="flex items-center justify-between">
          <CardTitle>Projects</CardTitle>
          <button
            onClick={() => setShowProjectForm((s) => !s)}
            className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
          >
            {showProjectForm ? 'Cancel' : 'New Project'}
          </button>
        </CardHeader>
        <CardContent>
        {showProjectForm && (
          <form onSubmit={handleProjectSubmit} className="mb-3 flex flex-col gap-2 rounded-lg border border-slate-200 bg-white p-4">
            <input
              required
              placeholder="Project code (e.g. PROJ-2026-01)"
              value={projectCode}
              onChange={(e) => setProjectCode(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              placeholder="Project name"
              value={projectName}
              onChange={(e) => setProjectName(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              placeholder="Client ID"
              value={clientId}
              onChange={(e) => setClientId(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              placeholder="Skills needed (optional)"
              value={skillsNeeded}
              onChange={(e) => setSkillsNeeded(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            {projectMutation.isError && <p className="text-sm text-red-600">{(projectMutation.error as Error).message}</p>}
            <button
              type="submit"
              disabled={projectMutation.isPending}
              className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              {projectMutation.isPending ? 'Saving…' : 'Create Project'}
            </button>
          </form>
        )}

        {projectsLoading && <p className="text-sm text-slate-500">Loading…</p>}
        {projects?.length === 0 && <p className="text-sm text-slate-400">No projects yet.</p>}
        <div className="flex flex-col gap-2">
          {projects?.map((p) => (
            <div key={p.id} className="rounded-lg border border-slate-200 p-3 text-sm">
              <div className="flex items-center justify-between">
                <span className="font-medium">{p.name}</span>
                <span className="text-xs text-slate-500">{p.status}</span>
              </div>
              <div className="text-xs text-slate-400">
                {p.code} · Client {short(p.clientId)} {p.skillsNeeded && `· ${p.skillsNeeded}`}
              </div>
            </div>
          ))}
        </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader className="flex items-center justify-between">
          <CardTitle>Allocations</CardTitle>
          <button
            onClick={() => setShowAllocationForm((s) => !s)}
            className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
          >
            {showAllocationForm ? 'Cancel' : 'New Allocation'}
          </button>
        </CardHeader>
        <CardContent>
        {showAllocationForm && (
          <form onSubmit={handleAllocationSubmit} className="mb-3 flex flex-col gap-2 rounded-lg border border-slate-200 bg-white p-4">
            <input
              required
              placeholder="Associate ID"
              value={associateId}
              onChange={(e) => setAssociateId(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              placeholder="Project ID"
              value={projectId}
              onChange={(e) => setProjectId(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              type="number"
              placeholder="Billing rate (optional)"
              value={billingRate}
              onChange={(e) => setBillingRate(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            {allocationMutation.isError && <p className="text-sm text-red-600">{(allocationMutation.error as Error).message}</p>}
            <button
              type="submit"
              disabled={allocationMutation.isPending}
              className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              {allocationMutation.isPending ? 'Saving…' : 'Create Allocation'}
            </button>
          </form>
        )}

        {allocationsLoading && <p className="text-sm text-slate-500">Loading…</p>}
        {allocations?.length === 0 && <p className="text-sm text-slate-400">No allocations yet.</p>}
        <div className="flex flex-col gap-2">
          {allocations?.map((a) => (
            <div key={a.id} className="rounded-lg border border-slate-200 p-3 text-sm">
              <div className="flex items-center justify-between">
                <span className="font-medium">
                  Associate {short(a.associateId)} → Project {short(a.projectId)}
                </span>
                <span className="text-xs text-slate-500">{a.allocationPercent}%</span>
              </div>
              <div className="text-xs text-slate-400">
                {a.billable ? 'Billable' : 'Non-billable'} {a.billingRate != null && `· rate ${a.billingRate}`}
                {a.notes && ` · ${a.notes}`}
              </div>
              {editingAllocationId === a.id ? (
                <div className="mt-2 flex items-center gap-2">
                  <input
                    type="number"
                    placeholder="Allocation %"
                    value={editPercent}
                    onChange={(e) => setEditPercent(e.target.value)}
                    className="w-24 rounded-md border border-slate-300 px-2 py-1 text-xs"
                  />
                  <input
                    placeholder="Notes"
                    value={editNotes}
                    onChange={(e) => setEditNotes(e.target.value)}
                    className="flex-1 rounded-md border border-slate-300 px-2 py-1 text-xs"
                  />
                  <button
                    onClick={() => updateAllocationMutation.mutate(a.id)}
                    disabled={updateAllocationMutation.isPending}
                    className="rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                  >
                    Save
                  </button>
                </div>
              ) : (
                <button
                  onClick={() => {
                    setEditingAllocationId(a.id)
                    setEditPercent(String(a.allocationPercent))
                    setEditNotes(a.notes ?? '')
                  }}
                  className="mt-1 text-xs font-medium text-indigo-600 hover:text-indigo-700"
                >
                  Edit
                </button>
              )}
            </div>
          ))}
        </div>
        </CardContent>
      </Card>
    </div>
  )
}
