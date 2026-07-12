import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createOffer, getOffers } from '../api/client'
import { useMe } from '../api/useMe'
import { ModuleHeader } from '../components/ui/module-header'
import { OfferRow } from './OfferRow'

const CAN_CREATE_ROLES = ['SYS_ADMIN', 'RC_MANAGER', 'HIRING_MANAGER']

export function Offers() {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const me = auth.user?.profile.sub ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()

  const [showForm, setShowForm] = useState(false)
  const [applicationId, setApplicationId] = useState('')
  const [candidateId, setCandidateId] = useState('')
  const [ctcFixed, setCtcFixed] = useState('')
  const [ctcVariable, setCtcVariable] = useState('')
  const [bandMin, setBandMin] = useState('')
  const [bandMax, setBandMax] = useState('')

  const { data: offers, isLoading, error } = useQuery({
    queryKey: ['offers'],
    queryFn: () => getOffers(token),
    enabled: !!token,
  })

  const createMutation = useMutation({
    mutationFn: () =>
      createOffer(token, {
        applicationId,
        candidateId,
        ctcFixed: parseFloat(ctcFixed),
        ctcVariable: ctcVariable ? parseFloat(ctcVariable) : undefined,
        bandMin: parseFloat(bandMin),
        bandMax: parseFloat(bandMax),
        createdById: me,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['offers'] })
      setApplicationId('')
      setCandidateId('')
      setCtcFixed('')
      setCtcVariable('')
      setBandMin('')
      setBandMax('')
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
        title="Offers & BGV"
        description="Click a row to accept/decline, track background verification, and manage onboarding tasks."
        actions={
          canCreate && (
            <button
              onClick={() => setShowForm((s) => !s)}
              className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
            >
              {showForm ? 'Cancel' : 'New Offer'}
            </button>
          )
        }
      />

      {showForm && (
        <form onSubmit={handleSubmit} className="mb-6 flex flex-col gap-3 rounded-lg border border-slate-200 bg-white p-4">
          <p className="text-xs text-slate-400">No candidate/application picker yet — paste real IDs.</p>
          <div className="grid grid-cols-2 gap-3">
            <input
              required
              placeholder="Application ID"
              value={applicationId}
              onChange={(e) => setApplicationId(e.target.value)}
              className="col-span-2 rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              placeholder="Candidate ID"
              value={candidateId}
              onChange={(e) => setCandidateId(e.target.value)}
              className="col-span-2 rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              type="number"
              placeholder="CTC Fixed"
              value={ctcFixed}
              onChange={(e) => setCtcFixed(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              type="number"
              placeholder="CTC Variable"
              value={ctcVariable}
              onChange={(e) => setCtcVariable(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              type="number"
              placeholder="Band Min"
              value={bandMin}
              onChange={(e) => setBandMin(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              type="number"
              placeholder="Band Max"
              value={bandMax}
              onChange={(e) => setBandMax(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
          </div>
          {createMutation.isError && <p className="text-sm text-red-600">{(createMutation.error as Error).message}</p>}
          <button
            type="submit"
            disabled={createMutation.isPending}
            className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
          >
            {createMutation.isPending ? 'Saving…' : 'Create Offer'}
          </button>
        </form>
      )}

      {isLoading && <p className="text-slate-500">Loading…</p>}
      {error && <p className="text-red-600">Failed to load offers.</p>}
      {offers?.length === 0 && <p className="text-slate-500">No offers yet.</p>}

      <div className="flex flex-col gap-2">
        {offers?.map((o) => (
          <OfferRow key={o.id} offer={o} />
        ))}
      </div>
    </div>
  )
}
