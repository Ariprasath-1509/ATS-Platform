import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createBatch, getBatches } from '../api/client'
import { useMe } from '../api/useMe'
import { ModuleHeader } from '../components/ui/module-header'
import { BatchRow } from './BatchRow'

const CAN_CREATE_ROLES = ['SYS_ADMIN', 'RC_MANAGER']

export function Htd() {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const me = auth.user?.profile.sub ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()

  const [showForm, setShowForm] = useState(false)
  const [batchCode, setBatchCode] = useState('')
  const [rcManagerId, setRcManagerId] = useState(me)
  const [mentorId, setMentorId] = useState('')
  const [startDate, setStartDate] = useState('')

  const { data: batches, isLoading, error } = useQuery({
    queryKey: ['batches'],
    queryFn: () => getBatches(token),
    enabled: !!token,
  })

  const createMutation = useMutation({
    mutationFn: () => createBatch(token, { batchCode, rcManagerId, mentorId, startDate: startDate || undefined }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['batches'] })
      setBatchCode('')
      setMentorId('')
      setStartDate('')
      setShowForm(false)
    },
  })

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    createMutation.mutate()
  }

  const canCreate = !!myProfile && CAN_CREATE_ROLES.includes(myProfile.role)

  return (
    <div className="mx-auto max-w-3xl">
      <ModuleHeader
        title="Hire-Train-Deploy"
        description="Click a batch to manage assigned candidates through onboarding, training, RFD, profile sharing, and deployment."
        actions={
          canCreate && (
            <button
              onClick={() => setShowForm((s) => !s)}
              className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
            >
              {showForm ? 'Cancel' : 'New Batch'}
            </button>
          )
        }
      />

      {showForm && (
        <form onSubmit={handleSubmit} className="mb-6 flex flex-col gap-3 rounded-lg border border-slate-200 bg-white p-4">
          <input
            required
            placeholder="Batch code (e.g. BATCH-2026-Q4-01)"
            value={batchCode}
            onChange={(e) => setBatchCode(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          <input
            required
            placeholder="RC Manager ID"
            value={rcManagerId}
            onChange={(e) => setRcManagerId(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          <input
            required
            placeholder="Mentor ID"
            value={mentorId}
            onChange={(e) => setMentorId(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          <input
            type="date"
            value={startDate}
            onChange={(e) => setStartDate(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          {createMutation.isError && <p className="text-sm text-red-600">{(createMutation.error as Error).message}</p>}
          <button
            type="submit"
            disabled={createMutation.isPending}
            className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
          >
            {createMutation.isPending ? 'Saving…' : 'Create Batch'}
          </button>
        </form>
      )}

      {isLoading && <p className="text-slate-500">Loading…</p>}
      {error && <p className="text-red-600">Failed to load batches.</p>}
      {batches?.length === 0 && <p className="text-slate-500">No batches yet.</p>}

      <div className="flex flex-col gap-2">
        {batches?.map((b) => (
          <BatchRow key={b.id} batch={b} />
        ))}
      </div>
    </div>
  )
}
