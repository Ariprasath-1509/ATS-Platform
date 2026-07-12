import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  cancelInterview,
  completeInterview,
  getApplicationHistory,
  getInterviews,
  rescheduleInterview,
  scheduleInterview,
  screenApplication,
  shareApplicationWithClient,
  updateApplicationStatus,
  withdrawApplication,
} from '../api/client'
import { useMe } from '../api/useMe'
import { Card } from '../components/ui/card'
import type { ApplicationResponse, ApplicationStatus, InterviewOutcome, ScreeningResult } from '../api/types'

const STATUS_OPTIONS: ApplicationStatus[] = ['SUBMITTED', 'IN_REVIEW', 'INTERVIEWING', 'OFFERED', 'REJECTED', 'WITHDRAWN']
const CAN_CHANGE_STATUS = ['SYS_ADMIN', 'RECRUITER', 'RC_MANAGER', 'HIRING_MANAGER']
const CAN_SCHEDULE = ['SYS_ADMIN', 'RECRUITER', 'HIRING_MANAGER']
const CAN_COMPLETE = ['SYS_ADMIN', 'HIRING_MANAGER']
const CAN_CANCEL = ['SYS_ADMIN', 'HIRING_MANAGER', 'RECRUITER']
const CAN_SCREEN = ['SYS_ADMIN', 'RECRUITER', 'RC_MANAGER', 'HIRING_MANAGER']
const CAN_SHARE_WITH_CLIENT = ['SYS_ADMIN', 'HR_ADMIN', 'RC_MANAGER', 'RECRUITER']
const CAN_WITHDRAW = ['SYS_ADMIN', 'RECRUITER', 'HIRING_MANAGER']
const CAN_RESCHEDULE = ['SYS_ADMIN', 'RECRUITER', 'HIRING_MANAGER']
const WITHDRAWABLE_STATUSES: ApplicationStatus[] = ['SUBMITTED', 'IN_REVIEW']

function short(id: string) {
  return id.slice(0, 8)
}

export function ApplicationRow({ application }: { application: ApplicationResponse }) {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const me = auth.user?.profile.sub ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()
  const role = myProfile?.role

  const [expanded, setExpanded] = useState(false)
  const [status, setStatus] = useState<ApplicationStatus>(application.status)
  const [showScheduleForm, setShowScheduleForm] = useState(false)
  const [round, setRound] = useState('1')
  const [panelistId, setPanelistId] = useState(me)
  const [scheduledAt, setScheduledAt] = useState('')
  const [durationMinutes, setDurationMinutes] = useState('60')
  const [showScreenForm, setShowScreenForm] = useState(false)
  const [resumeText, setResumeText] = useState('')
  const [jdText, setJdText] = useState('')
  const [screeningResult, setScreeningResult] = useState<ScreeningResult | null>(null)
  const [completingInterviewId, setCompletingInterviewId] = useState<string | null>(null)
  const [completeNotes, setCompleteNotes] = useState('')
  const [reschedulingId, setReschedulingId] = useState<string | null>(null)
  const [rescheduleAt, setRescheduleAt] = useState('')
  const [reschedulePanelistId, setReschedulePanelistId] = useState('')

  const { data: history } = useQuery({
    queryKey: ['history', application.id],
    queryFn: () => getApplicationHistory(token, application.id),
    enabled: expanded && !!token,
  })

  const { data: interviews } = useQuery({
    queryKey: ['interviews', application.id],
    queryFn: () => getInterviews(token, application.id),
    enabled: expanded && !!token,
  })

  const statusMutation = useMutation({
    mutationFn: () => updateApplicationStatus(token, application.id, { status, actorId: me }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['applications'] })
      queryClient.invalidateQueries({ queryKey: ['history', application.id] })
    },
  })

  const scheduleMutation = useMutation({
    mutationFn: () =>
      scheduleInterview(token, {
        applicationId: application.id,
        round: parseInt(round, 10),
        panelistId,
        scheduledAt: new Date(scheduledAt).toISOString(),
        durationMinutes: parseInt(durationMinutes, 10),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['interviews', application.id] })
      setShowScheduleForm(false)
    },
  })

  const completeMutation = useMutation({
    mutationFn: ({ interviewId, outcome }: { interviewId: string; outcome: InterviewOutcome }) =>
      completeInterview(token, interviewId, { outcome, actorId: me, scorecardNotes: completeNotes || undefined }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['interviews', application.id] })
      queryClient.invalidateQueries({ queryKey: ['applications'] })
      setCompletingInterviewId(null)
      setCompleteNotes('')
    },
  })

  const cancelMutation = useMutation({
    mutationFn: (interviewId: string) => cancelInterview(token, interviewId),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['interviews', application.id] }),
  })

  const screenMutation = useMutation({
    mutationFn: () => screenApplication(token, application.id, { resumeText, jdText }),
    onSuccess: (result) => {
      setScreeningResult(result)
      queryClient.invalidateQueries({ queryKey: ['applications'] })
    },
  })

  const shareMutation = useMutation({
    mutationFn: () => shareApplicationWithClient(token, application.id, me),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['applications'] }),
  })

  const withdrawMutation = useMutation({
    mutationFn: () => withdrawApplication(token, application.id, me),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['applications'] })
      queryClient.invalidateQueries({ queryKey: ['history', application.id] })
    },
  })

  const rescheduleMutation = useMutation({
    mutationFn: (interviewId: string) =>
      rescheduleInterview(token, interviewId, {
        scheduledAt: rescheduleAt ? new Date(rescheduleAt).toISOString() : undefined,
        panelistId: reschedulePanelistId || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['interviews', application.id] })
      setReschedulingId(null)
    },
  })

  function handleSchedule(e: FormEvent) {
    e.preventDefault()
    scheduleMutation.mutate()
  }

  function handleWithdraw() {
    if (window.confirm('Withdraw this application? This cannot be undone.')) {
      withdrawMutation.mutate()
    }
  }

  function startReschedule(i: { id: string; scheduledAt: string; panelistId: string }) {
    const local = new Date(i.scheduledAt)
    local.setMinutes(local.getMinutes() - local.getTimezoneOffset())
    setRescheduleAt(local.toISOString().slice(0, 16))
    setReschedulePanelistId(i.panelistId)
    setReschedulingId(i.id)
  }

  function handleRescheduleSubmit(e: FormEvent, interviewId: string) {
    e.preventDefault()
    rescheduleMutation.mutate(interviewId)
  }

  function handleScreen(e: FormEvent) {
    e.preventDefault()
    screenMutation.mutate()
  }

  const canWithdraw = CAN_WITHDRAW.includes(role ?? '') && WITHDRAWABLE_STATUSES.includes(application.status)

  return (
    <Card>
      <div className="flex w-full items-center justify-between p-4">
        <button onClick={() => setExpanded((x) => !x)} className="flex-1 text-left">
          <div className="font-medium text-slate-900">
            Candidate {short(application.candidateId)} → Requisition {short(application.requisitionId)}
          </div>
          <div className="text-sm text-slate-500">{application.pipelineStage}</div>
        </button>
        <div className="flex shrink-0 items-center gap-3">
          <span className="text-xs font-medium text-slate-500">{application.status}</span>
          {canWithdraw && (
            <button
              onClick={handleWithdraw}
              disabled={withdrawMutation.isPending}
              className="text-xs font-medium text-red-600 hover:text-red-700 disabled:opacity-50"
            >
              Withdraw
            </button>
          )}
        </div>
      </div>
      {withdrawMutation.isError && (
        <p className="border-t border-slate-100 px-4 py-2 text-sm text-red-600">
          {(withdrawMutation.error as Error).message}
        </p>
      )}

      {expanded && (
        <div className="border-t border-slate-100 p-4">
          {CAN_CHANGE_STATUS.includes(role ?? '') && (
            <div className="mb-4 flex items-center gap-2">
              <select
                value={status}
                onChange={(e) => setStatus(e.target.value as ApplicationStatus)}
                className="rounded-md border border-slate-300 px-2 py-1 text-sm"
              >
                {STATUS_OPTIONS.map((s) => (
                  <option key={s} value={s}>
                    {s}
                  </option>
                ))}
              </select>
              <button
                onClick={() => statusMutation.mutate()}
                disabled={statusMutation.isPending || status === application.status}
                className="rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                Update Status
              </button>
              {statusMutation.isError && <span className="text-sm text-red-600">{(statusMutation.error as Error).message}</span>}
            </div>
          )}

          {CAN_SCREEN.includes(role ?? '') && (
            <div className="mb-4">
              <div className="mb-1 flex items-center justify-between">
                <h3 className="text-xs font-semibold uppercase text-slate-400">AI Resume Screening</h3>
                <button
                  onClick={() => setShowScreenForm((s) => !s)}
                  className="text-sm font-medium text-indigo-600 hover:text-indigo-700"
                >
                  {showScreenForm ? 'Cancel' : '+ Screen'}
                </button>
              </div>

              {application.matchScore != null && !screeningResult && (
                <p className="mb-2 text-sm text-slate-600">
                  Last screened: <span className="font-medium">{application.matchScore}</span> ({application.matchVerdict})
                </p>
              )}

              {showScreenForm && (
                <form onSubmit={handleScreen} className="mb-3 flex flex-col gap-2 rounded-md border border-slate-200 p-3">
                  <textarea
                    required
                    placeholder="Resume text"
                    value={resumeText}
                    onChange={(e) => setResumeText(e.target.value)}
                    rows={3}
                    className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                  />
                  <textarea
                    required
                    placeholder="Job description text"
                    value={jdText}
                    onChange={(e) => setJdText(e.target.value)}
                    rows={3}
                    className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                  />
                  {screenMutation.isError && <p className="text-sm text-red-600">{(screenMutation.error as Error).message}</p>}
                  <button
                    type="submit"
                    disabled={screenMutation.isPending}
                    className="self-start rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                  >
                    {screenMutation.isPending ? 'Screening…' : 'Screen'}
                  </button>
                </form>
              )}

              {screeningResult && (
                <div className="rounded-md border border-slate-200 bg-slate-50 p-3 text-sm">
                  <div className="mb-1 font-medium text-slate-900">
                    Match score: {screeningResult.matchScore} — {screeningResult.verdict}
                  </div>
                  {screeningResult.strengths.length > 0 && (
                    <div className="text-slate-600">
                      <span className="font-medium">Strengths:</span> {screeningResult.strengths.join('; ')}
                    </div>
                  )}
                  {screeningResult.gaps.length > 0 && (
                    <div className="text-slate-600">
                      <span className="font-medium">Gaps:</span> {screeningResult.gaps.join('; ')}
                    </div>
                  )}
                </div>
              )}
            </div>
          )}

          <div className="mb-4">
            <h3 className="mb-1 text-xs font-semibold uppercase text-slate-400">History</h3>
            {history?.length === 0 && <p className="text-sm text-slate-400">No transitions yet.</p>}
            <div className="flex flex-col gap-1">
              {history?.map((h) => (
                <div key={h.id} className="text-sm text-slate-600">
                  {h.fromStatus ?? '—'} → {h.toStatus}{' '}
                  <span className="text-xs text-slate-400">
                    by {short(h.actorId)} at {new Date(h.occurredAt).toLocaleString()}
                  </span>
                </div>
              ))}
            </div>
          </div>

          <div className="mb-4">
            <h3 className="mb-1 text-xs font-semibold uppercase text-slate-400">Client Review</h3>
            {application.clientReviewStatus == null ? (
              CAN_SHARE_WITH_CLIENT.includes(role ?? '') && (
                <div>
                  <button
                    onClick={() => shareMutation.mutate()}
                    disabled={shareMutation.isPending}
                    className="rounded-md border border-slate-300 px-3 py-1 text-sm hover:bg-slate-50 disabled:opacity-50"
                  >
                    {shareMutation.isPending ? 'Sharing…' : 'Share with Client'}
                  </button>
                  {shareMutation.isError && <p className="mt-1 text-sm text-red-600">{(shareMutation.error as Error).message}</p>}
                </div>
              )
            ) : (
              <div className="rounded-md border border-slate-200 bg-slate-50 p-3 text-sm">
                <div className="font-medium text-slate-900">{application.clientReviewStatus}</div>
                <div className="text-xs text-slate-400">
                  Shared {application.sharedWithClientAt ? new Date(application.sharedWithClientAt).toLocaleString() : ''}
                </div>
                {application.clientFeedbackNotes && (
                  <div className="mt-1 text-slate-600">Client notes: {application.clientFeedbackNotes}</div>
                )}
              </div>
            )}
          </div>

          <div>
            <div className="mb-1 flex items-center justify-between">
              <h3 className="text-xs font-semibold uppercase text-slate-400">Interviews</h3>
              {CAN_SCHEDULE.includes(role ?? '') && (
                <button
                  onClick={() => setShowScheduleForm((s) => !s)}
                  className="text-sm font-medium text-indigo-600 hover:text-indigo-700"
                >
                  {showScheduleForm ? 'Cancel' : '+ Schedule Interview'}
                </button>
              )}
            </div>

            {showScheduleForm && (
              <form onSubmit={handleSchedule} className="mb-3 flex flex-col gap-2 rounded-md border border-slate-200 p-3">
                <div className="grid grid-cols-2 gap-2">
                  <input
                    required
                    type="number"
                    min={1}
                    placeholder="Round"
                    value={round}
                    onChange={(e) => setRound(e.target.value)}
                    className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                  />
                  <input
                    required
                    type="number"
                    min={15}
                    placeholder="Duration (min)"
                    value={durationMinutes}
                    onChange={(e) => setDurationMinutes(e.target.value)}
                    className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                  />
                  <input
                    required
                    placeholder="Panelist ID"
                    value={panelistId}
                    onChange={(e) => setPanelistId(e.target.value)}
                    className="col-span-2 rounded-md border border-slate-300 px-2 py-1 text-sm"
                  />
                  <input
                    required
                    type="datetime-local"
                    value={scheduledAt}
                    onChange={(e) => setScheduledAt(e.target.value)}
                    className="col-span-2 rounded-md border border-slate-300 px-2 py-1 text-sm"
                  />
                </div>
                {scheduleMutation.isError && <p className="text-sm text-red-600">{(scheduleMutation.error as Error).message}</p>}
                <button
                  type="submit"
                  disabled={scheduleMutation.isPending}
                  className="self-start rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                >
                  {scheduleMutation.isPending ? 'Scheduling…' : 'Save'}
                </button>
              </form>
            )}

            {interviews?.length === 0 && <p className="text-sm text-slate-400">No interviews scheduled.</p>}
            <div className="flex flex-col gap-2">
              {interviews?.map((i) => (
                <div key={i.id} className="rounded-md border border-slate-200 p-2 text-sm">
                  <div className="flex items-center justify-between">
                    <div>
                      Round {i.round} — {new Date(i.scheduledAt).toLocaleString()} — panelist {short(i.panelistId)}
                      <div className="text-xs text-slate-400">
                        {i.status}
                        {i.candidateNps != null ? ` · NPS ${i.candidateNps}` : ''}
                        {i.scorecardNotes ? ` · ${i.scorecardNotes}` : ''}
                      </div>
                    </div>
                    {i.status === 'SCHEDULED' && (
                      <div className="flex gap-2">
                        {CAN_RESCHEDULE.includes(role ?? '') && (
                          <button
                            onClick={() => (reschedulingId === i.id ? setReschedulingId(null) : startReschedule(i))}
                            className="rounded-md border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50"
                          >
                            {reschedulingId === i.id ? 'Cancel' : 'Reschedule'}
                          </button>
                        )}
                        {CAN_COMPLETE.includes(role ?? '') && (
                          <button
                            onClick={() => setCompletingInterviewId((id) => (id === i.id ? null : i.id))}
                            className="rounded-md border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50"
                          >
                            {completingInterviewId === i.id ? 'Cancel' : 'Complete'}
                          </button>
                        )}
                        {CAN_CANCEL.includes(role ?? '') && (
                          <button
                            onClick={() => cancelMutation.mutate(i.id)}
                            className="rounded-md border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50"
                          >
                            Cancel
                          </button>
                        )}
                      </div>
                    )}
                  </div>

                  {reschedulingId === i.id && (
                    <form
                      onSubmit={(e) => handleRescheduleSubmit(e, i.id)}
                      className="mt-2 flex flex-col gap-2 border-t border-slate-100 pt-2"
                    >
                      <input
                        type="datetime-local"
                        value={rescheduleAt}
                        onChange={(e) => setRescheduleAt(e.target.value)}
                        className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                      />
                      <input
                        placeholder="Panelist ID"
                        value={reschedulePanelistId}
                        onChange={(e) => setReschedulePanelistId(e.target.value)}
                        className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                      />
                      {rescheduleMutation.isError && (
                        <span className="text-xs text-red-600">{(rescheduleMutation.error as Error).message}</span>
                      )}
                      <button
                        type="submit"
                        disabled={rescheduleMutation.isPending}
                        className="self-start rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                      >
                        Save
                      </button>
                    </form>
                  )}

                  {completingInterviewId === i.id && (
                    <div className="mt-2 flex flex-col gap-2 border-t border-slate-100 pt-2">
                      <textarea
                        placeholder="Scorecard notes (optional)"
                        value={completeNotes}
                        onChange={(e) => setCompleteNotes(e.target.value)}
                        rows={2}
                        className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                      />
                      {completeMutation.isError && (
                        <p className="text-xs text-red-600">{(completeMutation.error as Error).message}</p>
                      )}
                      <div className="flex gap-2">
                        <button
                          onClick={() => completeMutation.mutate({ interviewId: i.id, outcome: 'PASS' })}
                          disabled={completeMutation.isPending}
                          className="rounded-md bg-emerald-600 px-2 py-1 text-xs font-medium text-white hover:bg-emerald-700 disabled:opacity-50"
                        >
                          Pass
                        </button>
                        <button
                          onClick={() => completeMutation.mutate({ interviewId: i.id, outcome: 'REJECT' })}
                          disabled={completeMutation.isPending}
                          className="rounded-md bg-red-600 px-2 py-1 text-xs font-medium text-white hover:bg-red-700 disabled:opacity-50"
                        >
                          Reject
                        </button>
                        <button
                          onClick={() => completeMutation.mutate({ interviewId: i.id, outcome: 'NO_SHOW' })}
                          disabled={completeMutation.isPending}
                          className="rounded-md border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50 disabled:opacity-50"
                        >
                          No Show
                        </button>
                      </div>
                    </div>
                  )}
                </div>
              ))}
            </div>
          </div>
        </div>
      )}
    </Card>
  )
}
