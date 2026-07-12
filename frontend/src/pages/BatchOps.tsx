import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createRetrospective, createScrumTeam, getRetrospectives, getScrumTeams } from '../api/client'
import { useMe } from '../api/useMe'
import { RetrospectiveRow } from './RetrospectiveRow'

const CAN_MANAGE = ['SYS_ADMIN', 'RC_MANAGER', 'MENTOR']

export function BatchOps({ batchId }: { batchId: string }) {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const me = auth.user?.profile.sub ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()
  const role = myProfile?.role

  const [showTeamForm, setShowTeamForm] = useState(false)
  const [teamName, setTeamName] = useState('')
  const [showRetroForm, setShowRetroForm] = useState(false)
  const [monthKey, setMonthKey] = useState('')
  const [summary, setSummary] = useState('')

  const { data: scrumTeams } = useQuery({
    queryKey: ['scrumTeams', batchId],
    queryFn: () => getScrumTeams(token, batchId),
    enabled: !!token,
  })

  const { data: retrospectives } = useQuery({
    queryKey: ['retrospectives', batchId],
    queryFn: () => getRetrospectives(token, batchId),
    enabled: !!token,
  })

  const teamMutation = useMutation({
    mutationFn: () => createScrumTeam(token, { batchId, name: teamName }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['scrumTeams', batchId] })
      setTeamName('')
      setShowTeamForm(false)
    },
  })

  const retroMutation = useMutation({
    mutationFn: () => createRetrospective(token, { batchId, monthKey, summary: summary || undefined, createdById: me }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['retrospectives', batchId] })
      setMonthKey('')
      setSummary('')
      setShowRetroForm(false)
    },
  })

  function handleTeamSubmit(e: FormEvent) {
    e.preventDefault()
    teamMutation.mutate()
  }

  function handleRetroSubmit(e: FormEvent) {
    e.preventDefault()
    retroMutation.mutate()
  }

  const canManage = CAN_MANAGE.includes(role ?? '')

  return (
    <div className="flex flex-col gap-4 rounded-md border border-slate-200 p-3 text-sm">
      <div>
        <div className="mb-1 flex items-center justify-between">
          <h4 className="text-xs font-semibold uppercase text-slate-400">Scrum Teams</h4>
          {canManage && (
            <button
              onClick={() => setShowTeamForm((s) => !s)}
              className="text-xs font-medium text-indigo-600 hover:text-indigo-700"
            >
              {showTeamForm ? 'Cancel' : '+ New Team'}
            </button>
          )}
        </div>

        {showTeamForm && (
          <form onSubmit={handleTeamSubmit} className="mb-2 flex items-center gap-2 rounded-md border border-slate-200 p-2">
            <input
              required
              placeholder="Team name"
              value={teamName}
              onChange={(e) => setTeamName(e.target.value)}
              className="flex-1 rounded-md border border-slate-300 px-2 py-1 text-xs"
            />
            <button
              type="submit"
              disabled={teamMutation.isPending}
              className="rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              Save
            </button>
            {teamMutation.isError && <span className="text-xs text-red-600">{(teamMutation.error as Error).message}</span>}
          </form>
        )}

        {scrumTeams?.length === 0 && <p className="text-xs text-slate-400">No scrum teams yet.</p>}
        <div className="flex flex-col gap-1">
          {scrumTeams?.map((t) => (
            <div key={t.id} className="rounded-md border border-slate-200 p-2 text-xs">
              {t.name}
            </div>
          ))}
        </div>
      </div>

      <div>
        <div className="mb-1 flex items-center justify-between">
          <h4 className="text-xs font-semibold uppercase text-slate-400">Retrospectives</h4>
          {canManage && (
            <button
              onClick={() => setShowRetroForm((s) => !s)}
              className="text-xs font-medium text-indigo-600 hover:text-indigo-700"
            >
              {showRetroForm ? 'Cancel' : '+ New Retrospective'}
            </button>
          )}
        </div>

        {showRetroForm && (
          <form onSubmit={handleRetroSubmit} className="mb-2 flex flex-col gap-2 rounded-md border border-slate-200 p-2">
            <input
              required
              placeholder="Month (YYYY-MM)"
              pattern="^\d{4}-\d{2}$"
              value={monthKey}
              onChange={(e) => setMonthKey(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1 text-xs"
            />
            <input
              placeholder="Summary (optional)"
              value={summary}
              onChange={(e) => setSummary(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1 text-xs"
            />
            {retroMutation.isError && <span className="text-xs text-red-600">{(retroMutation.error as Error).message}</span>}
            <button
              type="submit"
              disabled={retroMutation.isPending}
              className="self-start rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              Save
            </button>
          </form>
        )}

        {retrospectives?.length === 0 && <p className="text-xs text-slate-400">No retrospectives yet.</p>}
        <div className="flex flex-col gap-1">
          {retrospectives?.map((r) => (
            <RetrospectiveRow key={r.id} retrospective={r} />
          ))}
        </div>
      </div>
    </div>
  )
}
