import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createDeploymentRecord, getHtdInterviewSchedules, scheduleHtdInterview, updateShareStatus } from '../api/client'
import { useMe } from '../api/useMe'
import type { ProfileShareResponse, ProfileShareStatus } from '../api/types'

const CAN_RFD_SHARE_DEPLOY = ['SYS_ADMIN', 'RC_MANAGER']
const CAN_SCHEDULE_INTERVIEW = ['SYS_ADMIN', 'RC_MANAGER']
const SHARE_STATUS_OPTIONS: ProfileShareStatus[] = ['SHARED', 'CLIENT_INTERESTED', 'CLIENT_REJECTED', 'DEPLOYED']

function short(id: string) {
  return id.slice(0, 8)
}

export function ProfileShareRow({
  share,
  batchId,
  rfdResourceId,
}: {
  share: ProfileShareResponse
  batchId: string
  rfdResourceId: string
}) {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()
  const role = myProfile?.role

  const [showDeployForm, setShowDeployForm] = useState(false)
  const [clientId, setClientId] = useState('')
  const [billingRate, setBillingRate] = useState('')
  const [showSchedules, setShowSchedules] = useState(false)
  const [showScheduleForm, setShowScheduleForm] = useState(false)
  const [scheduleClientId, setScheduleClientId] = useState('')
  const [scheduledAt, setScheduledAt] = useState('')

  const { data: schedules } = useQuery({
    queryKey: ['htdInterviewSchedules', share.id],
    queryFn: () => getHtdInterviewSchedules(token, share.id),
    enabled: showSchedules && !!token,
  })

  const statusMutation = useMutation({
    mutationFn: (status: ProfileShareStatus) => updateShareStatus(token, share.id, status),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['profileShares', rfdResourceId] }),
  })

  const deployMutation = useMutation({
    mutationFn: () => createDeploymentRecord(token, share.id, clientId, billingRate ? parseFloat(billingRate) : undefined),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['batchResources', batchId] })
      queryClient.invalidateQueries({ queryKey: ['profileShares', rfdResourceId] })
      setShowDeployForm(false)
      setClientId('')
      setBillingRate('')
    },
  })

  const scheduleMutation = useMutation({
    mutationFn: () =>
      scheduleHtdInterview(token, {
        profileShareId: share.id,
        clientId: scheduleClientId,
        scheduledAt: new Date(scheduledAt).toISOString(),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['htdInterviewSchedules', share.id] })
      setScheduleClientId('')
      setScheduledAt('')
      setShowScheduleForm(false)
    },
  })

  function handleDeploy(e: FormEvent) {
    e.preventDefault()
    deployMutation.mutate()
  }

  function handleSchedule(e: FormEvent) {
    e.preventDefault()
    scheduleMutation.mutate()
  }

  const canRfdShareDeploy = CAN_RFD_SHARE_DEPLOY.includes(role ?? '')
  const canScheduleInterview = CAN_SCHEDULE_INTERVIEW.includes(role ?? '')

  return (
    <div className="rounded-md border border-slate-200 p-2">
      <div className="flex items-center justify-between">
        <span className="text-xs">Demand {short(share.demandId)}</span>
        {canRfdShareDeploy ? (
          <select
            value={share.status}
            onChange={(e) => statusMutation.mutate(e.target.value as ProfileShareStatus)}
            className="rounded-md border border-slate-300 px-1 py-0.5 text-xs"
          >
            {SHARE_STATUS_OPTIONS.map((st) => (
              <option key={st} value={st}>
                {st}
              </option>
            ))}
          </select>
        ) : (
          <span className="text-xs text-slate-400">{share.status}</span>
        )}
      </div>

      {canRfdShareDeploy && (
        <div className="mt-2">
          {showDeployForm ? (
            <form onSubmit={handleDeploy} className="flex items-center gap-2">
              <input
                required
                placeholder="Client ID"
                value={clientId}
                onChange={(e) => setClientId(e.target.value)}
                className="flex-1 rounded-md border border-slate-300 px-2 py-1 text-xs"
              />
              <input
                placeholder="Billing rate"
                type="number"
                value={billingRate}
                onChange={(e) => setBillingRate(e.target.value)}
                className="w-24 rounded-md border border-slate-300 px-2 py-1 text-xs"
              />
              <button
                type="submit"
                disabled={deployMutation.isPending}
                className="whitespace-nowrap rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                Save
              </button>
            </form>
          ) : (
            <button onClick={() => setShowDeployForm(true)} className="text-xs font-medium text-indigo-600 hover:text-indigo-700">
              Record Deployment
            </button>
          )}
          {deployMutation.isError && <p className="mt-1 text-xs text-red-600">{(deployMutation.error as Error).message}</p>}
        </div>
      )}

      <div className="mt-2">
        <button
          onClick={() => setShowSchedules((s) => !s)}
          className="text-xs font-medium text-indigo-600 hover:text-indigo-700"
        >
          {showSchedules ? 'Hide Interview Schedules ▴' : 'Interview Schedules ▾'}
        </button>

        {showSchedules && (
          <div className="mt-2 rounded-md border border-slate-100 p-2">
            <div className="mb-1 flex items-center justify-between">
              <h5 className="text-xs font-semibold uppercase text-slate-400">Schedules</h5>
              {canScheduleInterview && (
                <button
                  onClick={() => setShowScheduleForm((s) => !s)}
                  className="text-xs font-medium text-indigo-600 hover:text-indigo-700"
                >
                  {showScheduleForm ? 'Cancel' : '+ Schedule'}
                </button>
              )}
            </div>

            {showScheduleForm && (
              <form onSubmit={handleSchedule} className="mb-2 flex flex-col gap-2 rounded-md border border-slate-200 p-2">
                <input
                  required
                  placeholder="Client ID"
                  value={scheduleClientId}
                  onChange={(e) => setScheduleClientId(e.target.value)}
                  className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                />
                <input
                  required
                  type="datetime-local"
                  value={scheduledAt}
                  onChange={(e) => setScheduledAt(e.target.value)}
                  className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                />
                {scheduleMutation.isError && (
                  <span className="text-xs text-red-600">{(scheduleMutation.error as Error).message}</span>
                )}
                <button
                  type="submit"
                  disabled={scheduleMutation.isPending}
                  className="self-start rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                >
                  Save
                </button>
              </form>
            )}

            {schedules?.length === 0 && <p className="text-xs text-slate-400">No interviews scheduled yet.</p>}
            <div className="flex flex-col gap-1">
              {schedules?.map((s) => (
                <div key={s.id} className="rounded-md border border-slate-200 p-2 text-xs">
                  {new Date(s.scheduledAt).toLocaleString()} — {s.status}
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
