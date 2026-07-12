import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { getApplications, submitApplication } from '../api/client'
import { useMe } from '../api/useMe'
import { ModuleHeader } from '../components/ui/module-header'
import { ApplicationRow } from './ApplicationRow'

const CAN_SUBMIT_ROLES = ['SYS_ADMIN', 'RECRUITER', 'HIRING_MANAGER']

export function Pipeline() {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const me = auth.user?.profile.sub ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()

  const [showForm, setShowForm] = useState(false)
  const [candidateId, setCandidateId] = useState('')
  const [requisitionId, setRequisitionId] = useState('')

  const { data: applications, isLoading, error } = useQuery({
    queryKey: ['applications'],
    queryFn: () => getApplications(token),
    enabled: !!token,
  })

  const submitMutation = useMutation({
    mutationFn: () => submitApplication(token, { candidateId, requisitionId, submittedById: me }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['applications'] })
      setCandidateId('')
      setRequisitionId('')
      setShowForm(false)
    },
  })

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    submitMutation.mutate()
  }

  const canSubmit = !!myProfile && CAN_SUBMIT_ROLES.includes(myProfile.role)

  return (
    <div className="mx-auto max-w-3xl">
      <ModuleHeader
        title="Pipeline & Interviews"
        description="Applications through the hiring pipeline. Click a row to manage status, history, and interviews."
        actions={
          canSubmit && (
            <button
              onClick={() => setShowForm((s) => !s)}
              className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
            >
              {showForm ? 'Cancel' : 'New Application'}
            </button>
          )
        }
      />

      {showForm && (
        <form onSubmit={handleSubmit} className="mb-6 flex flex-col gap-3 rounded-lg border border-slate-200 bg-white p-4">
          <p className="text-xs text-slate-400">
            No candidate/requisition picker yet — paste real IDs (e.g. from the Candidates page).
          </p>
          <input
            required
            placeholder="Candidate ID"
            value={candidateId}
            onChange={(e) => setCandidateId(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          <input
            required
            placeholder="Requisition ID"
            value={requisitionId}
            onChange={(e) => setRequisitionId(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          {submitMutation.isError && <p className="text-sm text-red-600">{(submitMutation.error as Error).message}</p>}
          <button
            type="submit"
            disabled={submitMutation.isPending}
            className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
          >
            {submitMutation.isPending ? 'Saving…' : 'Submit Application'}
          </button>
        </form>
      )}

      {isLoading && <p className="text-slate-500">Loading…</p>}
      {error && <p className="text-red-600">Failed to load applications.</p>}
      {applications?.length === 0 && <p className="text-slate-500">No applications yet.</p>}

      <div className="flex flex-col gap-2">
        {applications?.map((a) => (
          <ApplicationRow key={a.id} application={a} />
        ))}
      </div>
    </div>
  )
}
