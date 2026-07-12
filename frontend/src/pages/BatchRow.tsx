import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { assignResource, getBatchResources, updateBatchStatus } from '../api/client'
import { useMe } from '../api/useMe'
import { Card } from '../components/ui/card'
import type { BatchResponse, HtdBatchStatus } from '../api/types'
import { BatchOps } from './BatchOps'
import { ResourceRow } from './ResourceRow'

const CAN_MANAGE_BATCH = ['SYS_ADMIN', 'RC_MANAGER']
const CAN_ASSIGN = ['SYS_ADMIN', 'RC_MANAGER', 'MENTOR']
const BATCH_STATUS_OPTIONS: HtdBatchStatus[] = ['FORMING', 'IN_TRAINING', 'COMPLETED', 'CANCELLED']

export function BatchRow({ batch }: { batch: BatchResponse }) {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()
  const role = myProfile?.role

  const [expanded, setExpanded] = useState(false)
  const [status, setStatus] = useState<HtdBatchStatus>(batch.status)
  const [showAssignForm, setShowAssignForm] = useState(false)
  const [candidateId, setCandidateId] = useState('')
  const [showOps, setShowOps] = useState(false)

  const { data: resources } = useQuery({
    queryKey: ['batchResources', batch.id],
    queryFn: () => getBatchResources(token, batch.id),
    enabled: expanded && !!token,
  })

  const statusMutation = useMutation({
    mutationFn: () => updateBatchStatus(token, batch.id, status),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['batches'] }),
  })

  const assignMutation = useMutation({
    mutationFn: () => assignResource(token, batch.id, candidateId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['batchResources', batch.id] })
      setCandidateId('')
      setShowAssignForm(false)
    },
  })

  function handleAssign(e: FormEvent) {
    e.preventDefault()
    assignMutation.mutate()
  }

  const canManageBatch = CAN_MANAGE_BATCH.includes(role ?? '')
  const canAssign = CAN_ASSIGN.includes(role ?? '')

  return (
    <Card>
      <button onClick={() => setExpanded((x) => !x)} className="flex w-full items-center justify-between p-4 text-left">
        <div>
          <div className="font-medium text-slate-900">{batch.batchCode}</div>
          <div className="text-sm text-slate-500">Starts {batch.startDate ?? '—'}</div>
        </div>
        <span className="text-xs font-medium text-slate-500">{batch.status}</span>
      </button>

      {expanded && (
        <div className="border-t border-slate-100 p-4">
          {canManageBatch && (
            <div className="mb-4 flex items-center gap-2">
              <select
                value={status}
                onChange={(e) => setStatus(e.target.value as HtdBatchStatus)}
                className="rounded-md border border-slate-300 px-2 py-1 text-sm"
              >
                {BATCH_STATUS_OPTIONS.map((s) => (
                  <option key={s} value={s}>
                    {s}
                  </option>
                ))}
              </select>
              <button
                onClick={() => statusMutation.mutate()}
                disabled={statusMutation.isPending || status === batch.status}
                className="rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                Update Status
              </button>
              {statusMutation.isError && <span className="text-sm text-red-600">{(statusMutation.error as Error).message}</span>}
            </div>
          )}

          <div className="mb-4">
            <button
              onClick={() => setShowOps((s) => !s)}
              className="mb-2 text-sm font-medium text-indigo-600 hover:text-indigo-700"
            >
              {showOps ? 'Hide Team & Retros ▴' : 'Team & Retros ▾'}
            </button>
            {showOps && <BatchOps batchId={batch.id} />}
          </div>

          <div className="mb-2 flex items-center justify-between">
            <h3 className="text-xs font-semibold uppercase text-slate-400">Batch Resources</h3>
            {canAssign && (
              <button
                onClick={() => setShowAssignForm((s) => !s)}
                className="text-sm font-medium text-indigo-600 hover:text-indigo-700"
              >
                {showAssignForm ? 'Cancel' : '+ Assign Candidate'}
              </button>
            )}
          </div>

          {showAssignForm && (
            <form onSubmit={handleAssign} className="mb-3 flex items-center gap-2 rounded-md border border-slate-200 p-3">
              <input
                required
                placeholder="Candidate ID"
                value={candidateId}
                onChange={(e) => setCandidateId(e.target.value)}
                className="flex-1 rounded-md border border-slate-300 px-2 py-1 text-sm"
              />
              <button
                type="submit"
                disabled={assignMutation.isPending}
                className="rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                Save
              </button>
              {assignMutation.isError && <span className="text-sm text-red-600">{(assignMutation.error as Error).message}</span>}
            </form>
          )}

          {resources?.length === 0 && <p className="text-sm text-slate-400">No candidates assigned yet.</p>}
          <div className="flex flex-col gap-2">
            {resources?.map((r) => (
              <ResourceRow key={r.id} resource={r} />
            ))}
          </div>
        </div>
      )}
    </Card>
  )
}
