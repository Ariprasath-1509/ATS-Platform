import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  acceptOffer,
  createOnboardingTask,
  declineOffer,
  deleteOffer,
  deleteOnboardingTask,
  getBgvCaseByOffer,
  getOnboardingTasks,
  updateCheckStatus,
  updateOffer,
  updateOnboardingTask,
  updateTaskStatus,
} from '../api/client'
import { useMe } from '../api/useMe'
import { Card } from '../components/ui/card'
import type { BgvCheckStatus, OfferResponse, OnboardingTaskStatus, TaskResponse } from '../api/types'

const CAN_OFFER_ACTIONS = ['SYS_ADMIN', 'RC_MANAGER', 'HIRING_MANAGER']
const CAN_DELETE_OFFER = ['SYS_ADMIN', 'RC_MANAGER']
const CAN_UPDATE_CHECK = ['SYS_ADMIN', 'HR_ADMIN']
const CAN_MANAGE_ONBOARDING = ['SYS_ADMIN', 'HR_ADMIN', 'RC_MANAGER']

const CHECK_STATUS_OPTIONS: BgvCheckStatus[] = ['PENDING', 'CLEAR', 'FLAGGED']
const TASK_STATUS_OPTIONS: OnboardingTaskStatus[] = ['PENDING', 'IN_PROGRESS', 'DONE']

function short(id: string) {
  return id.slice(0, 8)
}

export function OfferRow({ offer }: { offer: OfferResponse }) {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const me = auth.user?.profile.sub ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()
  const role = myProfile?.role

  const [expanded, setExpanded] = useState(false)
  const [showTaskForm, setShowTaskForm] = useState(false)
  const [taskType, setTaskType] = useState('')
  const [ownerId, setOwnerId] = useState(me)
  const [approverId, setApproverId] = useState('')
  const [editingOffer, setEditingOffer] = useState(false)
  const [ctcFixed, setCtcFixed] = useState(offer.ctcFixed.toString())
  const [ctcVariable, setCtcVariable] = useState(offer.ctcVariable?.toString() ?? '')
  const [bandMin, setBandMin] = useState(offer.bandMin.toString())
  const [bandMax, setBandMax] = useState(offer.bandMax.toString())
  const [offerApproverId, setOfferApproverId] = useState('')
  const [editingTaskId, setEditingTaskId] = useState<string | null>(null)
  const [editTaskType, setEditTaskType] = useState('')
  const [editOwnerId, setEditOwnerId] = useState('')
  const [editApproverId, setEditApproverId] = useState('')

  const { data: bgvCase } = useQuery({
    queryKey: ['bgvCase', offer.id],
    queryFn: () => getBgvCaseByOffer(token, offer.id),
    enabled: expanded && !!token,
  })

  const { data: tasks } = useQuery({
    queryKey: ['onboardingTasks', offer.id],
    queryFn: () => getOnboardingTasks(token, offer.id),
    enabled: expanded && !!token,
  })

  const acceptMutation = useMutation({
    mutationFn: () => acceptOffer(token, offer.id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['offers'] })
      queryClient.invalidateQueries({ queryKey: ['bgvCase', offer.id] })
    },
  })

  const declineMutation = useMutation({
    mutationFn: () => declineOffer(token, offer.id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['offers'] }),
  })

  const checkMutation = useMutation({
    mutationFn: ({ checkId, status }: { checkId: string; status: BgvCheckStatus }) => updateCheckStatus(token, checkId, status),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['bgvCase', offer.id] }),
  })

  const createTaskMutation = useMutation({
    mutationFn: () =>
      createOnboardingTask(token, { offerId: offer.id, taskType, ownerId, approverId: approverId || undefined }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['onboardingTasks', offer.id] })
      setTaskType('')
      setShowTaskForm(false)
    },
  })

  const taskStatusMutation = useMutation({
    mutationFn: ({ taskId, status }: { taskId: string; status: OnboardingTaskStatus }) => updateTaskStatus(token, taskId, status),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['onboardingTasks', offer.id] }),
  })

  const updateOfferMutation = useMutation({
    mutationFn: () =>
      updateOffer(token, offer.id, {
        ctcFixed: ctcFixed ? Number(ctcFixed) : undefined,
        ctcVariable: ctcVariable ? Number(ctcVariable) : undefined,
        bandMin: bandMin ? Number(bandMin) : undefined,
        bandMax: bandMax ? Number(bandMax) : undefined,
        approverId: offerApproverId || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['offers'] })
      setEditingOffer(false)
    },
  })

  const deleteOfferMutation = useMutation({
    mutationFn: () => deleteOffer(token, offer.id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['offers'] }),
  })

  const updateTaskMutation = useMutation({
    mutationFn: (taskId: string) =>
      updateOnboardingTask(token, taskId, {
        taskType: editTaskType || undefined,
        ownerId: editOwnerId || undefined,
        approverId: editApproverId || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['onboardingTasks', offer.id] })
      setEditingTaskId(null)
    },
  })

  const deleteTaskMutation = useMutation({
    mutationFn: (taskId: string) => deleteOnboardingTask(token, taskId),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['onboardingTasks', offer.id] }),
  })

  function handleCreateTask(e: FormEvent) {
    e.preventDefault()
    createTaskMutation.mutate()
  }

  function handleUpdateOfferSubmit(e: FormEvent) {
    e.preventDefault()
    updateOfferMutation.mutate()
  }

  function handleDeleteOffer() {
    if (window.confirm('Delete this offer? This cannot be undone.')) {
      deleteOfferMutation.mutate()
    }
  }

  function startEditTask(t: TaskResponse) {
    setEditTaskType(t.taskType)
    setEditOwnerId(t.ownerId)
    setEditApproverId(t.approverId ?? '')
    setEditingTaskId(t.id)
  }

  function handleUpdateTaskSubmit(e: FormEvent, taskId: string) {
    e.preventDefault()
    updateTaskMutation.mutate(taskId)
  }

  function handleDeleteTask(taskId: string) {
    if (window.confirm('Delete this onboarding task?')) {
      deleteTaskMutation.mutate(taskId)
    }
  }

  const canOfferActions = CAN_OFFER_ACTIONS.includes(role ?? '')
  const canUpdateCheck = CAN_UPDATE_CHECK.includes(role ?? '')
  const canManageOnboarding = CAN_MANAGE_ONBOARDING.includes(role ?? '')
  const isDraft = offer.status === 'DRAFT'
  const canEditOffer = canOfferActions && isDraft
  const canDeleteOffer = CAN_DELETE_OFFER.includes(role ?? '') && isDraft

  function startEditOffer() {
    setCtcFixed(offer.ctcFixed.toString())
    setCtcVariable(offer.ctcVariable?.toString() ?? '')
    setBandMin(offer.bandMin.toString())
    setBandMax(offer.bandMax.toString())
    setOfferApproverId('')
    setEditingOffer(true)
  }

  return (
    <Card>
      <div className="flex w-full items-center justify-between p-4">
        <button onClick={() => setExpanded((x) => !x)} className="flex-1 text-left">
          <div className="font-medium text-slate-900">
            Candidate {short(offer.candidateId)} — CTC {offer.ctcFixed.toLocaleString()}
            {offer.bandBreach && (
              <span className="ml-2 rounded-full bg-red-100 px-2 py-0.5 text-xs font-medium text-red-700">Band breach</span>
            )}
          </div>
          <div className="text-sm text-slate-500">Compa-ratio {offer.compaRatio}</div>
        </button>
        <div className="flex shrink-0 items-center gap-3">
          <span className="text-xs font-medium text-slate-500">{offer.status}</span>
          {canEditOffer && (
            <button onClick={startEditOffer} className="text-xs font-medium text-indigo-600 hover:text-indigo-700">
              Edit
            </button>
          )}
          {canDeleteOffer && (
            <button
              onClick={handleDeleteOffer}
              disabled={deleteOfferMutation.isPending}
              className="text-xs font-medium text-red-600 hover:text-red-700 disabled:opacity-50"
            >
              Delete
            </button>
          )}
        </div>
      </div>
      {deleteOfferMutation.isError && (
        <p className="border-t border-slate-100 px-4 py-2 text-sm text-red-600">
          {(deleteOfferMutation.error as Error).message}
        </p>
      )}

      {editingOffer && (
        <form onSubmit={handleUpdateOfferSubmit} className="flex flex-col gap-2 border-t border-slate-100 bg-slate-50 p-4">
          <div className="grid grid-cols-2 gap-2">
            <input
              type="number"
              placeholder="CTC Fixed"
              value={ctcFixed}
              onChange={(e) => setCtcFixed(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1 text-sm"
            />
            <input
              type="number"
              placeholder="CTC Variable"
              value={ctcVariable}
              onChange={(e) => setCtcVariable(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1 text-sm"
            />
            <input
              type="number"
              placeholder="Band Min"
              value={bandMin}
              onChange={(e) => setBandMin(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1 text-sm"
            />
            <input
              type="number"
              placeholder="Band Max"
              value={bandMax}
              onChange={(e) => setBandMax(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1 text-sm"
            />
          </div>
          <input
            placeholder="Approver ID (optional)"
            value={offerApproverId}
            onChange={(e) => setOfferApproverId(e.target.value)}
            className="rounded-md border border-slate-300 px-2 py-1 text-sm"
          />
          {updateOfferMutation.isError && (
            <span className="text-sm text-red-600">{(updateOfferMutation.error as Error).message}</span>
          )}
          <div className="flex gap-2">
            <button
              type="submit"
              disabled={updateOfferMutation.isPending}
              className="rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              Save
            </button>
            <button
              type="button"
              onClick={() => setEditingOffer(false)}
              className="rounded-md border border-slate-300 px-3 py-1 text-sm text-slate-600 hover:bg-slate-100"
            >
              Cancel
            </button>
          </div>
        </form>
      )}

      {expanded && (
        <div className="border-t border-slate-100 p-4">
          {canOfferActions && (
            <div className="mb-4 flex items-center gap-2">
              <button
                onClick={() => acceptMutation.mutate()}
                disabled={acceptMutation.isPending}
                className="rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                Accept
              </button>
              <button
                onClick={() => declineMutation.mutate()}
                disabled={declineMutation.isPending}
                className="rounded-md border border-slate-300 px-3 py-1 text-sm hover:bg-slate-50 disabled:opacity-50"
              >
                Decline
              </button>
              {acceptMutation.isError && <span className="text-sm text-red-600">{(acceptMutation.error as Error).message}</span>}
              {declineMutation.isError && <span className="text-sm text-red-600">{(declineMutation.error as Error).message}</span>}
            </div>
          )}

          <div className="mb-4">
            <h3 className="mb-1 text-xs font-semibold uppercase text-slate-400">Background Verification</h3>
            {bgvCase === null && <p className="text-sm text-slate-400">No BGV case yet — accept the offer to start verification.</p>}
            {bgvCase && (
              <div>
                <div className="mb-2 text-sm text-slate-600">
                  Case status: <span className="font-medium">{bgvCase.status}</span>
                </div>
                <div className="grid grid-cols-2 gap-2">
                  {bgvCase.checks.map((c) => (
                    <div key={c.id} className="flex items-center justify-between rounded-md border border-slate-200 p-2 text-sm">
                      <span>{c.checkType}</span>
                      {canUpdateCheck ? (
                        <select
                          value={c.status}
                          onChange={(e) => checkMutation.mutate({ checkId: c.id, status: e.target.value as BgvCheckStatus })}
                          className="rounded-md border border-slate-300 px-1 py-0.5 text-xs"
                        >
                          {CHECK_STATUS_OPTIONS.map((s) => (
                            <option key={s} value={s}>
                              {s}
                            </option>
                          ))}
                        </select>
                      ) : (
                        <span className="text-xs text-slate-400">{c.status}</span>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>

          <div>
            <div className="mb-1 flex items-center justify-between">
              <h3 className="text-xs font-semibold uppercase text-slate-400">Onboarding Tasks</h3>
              {canManageOnboarding && (
                <button
                  onClick={() => setShowTaskForm((s) => !s)}
                  className="text-sm font-medium text-indigo-600 hover:text-indigo-700"
                >
                  {showTaskForm ? 'Cancel' : '+ Add Task'}
                </button>
              )}
            </div>

            {showTaskForm && (
              <form onSubmit={handleCreateTask} className="mb-3 flex flex-col gap-2 rounded-md border border-slate-200 p-3">
                <input
                  required
                  placeholder="Task type (e.g. LAPTOP_ISSUE, ID_BADGE)"
                  value={taskType}
                  onChange={(e) => setTaskType(e.target.value)}
                  className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                />
                <input
                  required
                  placeholder="Owner ID"
                  value={ownerId}
                  onChange={(e) => setOwnerId(e.target.value)}
                  className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                />
                <input
                  placeholder="Approver ID (optional)"
                  value={approverId}
                  onChange={(e) => setApproverId(e.target.value)}
                  className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                />
                {createTaskMutation.isError && <p className="text-sm text-red-600">{(createTaskMutation.error as Error).message}</p>}
                <button
                  type="submit"
                  disabled={createTaskMutation.isPending}
                  className="self-start rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                >
                  {createTaskMutation.isPending ? 'Saving…' : 'Save'}
                </button>
              </form>
            )}

            {tasks?.length === 0 && <p className="text-sm text-slate-400">No onboarding tasks yet.</p>}
            <div className="flex flex-col gap-2">
              {tasks?.map((t) =>
                editingTaskId === t.id ? (
                  <form
                    key={t.id}
                    onSubmit={(e) => handleUpdateTaskSubmit(e, t.id)}
                    className="flex flex-col gap-2 rounded-md border border-indigo-200 bg-indigo-50/40 p-2"
                  >
                    <input
                      placeholder="Task type"
                      value={editTaskType}
                      onChange={(e) => setEditTaskType(e.target.value)}
                      className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                    />
                    <input
                      placeholder="Owner ID"
                      value={editOwnerId}
                      onChange={(e) => setEditOwnerId(e.target.value)}
                      className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                    />
                    <input
                      placeholder="Approver ID"
                      value={editApproverId}
                      onChange={(e) => setEditApproverId(e.target.value)}
                      className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                    />
                    {updateTaskMutation.isError && (
                      <span className="text-xs text-red-600">{(updateTaskMutation.error as Error).message}</span>
                    )}
                    <div className="flex gap-2">
                      <button
                        type="submit"
                        disabled={updateTaskMutation.isPending}
                        className="rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                      >
                        Save
                      </button>
                      <button
                        type="button"
                        onClick={() => setEditingTaskId(null)}
                        className="rounded-md border border-slate-300 px-2 py-1 text-xs text-slate-600 hover:bg-slate-100"
                      >
                        Cancel
                      </button>
                    </div>
                  </form>
                ) : (
                  <div key={t.id} className="flex items-center justify-between rounded-md border border-slate-200 p-2 text-sm">
                    <div>
                      {t.taskType}
                      <div className="text-xs text-slate-400">owner {short(t.ownerId)}</div>
                    </div>
                    <div className="flex items-center gap-2">
                      {canManageOnboarding ? (
                        <select
                          value={t.status}
                          onChange={(e) => taskStatusMutation.mutate({ taskId: t.id, status: e.target.value as OnboardingTaskStatus })}
                          className="rounded-md border border-slate-300 px-1 py-0.5 text-xs"
                        >
                          {TASK_STATUS_OPTIONS.map((s) => (
                            <option key={s} value={s}>
                              {s}
                            </option>
                          ))}
                        </select>
                      ) : (
                        <span className="text-xs text-slate-400">{t.status}</span>
                      )}
                      {canManageOnboarding && (
                        <>
                          <button
                            onClick={() => startEditTask(t)}
                            className="text-xs font-medium text-indigo-600 hover:text-indigo-700"
                          >
                            Edit
                          </button>
                          <button
                            onClick={() => handleDeleteTask(t.id)}
                            disabled={deleteTaskMutation.isPending}
                            className="text-xs font-medium text-red-600 hover:text-red-700 disabled:opacity-50"
                          >
                            Delete
                          </button>
                        </>
                      )}
                    </div>
                  </div>
                )
              )}
            </div>
          </div>
        </div>
      )}
    </Card>
  )
}
