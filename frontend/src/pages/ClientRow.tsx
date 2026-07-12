import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { getDemands, raiseDemand, updateClient } from '../api/client'
import { useMe } from '../api/useMe'
import { Card } from '../components/ui/card'
import type { ClientAccountStatus, ClientApprovalStatus, ClientResponse } from '../api/types'
import { DemandRow } from './DemandRow'

const CAN_RAISE_DEMAND = ['SYS_ADMIN', 'BD_MANAGER', 'BDE']
const CAN_EDIT_CLIENT = ['SYS_ADMIN', 'SALES_HEAD', 'BD_MANAGER']
const ACCOUNT_STATUS_OPTIONS: ClientAccountStatus[] = ['ACTIVE', 'SUSPENDED']
const APPROVAL_STATUS_OPTIONS: ClientApprovalStatus[] = ['PENDING', 'APPROVED', 'REJECTED']

export function ClientRow({ client }: { client: ClientResponse }) {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const me = auth.user?.profile.sub ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()
  const role = myProfile?.role

  const [expanded, setExpanded] = useState(false)
  const [showForm, setShowForm] = useState(false)
  const [demandCode, setDemandCode] = useState('')
  const [projectId, setProjectId] = useState('')

  const [editing, setEditing] = useState(false)
  const [name, setName] = useState(client.name)
  const [accountCode, setAccountCode] = useState(client.accountCode)
  const [accountStatus, setAccountStatus] = useState<ClientAccountStatus>(client.accountStatus)
  const [approvalStatus, setApprovalStatus] = useState<ClientApprovalStatus>(client.approvalStatus)
  const [billingModel, setBillingModel] = useState(client.billingModel ?? '')
  const [marginTargetPercent, setMarginTargetPercent] = useState(client.marginTargetPercent?.toString() ?? '')

  const { data: allDemands } = useQuery({
    queryKey: ['demands'],
    queryFn: () => getDemands(token),
    enabled: expanded && !!token,
  })
  const demands = allDemands?.filter((d) => d.clientId === client.id)

  const raiseMutation = useMutation({
    mutationFn: () => raiseDemand(token, { demandCode, clientId: client.id, projectId: projectId || undefined, raisedById: me }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['demands'] })
      setDemandCode('')
      setProjectId('')
      setShowForm(false)
    },
  })

  const updateMutation = useMutation({
    mutationFn: () =>
      updateClient(token, client.id, {
        name,
        accountCode,
        accountStatus,
        approvalStatus,
        billingModel: billingModel || undefined,
        marginTargetPercent: marginTargetPercent ? Number(marginTargetPercent) : undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['clients'] })
      setEditing(false)
    },
  })

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    raiseMutation.mutate()
  }

  function startEdit() {
    setName(client.name)
    setAccountCode(client.accountCode)
    setAccountStatus(client.accountStatus)
    setApprovalStatus(client.approvalStatus)
    setBillingModel(client.billingModel ?? '')
    setMarginTargetPercent(client.marginTargetPercent?.toString() ?? '')
    setEditing(true)
  }

  function handleEditSubmit(e: FormEvent) {
    e.preventDefault()
    updateMutation.mutate()
  }

  const canRaiseDemand = CAN_RAISE_DEMAND.includes(role ?? '')
  const canEditClient = CAN_EDIT_CLIENT.includes(role ?? '')

  return (
    <Card>
      <div className="flex w-full items-center justify-between p-4">
        <button onClick={() => setExpanded((x) => !x)} className="flex-1 text-left">
          <div className="font-medium text-slate-900">{client.name}</div>
          <div className="text-sm text-slate-500">
            {client.accountCode} · {client.accountStatus} · {client.approvalStatus}
          </div>
        </button>
        {canEditClient && (
          <button onClick={startEdit} className="shrink-0 text-sm font-medium text-indigo-600 hover:text-indigo-700">
            Edit
          </button>
        )}
      </div>

      {editing && (
        <form onSubmit={handleEditSubmit} className="flex flex-col gap-2 border-t border-slate-100 bg-slate-50 p-4">
          <input
            required
            placeholder="Client name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            className="rounded-md border border-slate-300 px-2 py-1 text-sm"
          />
          <input
            required
            placeholder="Account code"
            value={accountCode}
            onChange={(e) => setAccountCode(e.target.value)}
            className="rounded-md border border-slate-300 px-2 py-1 text-sm"
          />
          <div className="grid grid-cols-2 gap-2">
            <select
              value={accountStatus}
              onChange={(e) => setAccountStatus(e.target.value as ClientAccountStatus)}
              className="rounded-md border border-slate-300 px-2 py-1 text-sm"
            >
              {ACCOUNT_STATUS_OPTIONS.map((s) => (
                <option key={s} value={s}>
                  {s}
                </option>
              ))}
            </select>
            <select
              value={approvalStatus}
              onChange={(e) => setApprovalStatus(e.target.value as ClientApprovalStatus)}
              className="rounded-md border border-slate-300 px-2 py-1 text-sm"
            >
              {APPROVAL_STATUS_OPTIONS.map((s) => (
                <option key={s} value={s}>
                  {s}
                </option>
              ))}
            </select>
          </div>
          <input
            placeholder="Billing model"
            value={billingModel}
            onChange={(e) => setBillingModel(e.target.value)}
            className="rounded-md border border-slate-300 px-2 py-1 text-sm"
          />
          <input
            type="number"
            step="0.01"
            placeholder="Margin target %"
            value={marginTargetPercent}
            onChange={(e) => setMarginTargetPercent(e.target.value)}
            className="rounded-md border border-slate-300 px-2 py-1 text-sm"
          />
          {updateMutation.isError && (
            <span className="text-sm text-red-600">{(updateMutation.error as Error).message}</span>
          )}
          <div className="flex gap-2">
            <button
              type="submit"
              disabled={updateMutation.isPending}
              className="rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              Save
            </button>
            <button
              type="button"
              onClick={() => setEditing(false)}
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
            <h3 className="text-xs font-semibold uppercase text-slate-400">Client Demands</h3>
            {canRaiseDemand && (
              <button
                onClick={() => setShowForm((s) => !s)}
                className="text-sm font-medium text-indigo-600 hover:text-indigo-700"
              >
                {showForm ? 'Cancel' : '+ Raise Demand'}
              </button>
            )}
          </div>

          {showForm && (
            <form onSubmit={handleSubmit} className="mb-3 flex flex-col gap-2 rounded-md border border-slate-200 p-3">
              <input
                required
                placeholder="Demand code"
                value={demandCode}
                onChange={(e) => setDemandCode(e.target.value)}
                className="rounded-md border border-slate-300 px-2 py-1 text-sm"
              />
              <input
                placeholder="Project ID (optional)"
                value={projectId}
                onChange={(e) => setProjectId(e.target.value)}
                className="rounded-md border border-slate-300 px-2 py-1 text-sm"
              />
              {raiseMutation.isError && <span className="text-sm text-red-600">{(raiseMutation.error as Error).message}</span>}
              <button
                type="submit"
                disabled={raiseMutation.isPending}
                className="self-start rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                Save
              </button>
            </form>
          )}

          {demands?.length === 0 && <p className="text-sm text-slate-400">No demand raised yet.</p>}
          <div className="flex flex-col gap-2">
            {demands?.map((d) => (
              <DemandRow key={d.id} demand={d} />
            ))}
          </div>
        </div>
      )}
    </Card>
  )
}
