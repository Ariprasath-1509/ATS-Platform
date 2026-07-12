import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  createCareerPath,
  createCertification,
  createGoal,
  createRecognition,
  createReview,
  getCareerPaths,
  getCertifications,
  getGoals,
  getRecognitions,
  getReviews,
  updateCareerPath,
  updateGoal,
} from '../api/client'
import { useMe } from '../api/useMe'
import { Card, CardContent, CardHeader, CardTitle } from '../components/ui/card'
import { ModuleHeader } from '../components/ui/module-header'

const CAN_ACCESS = ['SYS_ADMIN', 'HR_ADMIN', 'CHRO']

function short(id: string) {
  return id.slice(0, 8)
}

export function Pkg() {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const me = auth.user?.profile.sub ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()
  const canAccess = !!myProfile && CAN_ACCESS.includes(myProfile.role)

  // Goals
  const [showGoalForm, setShowGoalForm] = useState(false)
  const [goalAssociateId, setGoalAssociateId] = useState('')
  const [goalTitle, setGoalTitle] = useState('')
  const [goalQuarter, setGoalQuarter] = useState('')
  const [editingGoalId, setEditingGoalId] = useState<string | null>(null)
  const [editGoalProgress, setEditGoalProgress] = useState('')

  // Reviews
  const [showReviewForm, setShowReviewForm] = useState(false)
  const [reviewAssociateId, setReviewAssociateId] = useState('')
  const [reviewCycle, setReviewCycle] = useState('')
  const [reviewRating, setReviewRating] = useState('')
  const [reviewComments, setReviewComments] = useState('')

  // Certifications
  const [showCertForm, setShowCertForm] = useState(false)
  const [certAssociateId, setCertAssociateId] = useState('')
  const [certName, setCertName] = useState('')
  const [certIssuer, setCertIssuer] = useState('')

  // Career paths
  const [showCareerForm, setShowCareerForm] = useState(false)
  const [careerAssociateId, setCareerAssociateId] = useState('')
  const [careerTargetRole, setCareerTargetRole] = useState('')
  const [careerSkillGaps, setCareerSkillGaps] = useState('')
  const [editingCareerId, setEditingCareerId] = useState<string | null>(null)
  const [editCareerProgress, setEditCareerProgress] = useState('')

  // Recognition
  const [showRecognitionForm, setShowRecognitionForm] = useState(false)
  const [receiverId, setReceiverId] = useState('')
  const [recognitionMessage, setRecognitionMessage] = useState('')

  const { data: goals, isLoading: goalsLoading } = useQuery({
    queryKey: ['goals'],
    queryFn: () => getGoals(token),
    enabled: !!token && canAccess,
  })

  const { data: reviews, isLoading: reviewsLoading } = useQuery({
    queryKey: ['reviews'],
    queryFn: () => getReviews(token),
    enabled: !!token && canAccess,
  })

  const { data: certifications, isLoading: certsLoading } = useQuery({
    queryKey: ['certifications'],
    queryFn: () => getCertifications(token),
    enabled: !!token && canAccess,
  })

  const { data: careerPaths, isLoading: careerLoading } = useQuery({
    queryKey: ['careerPaths'],
    queryFn: () => getCareerPaths(token),
    enabled: !!token && canAccess,
  })

  const { data: recognitions, isLoading: recognitionsLoading } = useQuery({
    queryKey: ['recognitions'],
    queryFn: () => getRecognitions(token),
    enabled: !!token && canAccess,
  })

  const goalMutation = useMutation({
    mutationFn: () => createGoal(token, { associateId: goalAssociateId || undefined, ownerId: me, title: goalTitle, quarter: goalQuarter }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['goals'] })
      setGoalAssociateId('')
      setGoalTitle('')
      setGoalQuarter('')
      setShowGoalForm(false)
    },
  })

  const updateGoalMutation = useMutation({
    mutationFn: (id: string) => updateGoal(token, id, { progress: editGoalProgress ? parseInt(editGoalProgress, 10) : undefined }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['goals'] })
      setEditingGoalId(null)
      setEditGoalProgress('')
    },
  })

  const reviewMutation = useMutation({
    mutationFn: () =>
      createReview(token, {
        associateId: reviewAssociateId,
        cycle: reviewCycle,
        rating: reviewRating ? parseFloat(reviewRating) : undefined,
        comments: reviewComments || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['reviews'] })
      setReviewAssociateId('')
      setReviewCycle('')
      setReviewRating('')
      setReviewComments('')
      setShowReviewForm(false)
    },
  })

  const certMutation = useMutation({
    mutationFn: () => createCertification(token, { associateId: certAssociateId, name: certName, issuer: certIssuer || undefined }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['certifications'] })
      setCertAssociateId('')
      setCertName('')
      setCertIssuer('')
      setShowCertForm(false)
    },
  })

  const careerMutation = useMutation({
    mutationFn: () =>
      createCareerPath(token, { associateId: careerAssociateId, targetRole: careerTargetRole, skillGaps: careerSkillGaps || undefined }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['careerPaths'] })
      setCareerAssociateId('')
      setCareerTargetRole('')
      setCareerSkillGaps('')
      setShowCareerForm(false)
    },
  })

  const updateCareerMutation = useMutation({
    mutationFn: (id: string) => updateCareerPath(token, id, { progress: editCareerProgress ? parseInt(editCareerProgress, 10) : undefined }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['careerPaths'] })
      setEditingCareerId(null)
      setEditCareerProgress('')
    },
  })

  const recognitionMutation = useMutation({
    mutationFn: () => createRecognition(token, { giverId: me, receiverId, message: recognitionMessage }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['recognitions'] })
      setReceiverId('')
      setRecognitionMessage('')
      setShowRecognitionForm(false)
    },
  })

  if (!canAccess) {
    return (
      <div className="mx-auto max-w-3xl">
        <ModuleHeader title="Performance & Growth" description="Access is restricted to SYS_ADMIN, HR_ADMIN, and CHRO." />
      </div>
    )
  }

  return (
    <div className="mx-auto max-w-3xl">
      <ModuleHeader title="Performance & Growth" description="Goals, performance reviews, certifications, career paths, and recognition." />

      {/* Goals */}
      <Card className="mb-8">
        <CardHeader className="flex items-center justify-between">
          <CardTitle>Goals</CardTitle>
          <button
            onClick={() => setShowGoalForm((s) => !s)}
            className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
          >
            {showGoalForm ? 'Cancel' : 'New Goal'}
          </button>
        </CardHeader>
        <CardContent>
        {showGoalForm && (
          <form
            onSubmit={(e: FormEvent) => {
              e.preventDefault()
              goalMutation.mutate()
            }}
            className="mb-3 flex flex-col gap-2 rounded-lg border border-slate-200 bg-white p-4"
          >
            <input
              placeholder="Associate ID (optional)"
              value={goalAssociateId}
              onChange={(e) => setGoalAssociateId(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              placeholder="Title"
              value={goalTitle}
              onChange={(e) => setGoalTitle(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              placeholder="Quarter (e.g. 2026-Q3)"
              value={goalQuarter}
              onChange={(e) => setGoalQuarter(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            {goalMutation.isError && <p className="text-sm text-red-600">{(goalMutation.error as Error).message}</p>}
            <button
              type="submit"
              disabled={goalMutation.isPending}
              className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              {goalMutation.isPending ? 'Saving…' : 'Create Goal'}
            </button>
          </form>
        )}
        {goalsLoading && <p className="text-sm text-slate-500">Loading…</p>}
        {goals?.length === 0 && <p className="text-sm text-slate-400">No goals yet.</p>}
        <div className="flex flex-col gap-2">
          {goals?.map((g) => (
            <div key={g.id} className="rounded-lg border border-slate-200 bg-white p-3 text-sm">
              <div className="flex items-center justify-between">
                <span className="font-medium">{g.title}</span>
                <span className="text-xs text-slate-500">
                  {g.status} · {g.progress}%
                </span>
              </div>
              <div className="text-xs text-slate-400">
                {g.quarter} {g.associateId && `· Associate ${short(g.associateId)}`}
              </div>
              {editingGoalId === g.id ? (
                <div className="mt-2 flex items-center gap-2">
                  <input
                    type="number"
                    placeholder="Progress %"
                    value={editGoalProgress}
                    onChange={(e) => setEditGoalProgress(e.target.value)}
                    className="w-24 rounded-md border border-slate-300 px-2 py-1 text-xs"
                  />
                  <button
                    onClick={() => updateGoalMutation.mutate(g.id)}
                    disabled={updateGoalMutation.isPending}
                    className="rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                  >
                    Save
                  </button>
                </div>
              ) : (
                <button
                  onClick={() => {
                    setEditingGoalId(g.id)
                    setEditGoalProgress(String(g.progress))
                  }}
                  className="mt-1 text-xs font-medium text-indigo-600 hover:text-indigo-700"
                >
                  Edit Progress
                </button>
              )}
            </div>
          ))}
        </div>
        </CardContent>
      </Card>

      {/* Performance Reviews */}
      <Card className="mb-8">
        <CardHeader className="flex items-center justify-between">
          <CardTitle>Performance Reviews</CardTitle>
          <button
            onClick={() => setShowReviewForm((s) => !s)}
            className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
          >
            {showReviewForm ? 'Cancel' : 'New Review'}
          </button>
        </CardHeader>
        <CardContent>
        {showReviewForm && (
          <form
            onSubmit={(e: FormEvent) => {
              e.preventDefault()
              reviewMutation.mutate()
            }}
            className="mb-3 flex flex-col gap-2 rounded-lg border border-slate-200 bg-white p-4"
          >
            <input
              required
              placeholder="Associate ID"
              value={reviewAssociateId}
              onChange={(e) => setReviewAssociateId(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              placeholder="Cycle (e.g. 2026-H1)"
              value={reviewCycle}
              onChange={(e) => setReviewCycle(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              type="number"
              step="0.1"
              placeholder="Rating (optional)"
              value={reviewRating}
              onChange={(e) => setReviewRating(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <textarea
              placeholder="Comments (optional)"
              value={reviewComments}
              onChange={(e) => setReviewComments(e.target.value)}
              rows={2}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            {reviewMutation.isError && <p className="text-sm text-red-600">{(reviewMutation.error as Error).message}</p>}
            <button
              type="submit"
              disabled={reviewMutation.isPending}
              className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              {reviewMutation.isPending ? 'Saving…' : 'Create Review'}
            </button>
          </form>
        )}
        {reviewsLoading && <p className="text-sm text-slate-500">Loading…</p>}
        {reviews?.length === 0 && <p className="text-sm text-slate-400">No reviews yet.</p>}
        <div className="flex flex-col gap-2">
          {reviews?.map((r) => (
            <div key={r.id} className="rounded-lg border border-slate-200 bg-white p-3 text-sm">
              <div className="flex items-center justify-between">
                <span className="font-medium">Associate {short(r.associateId)}</span>
                <span className="text-xs text-slate-500">{r.status}</span>
              </div>
              <div className="text-xs text-slate-400">
                {r.cycle} {r.rating != null && `· rating ${r.rating}`} {r.comments && `· ${r.comments}`}
              </div>
            </div>
          ))}
        </div>
        </CardContent>
      </Card>

      {/* Certifications */}
      <Card className="mb-8">
        <CardHeader className="flex items-center justify-between">
          <CardTitle>Certifications</CardTitle>
          <button
            onClick={() => setShowCertForm((s) => !s)}
            className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
          >
            {showCertForm ? 'Cancel' : 'New Certification'}
          </button>
        </CardHeader>
        <CardContent>
        {showCertForm && (
          <form
            onSubmit={(e: FormEvent) => {
              e.preventDefault()
              certMutation.mutate()
            }}
            className="mb-3 flex flex-col gap-2 rounded-lg border border-slate-200 bg-white p-4"
          >
            <input
              required
              placeholder="Associate ID"
              value={certAssociateId}
              onChange={(e) => setCertAssociateId(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              placeholder="Certification name"
              value={certName}
              onChange={(e) => setCertName(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              placeholder="Issuer (optional)"
              value={certIssuer}
              onChange={(e) => setCertIssuer(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            {certMutation.isError && <p className="text-sm text-red-600">{(certMutation.error as Error).message}</p>}
            <button
              type="submit"
              disabled={certMutation.isPending}
              className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              {certMutation.isPending ? 'Saving…' : 'Create Certification'}
            </button>
          </form>
        )}
        {certsLoading && <p className="text-sm text-slate-500">Loading…</p>}
        {certifications?.length === 0 && <p className="text-sm text-slate-400">No certifications yet.</p>}
        <div className="flex flex-col gap-2">
          {certifications?.map((c) => (
            <div key={c.id} className="rounded-lg border border-slate-200 bg-white p-3 text-sm">
              <div className="flex items-center justify-between">
                <span className="font-medium">{c.name}</span>
                <span className="text-xs text-slate-500">{c.status}</span>
              </div>
              <div className="text-xs text-slate-400">
                Associate {short(c.associateId)} {c.issuer && `· ${c.issuer}`} {c.validUntil && `· valid until ${c.validUntil}`}
              </div>
            </div>
          ))}
        </div>
        </CardContent>
      </Card>

      {/* Career Paths */}
      <Card className="mb-8">
        <CardHeader className="flex items-center justify-between">
          <CardTitle>Career Paths</CardTitle>
          <button
            onClick={() => setShowCareerForm((s) => !s)}
            className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
          >
            {showCareerForm ? 'Cancel' : 'New Career Path'}
          </button>
        </CardHeader>
        <CardContent>
        {showCareerForm && (
          <form
            onSubmit={(e: FormEvent) => {
              e.preventDefault()
              careerMutation.mutate()
            }}
            className="mb-3 flex flex-col gap-2 rounded-lg border border-slate-200 bg-white p-4"
          >
            <input
              required
              placeholder="Associate ID"
              value={careerAssociateId}
              onChange={(e) => setCareerAssociateId(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              required
              placeholder="Target role"
              value={careerTargetRole}
              onChange={(e) => setCareerTargetRole(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              placeholder="Skill gaps (optional)"
              value={careerSkillGaps}
              onChange={(e) => setCareerSkillGaps(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            {careerMutation.isError && <p className="text-sm text-red-600">{(careerMutation.error as Error).message}</p>}
            <button
              type="submit"
              disabled={careerMutation.isPending}
              className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              {careerMutation.isPending ? 'Saving…' : 'Create Career Path'}
            </button>
          </form>
        )}
        {careerLoading && <p className="text-sm text-slate-500">Loading…</p>}
        {careerPaths?.length === 0 && <p className="text-sm text-slate-400">No career paths yet.</p>}
        <div className="flex flex-col gap-2">
          {careerPaths?.map((c) => (
            <div key={c.id} className="rounded-lg border border-slate-200 bg-white p-3 text-sm">
              <div className="flex items-center justify-between">
                <span className="font-medium">{c.targetRole}</span>
                <span className="text-xs text-slate-500">{c.progress}%</span>
              </div>
              <div className="text-xs text-slate-400">
                Associate {short(c.associateId)} {c.skillGaps && `· Gaps: ${c.skillGaps}`}
              </div>
              {editingCareerId === c.id ? (
                <div className="mt-2 flex items-center gap-2">
                  <input
                    type="number"
                    placeholder="Progress %"
                    value={editCareerProgress}
                    onChange={(e) => setEditCareerProgress(e.target.value)}
                    className="w-24 rounded-md border border-slate-300 px-2 py-1 text-xs"
                  />
                  <button
                    onClick={() => updateCareerMutation.mutate(c.id)}
                    disabled={updateCareerMutation.isPending}
                    className="rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                  >
                    Save
                  </button>
                </div>
              ) : (
                <button
                  onClick={() => {
                    setEditingCareerId(c.id)
                    setEditCareerProgress(String(c.progress))
                  }}
                  className="mt-1 text-xs font-medium text-indigo-600 hover:text-indigo-700"
                >
                  Edit Progress
                </button>
              )}
            </div>
          ))}
        </div>
        </CardContent>
      </Card>

      {/* Recognition */}
      <Card>
        <CardHeader className="flex items-center justify-between">
          <CardTitle>Recognition</CardTitle>
          <button
            onClick={() => setShowRecognitionForm((s) => !s)}
            className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
          >
            {showRecognitionForm ? 'Cancel' : 'Give Recognition'}
          </button>
        </CardHeader>
        <CardContent>
        {showRecognitionForm && (
          <form
            onSubmit={(e: FormEvent) => {
              e.preventDefault()
              recognitionMutation.mutate()
            }}
            className="mb-3 flex flex-col gap-2 rounded-lg border border-slate-200 bg-white p-4"
          >
            <input
              required
              placeholder="Receiver ID"
              value={receiverId}
              onChange={(e) => setReceiverId(e.target.value)}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <textarea
              required
              placeholder="Message"
              value={recognitionMessage}
              onChange={(e) => setRecognitionMessage(e.target.value)}
              rows={2}
              className="rounded-md border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            {recognitionMutation.isError && <p className="text-sm text-red-600">{(recognitionMutation.error as Error).message}</p>}
            <button
              type="submit"
              disabled={recognitionMutation.isPending}
              className="self-start rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              {recognitionMutation.isPending ? 'Saving…' : 'Send Recognition'}
            </button>
          </form>
        )}
        {recognitionsLoading && <p className="text-sm text-slate-500">Loading…</p>}
        {recognitions?.length === 0 && <p className="text-sm text-slate-400">No recognition given yet.</p>}
        <div className="flex flex-col gap-2">
          {recognitions?.map((r) => (
            <div key={r.id} className="rounded-lg border border-slate-200 bg-white p-3 text-sm">
              <div className="flex items-center justify-between">
                <span className="font-medium">
                  {short(r.giverId)} → {short(r.receiverId)}
                </span>
                <span className="text-xs text-slate-500">{r.points} pts</span>
              </div>
              <div className="text-xs text-slate-400">{r.message}</div>
            </div>
          ))}
        </div>
        </CardContent>
      </Card>
    </div>
  )
}
