import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  assignTeam,
  cancelDemand,
  createRequisition,
  deleteRequisition,
  getRequisitions,
  updateRequisition,
  updateRequisitionStatus,
} from '../api/client'
import { useMe } from '../api/useMe'
import type { ClientDemandResponse, RequisitionResponse, RequisitionStatus } from '../api/types'

const CAN_ASSIGN_TEAM = ['SYS_ADMIN', 'RC_MANAGER']
const CAN_CANCEL_DEMAND = ['SYS_ADMIN', 'BD_MANAGER', 'RC_MANAGER']
const CAN_CREATE_REQ = ['SYS_ADMIN', 'RC_MANAGER', 'HIRING_MANAGER']
const CAN_UPDATE_REQ_STATUS = ['SYS_ADMIN', 'RC_MANAGER']
const CAN_EDIT_REQ = ['SYS_ADMIN', 'RC_MANAGER', 'HIRING_MANAGER']
const CAN_DELETE_REQ = ['SYS_ADMIN', 'RC_MANAGER']

const REQ_STATUS_OPTIONS: RequisitionStatus[] = ['DRAFT', 'OPEN', 'CLOSED']

function short(id: string) {
  return id.slice(0, 8)
}

export function DemandRow({ demand }: { demand: ClientDemandResponse }) {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const me = auth.user?.profile.sub ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()
  const role = myProfile?.role

  const [expanded, setExpanded] = useState(false)
  const [showAssignForm, setShowAssignForm] = useState(false)
  const [rcManagerId, setRcManagerId] = useState(me)
  const [rcLeadId, setRcLeadId] = useState('')
  const [showReqForm, setShowReqForm] = useState(false)
  const [costCenterId, setCostCenterId] = useState('')
  const [roleTaxonomyId, setRoleTaxonomyId] = useState('')
  const [hiringManagerId, setHiringManagerId] = useState('')
  const [jdText, setJdText] = useState('')
  const [editingReqId, setEditingReqId] = useState<string | null>(null)
  const [editHiringManagerId, setEditHiringManagerId] = useState('')
  const [editJdText, setEditJdText] = useState('')
  const [editCostCenterId, setEditCostCenterId] = useState('')
  const [editRoleTaxonomyId, setEditRoleTaxonomyId] = useState('')

  const { data: allRequisitions } = useQuery({
    queryKey: ['requisitions'],
    queryFn: () => getRequisitions(token),
    enabled: expanded && !!token,
  })
  const requisitions = allRequisitions?.filter((r) => r.clientDemandId === demand.id)

  const assignMutation = useMutation({
    mutationFn: () => assignTeam(token, demand.id, { rcManagerId, rcLeadId: rcLeadId || undefined }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['demands'] })
      setShowAssignForm(false)
    },
  })

  const cancelMutation = useMutation({
    mutationFn: () => cancelDemand(token, demand.id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['demands'] }),
  })

  const createReqMutation = useMutation({
    mutationFn: () =>
      createRequisition(token, {
        clientDemandId: demand.id,
        costCenterId: costCenterId || undefined,
        roleTaxonomyId: roleTaxonomyId || undefined,
        hiringManagerId: hiringManagerId || undefined,
        createdById: me,
        jdText: jdText || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['requisitions'] })
      setCostCenterId('')
      setRoleTaxonomyId('')
      setHiringManagerId('')
      setJdText('')
      setShowReqForm(false)
    },
  })

  const reqStatusMutation = useMutation({
    mutationFn: ({ reqId, status }: { reqId: string; status: RequisitionStatus }) => updateRequisitionStatus(token, reqId, status),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['requisitions'] }),
  })

  const updateReqMutation = useMutation({
    mutationFn: (reqId: string) =>
      updateRequisition(token, reqId, {
        hiringManagerId: editHiringManagerId || undefined,
        jdText: editJdText || undefined,
        costCenterId: editCostCenterId || undefined,
        roleTaxonomyId: editRoleTaxonomyId || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['requisitions'] })
      setEditingReqId(null)
    },
  })

  const deleteReqMutation = useMutation({
    mutationFn: (reqId: string) => deleteRequisition(token, reqId),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['requisitions'] }),
  })

  function handleAssign(e: FormEvent) {
    e.preventDefault()
    assignMutation.mutate()
  }

  function handleCreateReq(e: FormEvent) {
    e.preventDefault()
    createReqMutation.mutate()
  }

  function startEditReq(r: RequisitionResponse) {
    setEditHiringManagerId(r.hiringManagerId ?? '')
    setEditJdText(r.jdText ?? '')
    setEditCostCenterId(r.costCenterId ?? '')
    setEditRoleTaxonomyId(r.roleTaxonomyId ?? '')
    setEditingReqId(r.id)
  }

  function handleUpdateReqSubmit(e: FormEvent, reqId: string) {
    e.preventDefault()
    updateReqMutation.mutate(reqId)
  }

  function handleDeleteReq(reqId: string) {
    if (window.confirm('Delete this requisition? Only DRAFT requisitions can be deleted.')) {
      deleteReqMutation.mutate(reqId)
    }
  }

  const canAssignTeam = CAN_ASSIGN_TEAM.includes(role ?? '')
  const canCancelDemand = CAN_CANCEL_DEMAND.includes(role ?? '')
  const canCreateReq = CAN_CREATE_REQ.includes(role ?? '')
  const canUpdateReqStatus = CAN_UPDATE_REQ_STATUS.includes(role ?? '')
  const canEditReq = CAN_EDIT_REQ.includes(role ?? '')
  const canDeleteReq = CAN_DELETE_REQ.includes(role ?? '')

  return (
    <div className="rounded-md border border-slate-200">
      <button onClick={() => setExpanded((x) => !x)} className="flex w-full items-center justify-between p-3 text-left text-sm">
        <div>
          <span className="font-medium">{demand.demandCode}</span>
          <span className="ml-2 text-xs text-slate-400">{demand.atsStage}</span>
        </div>
        <span className="text-xs font-medium text-slate-500">{demand.status}</span>
      </button>

      {expanded && (
        <div className="border-t border-slate-100 p-3 text-sm">
          {demand.status !== 'CANCELLED' && (canAssignTeam || canCancelDemand) && (
            <div className="mb-3 flex items-center gap-2">
              {canAssignTeam && (
                <button
                  onClick={() => setShowAssignForm((s) => !s)}
                  className="rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700"
                >
                  {showAssignForm ? 'Cancel Form' : 'Assign Team'}
                </button>
              )}
              {canCancelDemand && (
                <button
                  onClick={() => cancelMutation.mutate()}
                  disabled={cancelMutation.isPending}
                  className="rounded-md border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50 disabled:opacity-50"
                >
                  Cancel Demand
                </button>
              )}
              {cancelMutation.isError && <span className="text-xs text-red-600">{(cancelMutation.error as Error).message}</span>}
            </div>
          )}

          {showAssignForm && (
            <form onSubmit={handleAssign} className="mb-3 flex flex-col gap-2 rounded-md border border-slate-200 p-2">
              <input
                required
                placeholder="RC Manager ID"
                value={rcManagerId}
                onChange={(e) => setRcManagerId(e.target.value)}
                className="rounded-md border border-slate-300 px-2 py-1 text-xs"
              />
              <input
                placeholder="RC Lead ID (optional)"
                value={rcLeadId}
                onChange={(e) => setRcLeadId(e.target.value)}
                className="rounded-md border border-slate-300 px-2 py-1 text-xs"
              />
              {assignMutation.isError && <span className="text-xs text-red-600">{(assignMutation.error as Error).message}</span>}
              <button
                type="submit"
                disabled={assignMutation.isPending}
                className="self-start rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                Save
              </button>
            </form>
          )}

          <div className="mb-1 flex items-center justify-between">
            <h4 className="text-xs font-semibold uppercase text-slate-400">Requisitions</h4>
            {canCreateReq && (
              <button
                onClick={() => setShowReqForm((s) => !s)}
                className="text-xs font-medium text-indigo-600 hover:text-indigo-700"
              >
                {showReqForm ? 'Cancel' : '+ Create Requisition'}
              </button>
            )}
          </div>

          {showReqForm && (
            <form onSubmit={handleCreateReq} className="mb-2 flex flex-col gap-2 rounded-md border border-slate-200 p-2">
              <div className="grid grid-cols-2 gap-2">
                <input
                  placeholder="Cost Center ID (optional)"
                  value={costCenterId}
                  onChange={(e) => setCostCenterId(e.target.value)}
                  className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                />
                <input
                  placeholder="Role Taxonomy ID (optional)"
                  value={roleTaxonomyId}
                  onChange={(e) => setRoleTaxonomyId(e.target.value)}
                  className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                />
                <input
                  placeholder="Hiring Manager ID (optional)"
                  value={hiringManagerId}
                  onChange={(e) => setHiringManagerId(e.target.value)}
                  className="col-span-2 rounded-md border border-slate-300 px-2 py-1 text-xs"
                />
              </div>
              <textarea
                placeholder="Job description"
                value={jdText}
                onChange={(e) => setJdText(e.target.value)}
                rows={2}
                className="rounded-md border border-slate-300 px-2 py-1 text-xs"
              />
              {createReqMutation.isError && (
                <span className="text-xs text-red-600">{(createReqMutation.error as Error).message}</span>
              )}
              <button
                type="submit"
                disabled={createReqMutation.isPending}
                className="self-start rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                Save
              </button>
            </form>
          )}

          {requisitions?.length === 0 && <p className="text-xs text-slate-400">No requisitions yet.</p>}
          <div className="flex flex-col gap-2">
            {requisitions?.map((r) =>
              editingReqId === r.id ? (
                <form
                  key={r.id}
                  onSubmit={(e) => handleUpdateReqSubmit(e, r.id)}
                  className="flex flex-col gap-2 rounded-md border border-indigo-200 bg-indigo-50/40 p-2"
                >
                  <div className="grid grid-cols-2 gap-2">
                    <input
                      placeholder="Cost Center ID"
                      value={editCostCenterId}
                      onChange={(e) => setEditCostCenterId(e.target.value)}
                      className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                    />
                    <input
                      placeholder="Role Taxonomy ID"
                      value={editRoleTaxonomyId}
                      onChange={(e) => setEditRoleTaxonomyId(e.target.value)}
                      className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                    />
                    <input
                      placeholder="Hiring Manager ID"
                      value={editHiringManagerId}
                      onChange={(e) => setEditHiringManagerId(e.target.value)}
                      className="col-span-2 rounded-md border border-slate-300 px-2 py-1 text-xs"
                    />
                  </div>
                  <textarea
                    placeholder="Job description"
                    value={editJdText}
                    onChange={(e) => setEditJdText(e.target.value)}
                    rows={2}
                    className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                  />
                  {updateReqMutation.isError && (
                    <span className="text-xs text-red-600">{(updateReqMutation.error as Error).message}</span>
                  )}
                  <div className="flex gap-2">
                    <button
                      type="submit"
                      disabled={updateReqMutation.isPending}
                      className="rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                    >
                      Save
                    </button>
                    <button
                      type="button"
                      onClick={() => setEditingReqId(null)}
                      className="rounded-md border border-slate-300 px-2 py-1 text-xs text-slate-600 hover:bg-slate-100"
                    >
                      Cancel
                    </button>
                  </div>
                </form>
              ) : (
                <div key={r.id} className="flex items-center justify-between rounded-md border border-slate-200 p-2">
                  <div>
                    <div className="text-xs font-medium">Req {short(r.id)}</div>
                    {r.jdText && <div className="text-xs text-slate-400">{r.jdText}</div>}
                  </div>
                  <div className="flex items-center gap-2">
                    {canUpdateReqStatus ? (
                      <select
                        value={r.status}
                        onChange={(e) => reqStatusMutation.mutate({ reqId: r.id, status: e.target.value as RequisitionStatus })}
                        className="rounded-md border border-slate-300 px-1 py-0.5 text-xs"
                      >
                        {REQ_STATUS_OPTIONS.map((s) => (
                          <option key={s} value={s}>
                            {s}
                          </option>
                        ))}
                      </select>
                    ) : (
                      <span className="text-xs text-slate-400">{r.status}</span>
                    )}
                    {canEditReq && (
                      <button
                        onClick={() => startEditReq(r)}
                        className="text-xs font-medium text-indigo-600 hover:text-indigo-700"
                      >
                        Edit
                      </button>
                    )}
                    {canDeleteReq && r.status === 'DRAFT' && (
                      <button
                        onClick={() => handleDeleteReq(r.id)}
                        disabled={deleteReqMutation.isPending}
                        className="text-xs font-medium text-red-600 hover:text-red-700 disabled:opacity-50"
                      >
                        Delete
                      </button>
                    )}
                  </div>
                </div>
              )
            )}
          </div>
          {deleteReqMutation.isError && (
            <p className="mt-2 text-xs text-red-600">{(deleteReqMutation.error as Error).message}</p>
          )}
        </div>
      )}
    </div>
  )
}
