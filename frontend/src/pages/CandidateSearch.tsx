import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery } from '@tanstack/react-query'
import { searchCandidates, searchCandidatesByJd } from '../api/client'
import { useMe } from '../api/useMe'
import { Card } from '../components/ui/card'
import { ModuleHeader } from '../components/ui/module-header'

const CAN_SEARCH_BY_JD = ['SYS_ADMIN', 'RECRUITER', 'HR_ADMIN']

export function CandidateSearch() {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const { data: myProfile } = useMe()
  const role = myProfile?.role

  const [q, setQ] = useState('')
  const [location, setLocation] = useState('')
  const [status, setStatus] = useState('')

  const { data: results, isFetching, error } = useQuery({
    queryKey: ['candidateSearch', q, location, status],
    queryFn: () => searchCandidates(token, { q, location, status }),
    enabled: !!token,
  })

  const [jdText, setJdText] = useState('')

  const jdSearchMutation = useMutation({
    mutationFn: () => searchCandidatesByJd(token, { jdText }),
  })

  function handleJdSearch(e: FormEvent) {
    e.preventDefault()
    jdSearchMutation.mutate()
  }

  return (
    <div className="mx-auto max-w-3xl">
      <ModuleHeader title="Candidate Search" description="Full-text search across name, email, resume, and location." />

      <div className="mb-6 flex gap-3">
        <input
          value={q}
          onChange={(e) => setQ(e.target.value)}
          placeholder="Search candidates…"
          className="flex-1 rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
        />
        <input
          value={location}
          onChange={(e) => setLocation(e.target.value)}
          placeholder="Location"
          className="w-40 rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
        />
        <input
          value={status}
          onChange={(e) => setStatus(e.target.value)}
          placeholder="Status"
          className="w-32 rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
        />
      </div>

      {isFetching && <p className="text-slate-500">Searching…</p>}
      {error && <p className="text-red-600">Search failed.</p>}
      {results && results.length === 0 && <p className="text-slate-500">No candidates found.</p>}

      <div className="mb-10 flex flex-col gap-2">
        {results?.map((c) => (
          <Card key={c.candidateId} className="p-4">
            <div className="flex items-baseline justify-between">
              <span className="font-medium text-slate-900">{c.fullName}</span>
              <span className="text-xs text-slate-400">{c.status}</span>
            </div>
            <div className="mt-1 text-sm text-slate-500">{c.email}</div>
            {c.location && <div className="text-sm text-slate-500">{c.location}</div>}
          </Card>
        ))}
      </div>

      {CAN_SEARCH_BY_JD.includes(role ?? '') && (
        <div>
          <h2 className="mb-1 text-lg font-semibold text-slate-900">Match by Job Description</h2>
          <p className="mb-3 text-sm text-slate-500">Rank the active candidate pool against a job description.</p>

          <form onSubmit={handleJdSearch} className="mb-4 flex flex-col gap-2">
            <textarea
              required
              placeholder="Job description text"
              value={jdText}
              onChange={(e) => setJdText(e.target.value)}
              rows={4}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            {jdSearchMutation.isError && <p className="text-sm text-red-600">{(jdSearchMutation.error as Error).message}</p>}
            <button
              type="submit"
              disabled={jdSearchMutation.isPending}
              className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              {jdSearchMutation.isPending ? 'Matching…' : 'Match Candidates'}
            </button>
          </form>

          {jdSearchMutation.data && jdSearchMutation.data.length === 0 && (
            <p className="text-slate-500">No active candidates to match against.</p>
          )}

          <div className="flex flex-col gap-2">
            {jdSearchMutation.data?.map((m) => (
              <Card key={m.candidateId} className="p-4">
                <div className="flex items-baseline justify-between">
                  <span className="font-medium text-slate-900">{m.fullName}</span>
                  <span className="text-sm font-medium text-slate-700">
                    {m.matchScore} — {m.verdict}
                  </span>
                </div>
                <div className="mt-1 text-sm text-slate-500">{m.email}</div>
              </Card>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
