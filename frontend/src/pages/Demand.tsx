import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  createClient,
  getApplications,
  getClients,
  getDemands,
  getProfileSharesByDemand,
  raiseDemand,
  recordClientFeedback,
  updateShareStatus,
} from '../api/client'
import { useMe } from '../api/useMe'
import { ModuleHeader } from '../components/ui/module-header'
import { ClientRow } from './ClientRow'
import { DemandRow } from './DemandRow'
import type { ClientDemandResponse, ClientReviewStatus } from '../api/types'

const CAN_CREATE_ROLES = ['SYS_ADMIN', 'SALES_HEAD', 'BD_MANAGER']

export function Demand() {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const me = auth.user?.profile.sub ?? ''
  const { data: myProfile } = useMe()

  if (myProfile?.role === 'CLIENT') {
    return <ClientSelfServiceView token={token} me={me} />
  }

  return <StaffDemandView token={token} myRole={myProfile?.role} />
}

function StaffDemandView({ token, myRole }: { token: string; myRole: string | undefined }) {
  const queryClient = useQueryClient()

  const [showForm, setShowForm] = useState(false)
  const [name, setName] = useState('')
  const [accountCode, setAccountCode] = useState('')
  const [billingModel, setBillingModel] = useState('')
  const [marginTargetPercent, setMarginTargetPercent] = useState('')

  const { data: clients, isLoading, error } = useQuery({
    queryKey: ['clients'],
    queryFn: () => getClients(token),
    enabled: !!token,
  })

  const createMutation = useMutation({
    mutationFn: () =>
      createClient(token, {
        name,
        accountCode,
        billingModel: billingModel || undefined,
        marginTargetPercent: marginTargetPercent ? parseFloat(marginTargetPercent) : undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['clients'] })
      setName('')
      setAccountCode('')
      setBillingModel('')
      setMarginTargetPercent('')
      setShowForm(false)
    },
  })

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    createMutation.mutate()
  }

  const canCreate = !!myRole && CAN_CREATE_ROLES.includes(myRole)

  return (
    <div className="mx-auto max-w-3xl">
      <ModuleHeader
        title="Clients & Demand"
        description="Click a client to manage demand and requisitions raised against them."
        actions={
          canCreate && (
            <button
              onClick={() => setShowForm((s) => !s)}
              className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
            >
              {showForm ? 'Cancel' : 'New Client'}
            </button>
          )
        }
      />

      {showForm && (
        <form onSubmit={handleSubmit} className="mb-6 flex flex-col gap-3 rounded-lg border border-slate-200 bg-white p-4">
          <input
            required
            placeholder="Client name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          <input
            required
            placeholder="Account code"
            value={accountCode}
            onChange={(e) => setAccountCode(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          <input
            placeholder="Billing model (optional)"
            value={billingModel}
            onChange={(e) => setBillingModel(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          <input
            type="number"
            placeholder="Margin target % (optional)"
            value={marginTargetPercent}
            onChange={(e) => setMarginTargetPercent(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          {createMutation.isError && <p className="text-sm text-red-600">{(createMutation.error as Error).message}</p>}
          <button
            type="submit"
            disabled={createMutation.isPending}
            className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
          >
            {createMutation.isPending ? 'Saving…' : 'Create Client'}
          </button>
        </form>
      )}

      {isLoading && <p className="text-slate-500">Loading…</p>}
      {error && <p className="text-red-600">Failed to load clients.</p>}
      {clients?.length === 0 && <p className="text-slate-500">No clients yet.</p>}

      <div className="flex flex-col gap-2">
        {clients?.map((c) => (
          <ClientRow key={c.id} client={c} />
        ))}
      </div>
    </div>
  )
}

/**
 * CLIENT-role self-service view: RLS on client-demand-service restricts
 * getClients/getDemands to exactly this caller's own client, so no
 * client-side filtering is needed here beyond what the backend already scopes.
 */
function ClientSelfServiceView({ token, me }: { token: string; me: string }) {
  const queryClient = useQueryClient()

  const [showForm, setShowForm] = useState(false)
  const [demandCode, setDemandCode] = useState('')
  const [projectId, setProjectId] = useState('')

  const { data: clients } = useQuery({
    queryKey: ['clients'],
    queryFn: () => getClients(token),
    enabled: !!token,
  })
  const myClient = clients?.[0]

  const { data: demands, isLoading, error } = useQuery({
    queryKey: ['demands'],
    queryFn: () => getDemands(token),
    enabled: !!token,
  })

  const { data: applications } = useQuery({
    queryKey: ['applications'],
    queryFn: () => getApplications(token),
    enabled: !!token,
  })
  const sharedApplications = applications?.filter((a) => a.clientReviewStatus != null) ?? []

  const raiseMutation = useMutation({
    mutationFn: () => raiseDemand(token, { demandCode, projectId: projectId || undefined, raisedById: me }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['demands'] })
      setDemandCode('')
      setProjectId('')
      setShowForm(false)
    },
  })

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    raiseMutation.mutate()
  }

  return (
    <div className="mx-auto max-w-3xl">
      <ModuleHeader
        title={myClient?.name ?? 'Your Demand Tracker'}
        description={myClient ? `Account ${myClient.accountCode} · ${myClient.accountStatus}` : 'Raise and track demand with Meridian.'}
      />

      <div className="mb-6 flex items-center justify-between">
        <h2 className="text-lg font-semibold text-slate-900">Your Demands</h2>
        <button
          onClick={() => setShowForm((s) => !s)}
          className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
        >
          {showForm ? 'Cancel' : 'Raise Demand'}
        </button>
      </div>

      {showForm && (
        <form onSubmit={handleSubmit} className="mb-6 flex flex-col gap-3 rounded-lg border border-slate-200 bg-white p-4">
          <input
            required
            placeholder="Demand code"
            value={demandCode}
            onChange={(e) => setDemandCode(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          <input
            placeholder="Project ID (optional)"
            value={projectId}
            onChange={(e) => setProjectId(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          {raiseMutation.isError && <p className="text-sm text-red-600">{(raiseMutation.error as Error).message}</p>}
          <button
            type="submit"
            disabled={raiseMutation.isPending}
            className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
          >
            {raiseMutation.isPending ? 'Raising…' : 'Raise Demand'}
          </button>
        </form>
      )}

      {isLoading && <p className="text-slate-500">Loading…</p>}
      {error && <p className="text-red-600">Failed to load demands.</p>}
      {demands?.length === 0 && <p className="text-slate-500">No demand raised yet.</p>}

      <div className="flex flex-col gap-3">
        {demands?.map((d) => (
          <ClientDemandCard key={d.id} token={token} demand={d} />
        ))}
      </div>

      <h2 className="mb-3 mt-8 text-lg font-semibold text-slate-900">Shared Candidate Profiles</h2>
      {sharedApplications.length === 0 && <p className="text-slate-500">No candidate profiles shared with you yet.</p>}
      <div className="flex flex-col gap-2">
        {sharedApplications.map((a) => (
          <ClientApplicationRow key={a.id} token={token} me={me} applicationId={a.id} candidateId={a.candidateId}
            clientReviewStatus={a.clientReviewStatus} clientFeedbackNotes={a.clientFeedbackNotes} />
        ))}
      </div>
    </div>
  )
}

function ClientApplicationRow({
  token,
  me,
  applicationId,
  candidateId,
  clientReviewStatus,
  clientFeedbackNotes,
}: {
  token: string
  me: string
  applicationId: string
  candidateId: string
  clientReviewStatus: ClientReviewStatus | null
  clientFeedbackNotes: string | null
}) {
  const queryClient = useQueryClient()

  const feedbackMutation = useMutation({
    mutationFn: (outcome: ClientReviewStatus) => recordClientFeedback(token, applicationId, outcome, '', me),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['applications'] }),
  })

  return (
    <div className="rounded-md border border-slate-200 bg-white p-3 text-sm">
      <div className="flex items-center justify-between">
        <span className="text-slate-600">Candidate {candidateId.slice(0, 8)}</span>
        {clientReviewStatus === 'SHARED' ? (
          <div className="flex gap-2">
            <button
              onClick={() => feedbackMutation.mutate('SELECTED')}
              disabled={feedbackMutation.isPending}
              className="rounded-md bg-emerald-600 px-2 py-1 text-xs font-medium text-white hover:bg-emerald-700 disabled:opacity-50"
            >
              Select
            </button>
            <button
              onClick={() => feedbackMutation.mutate('HELD')}
              disabled={feedbackMutation.isPending}
              className="rounded-md border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50 disabled:opacity-50"
            >
              Hold
            </button>
            <button
              onClick={() => feedbackMutation.mutate('REJECTED')}
              disabled={feedbackMutation.isPending}
              className="rounded-md border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50 disabled:opacity-50"
            >
              Reject
            </button>
          </div>
        ) : (
          <span className="text-xs font-medium text-slate-500">{clientReviewStatus}</span>
        )}
      </div>
      {feedbackMutation.isError && <p className="mt-1 text-xs text-red-600">{(feedbackMutation.error as Error).message}</p>}
      {clientFeedbackNotes && <p className="mt-1 text-xs text-slate-500">Notes: {clientFeedbackNotes}</p>}
    </div>
  )
}

function ClientDemandCard({ token, demand }: { token: string; demand: ClientDemandResponse }) {
  const queryClient = useQueryClient()

  const { data: shares } = useQuery({
    queryKey: ['profileShares', 'byDemand', demand.id],
    queryFn: () => getProfileSharesByDemand(token, demand.id),
    enabled: !!token,
  })

  const decisionMutation = useMutation({
    mutationFn: ({ shareId, status }: { shareId: string; status: 'CLIENT_INTERESTED' | 'CLIENT_REJECTED' }) =>
      updateShareStatus(token, shareId, status),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['profileShares', 'byDemand', demand.id] }),
  })

  return (
    <div className="rounded-md border border-slate-200 p-3 text-sm">
      <div className="flex items-center justify-between">
        <span className="font-medium">{demand.demandCode}</span>
        <span className="text-xs font-medium text-slate-500">{demand.status}</span>
      </div>

      {shares && shares.length > 0 && (
        <div className="mt-2 border-t border-slate-100 pt-2">
          <h4 className="mb-1 text-xs font-semibold uppercase text-slate-400">Shared Profiles</h4>
          <div className="flex flex-col gap-2">
            {shares.map((s) => (
              <div key={s.id} className="flex items-center justify-between rounded-md border border-slate-200 p-2">
                <span className="text-xs text-slate-600">Profile {s.rfdResourceId.slice(0, 8)}</span>
                {s.status === 'SHARED' ? (
                  <div className="flex gap-2">
                    <button
                      onClick={() => decisionMutation.mutate({ shareId: s.id, status: 'CLIENT_INTERESTED' })}
                      disabled={decisionMutation.isPending}
                      className="rounded-md bg-emerald-600 px-2 py-1 text-xs font-medium text-white hover:bg-emerald-700 disabled:opacity-50"
                    >
                      Interested
                    </button>
                    <button
                      onClick={() => decisionMutation.mutate({ shareId: s.id, status: 'CLIENT_REJECTED' })}
                      disabled={decisionMutation.isPending}
                      className="rounded-md border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50 disabled:opacity-50"
                    >
                      Not Interested
                    </button>
                  </div>
                ) : (
                  <span className="text-xs font-medium text-slate-500">{s.status}</span>
                )}
              </div>
            ))}
          </div>
          {decisionMutation.isError && (
            <p className="mt-1 text-xs text-red-600">{(decisionMutation.error as Error).message}</p>
          )}
        </div>
      )}
    </div>
  )
}
