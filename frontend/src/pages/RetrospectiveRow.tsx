import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createActionItem, getActionItems, updateActionItemStatus } from '../api/client'
import { useMe } from '../api/useMe'
import type { ActionItemStatus, RetrospectiveResponse } from '../api/types'

const CAN_MANAGE = ['SYS_ADMIN', 'RC_MANAGER', 'MENTOR']
const ACTION_ITEM_STATUS_OPTIONS: ActionItemStatus[] = ['OPEN', 'IN_PROGRESS', 'DONE']

export function RetrospectiveRow({ retrospective }: { retrospective: RetrospectiveResponse }) {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const me = auth.user?.profile.sub ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()
  const role = myProfile?.role

  const [expanded, setExpanded] = useState(false)
  const [showForm, setShowForm] = useState(false)
  const [description, setDescription] = useState('')
  const [ownerId, setOwnerId] = useState(me)
  const [dueDate, setDueDate] = useState('')

  const { data: actionItems } = useQuery({
    queryKey: ['actionItems', retrospective.id],
    queryFn: () => getActionItems(token, retrospective.id),
    enabled: expanded && !!token,
  })

  const createMutation = useMutation({
    mutationFn: () => createActionItem(token, retrospective.id, { description, ownerId, dueDate: dueDate || undefined }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['actionItems', retrospective.id] })
      setDescription('')
      setDueDate('')
      setShowForm(false)
    },
  })

  const statusMutation = useMutation({
    mutationFn: ({ id, status }: { id: string; status: ActionItemStatus }) => updateActionItemStatus(token, id, status),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['actionItems', retrospective.id] }),
  })

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    createMutation.mutate()
  }

  const canManage = CAN_MANAGE.includes(role ?? '')

  return (
    <div className="rounded-md border border-slate-200">
      <button onClick={() => setExpanded((x) => !x)} className="flex w-full items-center justify-between p-2 text-left text-xs">
        <span className="font-medium">{retrospective.monthKey}</span>
        <span className="text-slate-400">{retrospective.summary || 'No summary'}</span>
      </button>

      {expanded && (
        <div className="border-t border-slate-100 p-2 text-xs">
          <div className="mb-1 flex items-center justify-between">
            <h5 className="font-semibold uppercase text-slate-400">Action Items</h5>
            {canManage && (
              <button onClick={() => setShowForm((s) => !s)} className="font-medium text-indigo-600 hover:text-indigo-700">
                {showForm ? 'Cancel' : '+ Add'}
              </button>
            )}
          </div>

          {showForm && (
            <form onSubmit={handleSubmit} className="mb-2 flex flex-col gap-2 rounded-md border border-slate-200 p-2">
              <input
                required
                placeholder="Description"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                className="rounded-md border border-slate-300 px-2 py-1 text-xs"
              />
              <input
                required
                placeholder="Owner ID"
                value={ownerId}
                onChange={(e) => setOwnerId(e.target.value)}
                className="rounded-md border border-slate-300 px-2 py-1 text-xs"
              />
              <input
                type="date"
                value={dueDate}
                onChange={(e) => setDueDate(e.target.value)}
                className="rounded-md border border-slate-300 px-2 py-1 text-xs"
              />
              {createMutation.isError && <span className="text-red-600">{(createMutation.error as Error).message}</span>}
              <button
                type="submit"
                disabled={createMutation.isPending}
                className="self-start rounded-md bg-indigo-600 px-2 py-1 font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                Save
              </button>
            </form>
          )}

          {actionItems?.length === 0 && <p className="text-slate-400">No action items yet.</p>}
          <div className="flex flex-col gap-1">
            {actionItems?.map((item) => (
              <div key={item.id} className="flex items-center justify-between rounded-md border border-slate-200 p-2">
                <div>
                  <div>{item.description}</div>
                  {item.dueDate && <div className="text-slate-400">Due {item.dueDate}</div>}
                </div>
                {canManage ? (
                  <select
                    value={item.status}
                    onChange={(e) => statusMutation.mutate({ id: item.id, status: e.target.value as ActionItemStatus })}
                    className="rounded-md border border-slate-300 px-1 py-0.5 text-xs"
                  >
                    {ACTION_ITEM_STATUS_OPTIONS.map((s) => (
                      <option key={s} value={s}>
                        {s}
                      </option>
                    ))}
                  </select>
                ) : (
                  <span className="text-slate-400">{item.status}</span>
                )}
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
