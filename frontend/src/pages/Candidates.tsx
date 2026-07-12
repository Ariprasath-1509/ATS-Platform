import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  createCandidate,
  createCandidatesBulk,
  deleteCandidate,
  getBench,
  getCandidates,
  getRequisition,
  screenApplication,
  submitApplication,
  updateCandidate,
} from '../api/client'
import { useMe } from '../api/useMe'
import { Card } from '../components/ui/card'
import { ModuleHeader } from '../components/ui/module-header'
import type { BulkCandidateRow, CandidateResponse } from '../api/types'

const CAN_CREATE_ROLES = ['SYS_ADMIN', 'RECRUITER', 'HR_ADMIN']

type ViewMode = 'all' | 'bench'

const emptyForm = { email: '', firstName: '', lastName: '', phone: '', location: '', resumeText: '' }

interface BulkRowResult {
  email: string
  candidateCreated: boolean
  applicationSubmitted: boolean
  error?: string
}

/**
 * Synthesizes a resume-like string from skills/experience/name when no real resume
 * text is pasted — mirrors ats-portal's bulk route, which scores this same kind of
 * synthetic text against the requisition's JD rather than leaving rows unscored.
 */
function parseBulkRows(text: string): BulkCandidateRow[] {
  return text
    .split('\n')
    .map((line) => line.trim())
    .filter(Boolean)
    .map((line) => {
      const parts = line.split(',').map((part) => part.trim())
      const [email, firstName, lastName, phone, experienceYears] = parts
      const skills = parts.slice(5).join(',').trim()
      const resumeText = [skills, experienceYears ? `${experienceYears}+ years experience` : '', `${firstName} ${lastName}`]
        .filter(Boolean)
        .join('\n')
      return { email, firstName, lastName, phone: phone || undefined, resumeText: resumeText || undefined }
    })
}

export function Candidates() {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const actorSub = auth.user?.profile.sub ?? ''
  const queryClient = useQueryClient()
  const { data: me } = useMe()

  const [view, setView] = useState<ViewMode>('all')
  const [showForm, setShowForm] = useState(false)
  const [form, setForm] = useState(emptyForm)
  const [showBulkForm, setShowBulkForm] = useState(false)
  const [bulkText, setBulkText] = useState('')
  const [bulkRequisitionId, setBulkRequisitionId] = useState('')
  const [skipDuplicates, setSkipDuplicates] = useState(false)
  const [bulkResults, setBulkResults] = useState<BulkRowResult[] | null>(null)
  const [editingId, setEditingId] = useState<string | null>(null)
  const [editForm, setEditForm] = useState(emptyForm)

  const { data: candidates, isLoading, error } = useQuery({
    queryKey: ['candidates', view],
    queryFn: () => (view === 'bench' ? getBench(token) : getCandidates(token)),
    enabled: !!token,
  })

  const createMutation = useMutation({
    mutationFn: () => createCandidate(token, form),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['candidates'] })
      setForm(emptyForm)
      setShowForm(false)
    },
  })

  const bulkMutation = useMutation({
    mutationFn: async () => {
      const rows = parseBulkRows(bulkText)
      const resumeTextByEmail = new Map(rows.map((r) => [r.email, r.resumeText]))

      // Fetch the JD up front, like ats-portal's bulk route does, so a bad requisition
      // ID fails the whole upload immediately instead of creating orphaned candidates.
      const requisition = await getRequisition(token, bulkRequisitionId)
      const jdText = requisition.jdText ?? ''

      const bulkResponse = await createCandidatesBulk(token, { candidates: rows, skipDuplicates })

      const results: BulkRowResult[] = bulkResponse.failed.map((f) => ({
        email: f.email,
        candidateCreated: false,
        applicationSubmitted: false,
        error: f.error,
      }))

      for (const candidate of bulkResponse.succeeded) {
        try {
          const application = await submitApplication(token, {
            candidateId: candidate.id,
            requisitionId: bulkRequisitionId,
            submittedById: actorSub,
          })

          const resumeText = resumeTextByEmail.get(candidate.email)
          if (jdText && resumeText && resumeText.length >= 40) {
            try {
              await screenApplication(token, application.id, { resumeText, jdText })
            } catch {
              // Scoring is best-effort — the row still counts as a success without it.
            }
          }

          results.push({ email: candidate.email, candidateCreated: true, applicationSubmitted: true })
        } catch (e) {
          try {
            await deleteCandidate(token, candidate.id)
          } catch {
            // Best-effort rollback — the row's own error below is what matters to the user.
          }
          results.push({
            email: candidate.email,
            candidateCreated: false,
            applicationSubmitted: false,
            error: (e as Error).message,
          })
        }
      }

      return results
    },
    onSuccess: (results) => {
      setBulkResults(results)
      queryClient.invalidateQueries({ queryKey: ['candidates'] })
      queryClient.invalidateQueries({ queryKey: ['applications'] })
    },
  })

  const updateMutation = useMutation({
    mutationFn: (id: string) =>
      updateCandidate(token, id, {
        firstName: editForm.firstName,
        lastName: editForm.lastName,
        phone: editForm.phone || undefined,
        location: editForm.location || undefined,
        resumeText: editForm.resumeText || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['candidates'] })
      setEditingId(null)
    },
  })

  const deleteMutation = useMutation({
    mutationFn: (id: string) => deleteCandidate(token, id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['candidates'] })
    },
  })

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    createMutation.mutate()
  }

  function startEdit(c: CandidateResponse) {
    setEditForm({
      email: c.email,
      firstName: c.firstName,
      lastName: c.lastName,
      phone: c.phone ?? '',
      location: c.location ?? '',
      resumeText: '',
    })
    setEditingId(c.id)
  }

  function handleEditSubmit(e: FormEvent, id: string) {
    e.preventDefault()
    updateMutation.mutate(id)
  }

  function handleDelete(c: CandidateResponse) {
    if (window.confirm(`Delete ${c.firstName} ${c.lastName}? This cannot be undone.`)) {
      deleteMutation.mutate(c.id)
    }
  }

  function handleBulkSubmit(e: FormEvent) {
    e.preventDefault()
    setBulkResults(null)
    bulkMutation.mutate()
  }

  const canCreate = !!me && CAN_CREATE_ROLES.includes(me.role)

  return (
    <div className="mx-auto max-w-3xl">
      <ModuleHeader
        title="Candidates"
        description="Candidate records owned by candidate-sourcing-service."
        actions={
          canCreate && (
            <div className="flex gap-2">
              <button
                onClick={() => setShowForm((s) => !s)}
                className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
              >
                {showForm ? 'Cancel' : 'Add Candidate'}
              </button>
              <button
                onClick={() => setShowBulkForm((s) => !s)}
                className="rounded-md border border-slate-300 px-3 py-1.5 text-sm font-medium hover:bg-slate-50"
              >
                {showBulkForm ? 'Cancel' : 'Bulk Upload'}
              </button>
            </div>
          )
        }
      />

      {showForm && (
        <form onSubmit={handleSubmit} className="mb-6 flex flex-col gap-3 rounded-lg border border-slate-200 bg-white p-4">
          <div className="grid grid-cols-2 gap-3">
            <input
              required
              type="email"
              placeholder="Email"
              value={form.email}
              onChange={(e) => setForm({ ...form, email: e.target.value })}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              placeholder="Phone"
              value={form.phone}
              onChange={(e) => setForm({ ...form, phone: e.target.value })}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              placeholder="First name"
              value={form.firstName}
              onChange={(e) => setForm({ ...form, firstName: e.target.value })}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              placeholder="Last name"
              value={form.lastName}
              onChange={(e) => setForm({ ...form, lastName: e.target.value })}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              placeholder="Location"
              value={form.location}
              onChange={(e) => setForm({ ...form, location: e.target.value })}
              className="col-span-2 rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
          </div>
          <textarea
            placeholder="Resume text"
            value={form.resumeText}
            onChange={(e) => setForm({ ...form, resumeText: e.target.value })}
            rows={3}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />

          {createMutation.isError && (
            <p className="text-sm text-red-600">{(createMutation.error as Error).message}</p>
          )}

          <button
            type="submit"
            disabled={createMutation.isPending}
            className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
          >
            {createMutation.isPending ? 'Saving…' : 'Save Candidate'}
          </button>
        </form>
      )}

      {showBulkForm && (
        <form onSubmit={handleBulkSubmit} className="mb-6 flex flex-col gap-3 rounded-lg border border-slate-200 bg-white p-4">
          <p className="text-xs text-slate-400">
            One candidate per line: <code>email,firstName,lastName,phone,experienceYears,skills</code> (phone, experienceYears, and
            skills optional — skills may contain commas). Up to 50 rows. Rows with skills or experience are scored against the
            requisition's JD automatically, same as a single "Screen" action.
          </p>
          <textarea
            required
            placeholder={'jane@example.com,Jane,Doe,9999999999,5,Java, Spring Boot, AWS\njohn@example.com,John,Smith'}
            value={bulkText}
            onChange={(e) => setBulkText(e.target.value)}
            rows={6}
            className="rounded-md border border-slate-300 px-3 py-2 font-mono text-sm focus:border-indigo-500 focus:outline-none"
          />
          <input
            required
            placeholder="Requisition ID"
            value={bulkRequisitionId}
            onChange={(e) => setBulkRequisitionId(e.target.value)}
            className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
          <label className="flex items-center gap-2 text-sm text-slate-600">
            <input type="checkbox" checked={skipDuplicates} onChange={(e) => setSkipDuplicates(e.target.checked)} />
            Skip duplicates (reuse existing candidate instead of failing the row)
          </label>

          {bulkMutation.isError && <p className="text-sm text-red-600">{(bulkMutation.error as Error).message}</p>}

          <button
            type="submit"
            disabled={bulkMutation.isPending}
            className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
          >
            {bulkMutation.isPending ? 'Uploading…' : 'Upload'}
          </button>

          {bulkResults && (
            <div className="rounded-md border border-slate-200 bg-slate-50 p-3 text-sm">
              <div className="mb-1 font-medium text-slate-900">
                {bulkResults.filter((r) => r.candidateCreated && r.applicationSubmitted).length} succeeded,{' '}
                {bulkResults.filter((r) => !r.candidateCreated || !r.applicationSubmitted).length} failed
              </div>
              <div className="flex flex-col gap-0.5">
                {bulkResults.map((r, i) => (
                  <div key={i} className="text-xs text-slate-600">
                    {r.candidateCreated && r.applicationSubmitted ? '✓' : '✗'} {r.email}
                    {r.error && <span className="text-red-600"> — {r.error}</span>}
                  </div>
                ))}
              </div>
            </div>
          )}
        </form>
      )}

      <div className="mb-4 flex gap-2">
        <button
          onClick={() => setView('all')}
          className={`rounded-md px-3 py-1.5 text-sm font-medium ${
            view === 'all' ? 'bg-indigo-50 text-indigo-700' : 'text-slate-500 hover:bg-slate-100'
          }`}
        >
          All
        </button>
        <button
          onClick={() => setView('bench')}
          className={`rounded-md px-3 py-1.5 text-sm font-medium ${
            view === 'bench' ? 'bg-indigo-50 text-indigo-700' : 'text-slate-500 hover:bg-slate-100'
          }`}
        >
          Bench
        </button>
      </div>

      {isLoading && <p className="text-slate-500">Loading…</p>}
      {error && <p className="text-red-600">Failed to load candidates.</p>}
      {candidates && candidates.length === 0 && <p className="text-slate-500">No candidates in this view.</p>}

      <div className="flex flex-col gap-2">
        {candidates?.map((c) =>
          editingId === c.id ? (
            <Card key={c.id} className="p-4">
              <form onSubmit={(e) => handleEditSubmit(e, c.id)} className="flex flex-col gap-2">
                <div className="grid grid-cols-2 gap-2">
                  <input
                    required
                    placeholder="First name"
                    value={editForm.firstName}
                    onChange={(e) => setEditForm({ ...editForm, firstName: e.target.value })}
                    className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                  />
                  <input
                    required
                    placeholder="Last name"
                    value={editForm.lastName}
                    onChange={(e) => setEditForm({ ...editForm, lastName: e.target.value })}
                    className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                  />
                  <input
                    placeholder="Phone"
                    value={editForm.phone}
                    onChange={(e) => setEditForm({ ...editForm, phone: e.target.value })}
                    className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                  />
                  <input
                    placeholder="Location"
                    value={editForm.location}
                    onChange={(e) => setEditForm({ ...editForm, location: e.target.value })}
                    className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                  />
                </div>
                {updateMutation.isError && (
                  <span className="text-sm text-red-600">{(updateMutation.error as Error).message}</span>
                )}
                <div className="flex gap-2">
                  <button
                    type="submit"
                    disabled={updateMutation.isPending}
                    className="rounded-md bg-indigo-600 px-3 py-1 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                  >
                    Save
                  </button>
                  <button
                    type="button"
                    onClick={() => setEditingId(null)}
                    className="rounded-md border border-slate-300 px-3 py-1 text-sm text-slate-600 hover:bg-slate-100"
                  >
                    Cancel
                  </button>
                </div>
              </form>
            </Card>
          ) : (
            <Card key={c.id} className="p-4">
              <div className="flex items-baseline justify-between">
                <span className="font-medium text-slate-900">
                  {c.firstName} {c.lastName}
                </span>
                <div className="flex items-center gap-3">
                  <span className="text-xs text-slate-400">{c.status}</span>
                  {canCreate && (
                    <>
                      <button
                        onClick={() => startEdit(c)}
                        className="text-xs font-medium text-indigo-600 hover:text-indigo-700"
                      >
                        Edit
                      </button>
                      <button
                        onClick={() => handleDelete(c)}
                        disabled={deleteMutation.isPending}
                        className="text-xs font-medium text-red-600 hover:text-red-700 disabled:opacity-50"
                      >
                        Delete
                      </button>
                    </>
                  )}
                </div>
              </div>
              <div className="mt-1 text-sm text-slate-500">{c.email}</div>
              {c.location && <div className="text-sm text-slate-500">{c.location}</div>}
            </Card>
          )
        )}
      </div>
    </div>
  )
}
