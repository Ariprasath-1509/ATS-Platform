import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  addResourceDocument,
  completeChecklistItem,
  createChecklistItem,
  createResumeMilestone,
  finalizeResumeMilestone,
  getChecklistItems,
  getHtdInterviewEvaluations,
  getMockEvaluations,
  getResourceDocuments,
  getResumeMilestone,
  getTrainingRecords,
  recordHtdEvaluation,
  recordMockEvaluation,
  recordTraining,
} from '../api/client'
import { useMe } from '../api/useMe'
import type { AttendanceStatus, DocumentType, InterviewRecommendation } from '../api/types'

const CAN_MOCK_EVAL = ['SYS_ADMIN', 'MENTOR']
const CAN_CHECKLIST = ['SYS_ADMIN', 'MENTOR']
const CAN_TRAINING = ['SYS_ADMIN', 'MENTOR']
const CAN_INTERVIEW_EVAL = ['SYS_ADMIN', 'MENTOR']
const CAN_DOCUMENT = ['SYS_ADMIN', 'RC_MANAGER', 'MENTOR']
const CAN_MILESTONE = ['SYS_ADMIN', 'MENTOR']

const ATTENDANCE_OPTIONS: AttendanceStatus[] = ['PRESENT', 'ABSENT', 'EXCUSED']
const RECOMMENDATION_OPTIONS: InterviewRecommendation[] = ['PASS', 'FAIL', 'HOLD']
const DOCUMENT_TYPE_OPTIONS: DocumentType[] = ['RESUME', 'ID_PROOF', 'OFFER_LETTER', 'CERTIFICATE', 'OTHER']

export function ResourceOps({ batchResourceId }: { batchResourceId: string }) {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const me = auth.user?.profile.sub ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()
  const role = myProfile?.role

  const canMockEval = CAN_MOCK_EVAL.includes(role ?? '')
  const canChecklist = CAN_CHECKLIST.includes(role ?? '')
  const canTraining = CAN_TRAINING.includes(role ?? '')
  const canInterviewEval = CAN_INTERVIEW_EVAL.includes(role ?? '')
  const canDocument = CAN_DOCUMENT.includes(role ?? '')
  const canMilestone = CAN_MILESTONE.includes(role ?? '')

  // Mock evaluations
  const [showMockForm, setShowMockForm] = useState(false)
  const [mockNumber, setMockNumber] = useState('')
  const [mockScore, setMockScore] = useState('')
  const [mockFeedback, setMockFeedback] = useState('')

  const { data: mockEvaluations } = useQuery({
    queryKey: ['mockEvaluations', batchResourceId],
    queryFn: () => getMockEvaluations(token, batchResourceId),
    enabled: !!token,
  })

  const mockMutation = useMutation({
    mutationFn: () =>
      recordMockEvaluation(token, {
        batchResourceId,
        mockNumber: parseInt(mockNumber, 10),
        evaluatorId: me,
        score: mockScore ? parseFloat(mockScore) : undefined,
        feedback: mockFeedback || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['mockEvaluations', batchResourceId] })
      setMockNumber('')
      setMockScore('')
      setMockFeedback('')
      setShowMockForm(false)
    },
  })

  // Checklist
  const [showChecklistForm, setShowChecklistForm] = useState(false)
  const [itemName, setItemName] = useState('')

  const { data: checklistItems } = useQuery({
    queryKey: ['checklistItems', batchResourceId],
    queryFn: () => getChecklistItems(token, batchResourceId),
    enabled: !!token,
  })

  const checklistMutation = useMutation({
    mutationFn: () => createChecklistItem(token, { batchResourceId, itemName }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['checklistItems', batchResourceId] })
      setItemName('')
      setShowChecklistForm(false)
    },
  })

  const completeMutation = useMutation({
    mutationFn: (id: string) => completeChecklistItem(token, id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['checklistItems', batchResourceId] }),
  })

  // Training records
  const [showTrainingForm, setShowTrainingForm] = useState(false)
  const [trainingDate, setTrainingDate] = useState('')
  const [topic, setTopic] = useState('')
  const [attendanceStatus, setAttendanceStatus] = useState<AttendanceStatus | ''>('')
  const [trainingScore, setTrainingScore] = useState('')

  const { data: trainingRecords } = useQuery({
    queryKey: ['trainingRecords', batchResourceId],
    queryFn: () => getTrainingRecords(token, batchResourceId),
    enabled: !!token,
  })

  const trainingMutation = useMutation({
    mutationFn: () =>
      recordTraining(token, {
        batchResourceId,
        trainingDate,
        topic: topic || undefined,
        attendanceStatus: attendanceStatus || undefined,
        score: trainingScore ? parseFloat(trainingScore) : undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['trainingRecords', batchResourceId] })
      setTrainingDate('')
      setTopic('')
      setAttendanceStatus('')
      setTrainingScore('')
      setShowTrainingForm(false)
    },
  })

  // Interview evaluations
  const [showEvalForm, setShowEvalForm] = useState(false)
  const [round, setRound] = useState('')
  const [evalScore, setEvalScore] = useState('')
  const [evalFeedback, setEvalFeedback] = useState('')
  const [recommendation, setRecommendation] = useState<InterviewRecommendation | ''>('')

  const { data: interviewEvaluations } = useQuery({
    queryKey: ['htdInterviewEvaluations', batchResourceId],
    queryFn: () => getHtdInterviewEvaluations(token, batchResourceId),
    enabled: !!token,
  })

  const evalMutation = useMutation({
    mutationFn: () =>
      recordHtdEvaluation(token, {
        batchResourceId,
        round: parseInt(round, 10),
        evaluatorId: me,
        score: evalScore ? parseFloat(evalScore) : undefined,
        feedback: evalFeedback || undefined,
        recommendation: recommendation || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['htdInterviewEvaluations', batchResourceId] })
      setRound('')
      setEvalScore('')
      setEvalFeedback('')
      setRecommendation('')
      setShowEvalForm(false)
    },
  })

  // Resource documents
  const [showDocForm, setShowDocForm] = useState(false)
  const [documentType, setDocumentType] = useState<DocumentType>('RESUME')
  const [fileReference, setFileReference] = useState('')

  const { data: documents } = useQuery({
    queryKey: ['resourceDocuments', batchResourceId],
    queryFn: () => getResourceDocuments(token, batchResourceId),
    enabled: !!token,
  })

  const docMutation = useMutation({
    mutationFn: () => addResourceDocument(token, { batchResourceId, documentType, fileReference, uploadedById: me }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['resourceDocuments', batchResourceId] })
      setFileReference('')
      setDocumentType('RESUME')
      setShowDocForm(false)
    },
  })

  // Resume milestone
  const [milestoneNotes, setMilestoneNotes] = useState('')

  const { data: milestone } = useQuery({
    queryKey: ['resumeMilestone', batchResourceId],
    queryFn: () => getResumeMilestone(token, batchResourceId),
    enabled: !!token,
  })

  const createMilestoneMutation = useMutation({
    mutationFn: () => createResumeMilestone(token, { batchResourceId, notes: milestoneNotes || undefined }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['resumeMilestone', batchResourceId] })
      setMilestoneNotes('')
    },
  })

  const finalizeMilestoneMutation = useMutation({
    mutationFn: (id: string) => finalizeResumeMilestone(token, id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['resumeMilestone', batchResourceId] }),
  })

  return (
    <div className="flex flex-col gap-4 rounded-md border border-slate-200 p-3 text-xs">
      {/* Mock Evaluations */}
      <div>
        <div className="mb-1 flex items-center justify-between">
          <h4 className="font-semibold uppercase text-slate-400">Mock Evaluations</h4>
          {canMockEval && (
            <button onClick={() => setShowMockForm((s) => !s)} className="font-medium text-indigo-600 hover:text-indigo-700">
              {showMockForm ? 'Cancel' : '+ Record'}
            </button>
          )}
        </div>
        {showMockForm && (
          <form
            onSubmit={(e) => {
              e.preventDefault()
              mockMutation.mutate()
            }}
            className="mb-2 flex flex-col gap-2 rounded-md border border-slate-200 p-2"
          >
            <input
              required
              type="number"
              placeholder="Mock #"
              value={mockNumber}
              onChange={(e) => setMockNumber(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1"
            />
            <input
              type="number"
              step="0.01"
              placeholder="Score (optional)"
              value={mockScore}
              onChange={(e) => setMockScore(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1"
            />
            <input
              placeholder="Feedback (optional)"
              value={mockFeedback}
              onChange={(e) => setMockFeedback(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1"
            />
            {mockMutation.isError && <span className="text-red-600">{(mockMutation.error as Error).message}</span>}
            <button
              type="submit"
              disabled={mockMutation.isPending}
              className="self-start rounded-md bg-indigo-600 px-2 py-1 font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              Save
            </button>
          </form>
        )}
        {mockEvaluations?.length === 0 && <p className="text-slate-400">No mock evaluations yet.</p>}
        <div className="flex flex-col gap-1">
          {mockEvaluations?.map((m) => (
            <div key={m.id} className="rounded-md border border-slate-200 p-2">
              Mock #{m.mockNumber} — score {m.score ?? '—'} {m.feedback && `— ${m.feedback}`}
            </div>
          ))}
        </div>
      </div>

      {/* Onboarding Checklist */}
      <div>
        <div className="mb-1 flex items-center justify-between">
          <h4 className="font-semibold uppercase text-slate-400">Onboarding Checklist</h4>
          {canChecklist && (
            <button
              onClick={() => setShowChecklistForm((s) => !s)}
              className="font-medium text-indigo-600 hover:text-indigo-700"
            >
              {showChecklistForm ? 'Cancel' : '+ Add Item'}
            </button>
          )}
        </div>
        {showChecklistForm && (
          <form
            onSubmit={(e) => {
              e.preventDefault()
              checklistMutation.mutate()
            }}
            className="mb-2 flex items-center gap-2 rounded-md border border-slate-200 p-2"
          >
            <input
              required
              placeholder="Item name"
              value={itemName}
              onChange={(e) => setItemName(e.target.value)}
              className="flex-1 rounded-md border border-slate-300 px-2 py-1"
            />
            <button
              type="submit"
              disabled={checklistMutation.isPending}
              className="rounded-md bg-indigo-600 px-2 py-1 font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              Save
            </button>
            {checklistMutation.isError && (
              <span className="text-red-600">{(checklistMutation.error as Error).message}</span>
            )}
          </form>
        )}
        {checklistItems?.length === 0 && <p className="text-slate-400">No checklist items yet.</p>}
        <div className="flex flex-col gap-1">
          {checklistItems?.map((item) => (
            <div key={item.id} className="flex items-center justify-between rounded-md border border-slate-200 p-2">
              <span className={item.complete ? 'text-slate-400 line-through' : ''}>{item.itemName}</span>
              {!item.complete && canChecklist ? (
                <button
                  onClick={() => completeMutation.mutate(item.id)}
                  disabled={completeMutation.isPending}
                  className="font-medium text-indigo-600 hover:text-indigo-700 disabled:opacity-50"
                >
                  Mark Complete
                </button>
              ) : (
                <span className="text-slate-400">{item.complete ? 'Done' : 'Pending'}</span>
              )}
            </div>
          ))}
        </div>
      </div>

      {/* Training Records */}
      <div>
        <div className="mb-1 flex items-center justify-between">
          <h4 className="font-semibold uppercase text-slate-400">Training Records</h4>
          {canTraining && (
            <button
              onClick={() => setShowTrainingForm((s) => !s)}
              className="font-medium text-indigo-600 hover:text-indigo-700"
            >
              {showTrainingForm ? 'Cancel' : '+ Record'}
            </button>
          )}
        </div>
        {showTrainingForm && (
          <form
            onSubmit={(e) => {
              e.preventDefault()
              trainingMutation.mutate()
            }}
            className="mb-2 flex flex-col gap-2 rounded-md border border-slate-200 p-2"
          >
            <input
              required
              type="date"
              value={trainingDate}
              onChange={(e) => setTrainingDate(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1"
            />
            <input
              placeholder="Topic (optional)"
              value={topic}
              onChange={(e) => setTopic(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1"
            />
            <select
              value={attendanceStatus}
              onChange={(e) => setAttendanceStatus(e.target.value as AttendanceStatus | '')}
              className="rounded-md border border-slate-300 px-2 py-1"
            >
              <option value="">Attendance (optional)</option>
              {ATTENDANCE_OPTIONS.map((a) => (
                <option key={a} value={a}>
                  {a}
                </option>
              ))}
            </select>
            <input
              type="number"
              step="0.01"
              placeholder="Score (optional)"
              value={trainingScore}
              onChange={(e) => setTrainingScore(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1"
            />
            {trainingMutation.isError && <span className="text-red-600">{(trainingMutation.error as Error).message}</span>}
            <button
              type="submit"
              disabled={trainingMutation.isPending}
              className="self-start rounded-md bg-indigo-600 px-2 py-1 font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              Save
            </button>
          </form>
        )}
        {trainingRecords?.length === 0 && <p className="text-slate-400">No training records yet.</p>}
        <div className="flex flex-col gap-1">
          {trainingRecords?.map((r) => (
            <div key={r.id} className="rounded-md border border-slate-200 p-2">
              {r.trainingDate} {r.topic && `— ${r.topic}`} {r.attendanceStatus && `— ${r.attendanceStatus}`}{' '}
              {r.score != null && `— score ${r.score}`}
            </div>
          ))}
        </div>
      </div>

      {/* Interview Evaluations */}
      <div>
        <div className="mb-1 flex items-center justify-between">
          <h4 className="font-semibold uppercase text-slate-400">Interview Evaluations</h4>
          {canInterviewEval && (
            <button onClick={() => setShowEvalForm((s) => !s)} className="font-medium text-indigo-600 hover:text-indigo-700">
              {showEvalForm ? 'Cancel' : '+ Record'}
            </button>
          )}
        </div>
        {showEvalForm && (
          <form
            onSubmit={(e) => {
              e.preventDefault()
              evalMutation.mutate()
            }}
            className="mb-2 flex flex-col gap-2 rounded-md border border-slate-200 p-2"
          >
            <input
              required
              type="number"
              placeholder="Round"
              value={round}
              onChange={(e) => setRound(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1"
            />
            <input
              type="number"
              step="0.01"
              placeholder="Score (optional)"
              value={evalScore}
              onChange={(e) => setEvalScore(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1"
            />
            <input
              placeholder="Feedback (optional)"
              value={evalFeedback}
              onChange={(e) => setEvalFeedback(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1"
            />
            <select
              value={recommendation}
              onChange={(e) => setRecommendation(e.target.value as InterviewRecommendation | '')}
              className="rounded-md border border-slate-300 px-2 py-1"
            >
              <option value="">Recommendation (optional)</option>
              {RECOMMENDATION_OPTIONS.map((r) => (
                <option key={r} value={r}>
                  {r}
                </option>
              ))}
            </select>
            {evalMutation.isError && <span className="text-red-600">{(evalMutation.error as Error).message}</span>}
            <button
              type="submit"
              disabled={evalMutation.isPending}
              className="self-start rounded-md bg-indigo-600 px-2 py-1 font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              Save
            </button>
          </form>
        )}
        {interviewEvaluations?.length === 0 && <p className="text-slate-400">No interview evaluations yet.</p>}
        <div className="flex flex-col gap-1">
          {interviewEvaluations?.map((e) => (
            <div key={e.id} className="rounded-md border border-slate-200 p-2">
              Round {e.round} — score {e.score ?? '—'} {e.recommendation && `— ${e.recommendation}`}
            </div>
          ))}
        </div>
      </div>

      {/* Resource Documents */}
      <div>
        <div className="mb-1 flex items-center justify-between">
          <h4 className="font-semibold uppercase text-slate-400">Resource Documents</h4>
          {canDocument && (
            <button onClick={() => setShowDocForm((s) => !s)} className="font-medium text-indigo-600 hover:text-indigo-700">
              {showDocForm ? 'Cancel' : '+ Add'}
            </button>
          )}
        </div>
        {showDocForm && (
          <form
            onSubmit={(e) => {
              e.preventDefault()
              docMutation.mutate()
            }}
            className="mb-2 flex flex-col gap-2 rounded-md border border-slate-200 p-2"
          >
            <select
              value={documentType}
              onChange={(e) => setDocumentType(e.target.value as DocumentType)}
              className="rounded-md border border-slate-300 px-2 py-1"
            >
              {DOCUMENT_TYPE_OPTIONS.map((d) => (
                <option key={d} value={d}>
                  {d}
                </option>
              ))}
            </select>
            <input
              required
              placeholder="File reference"
              value={fileReference}
              onChange={(e) => setFileReference(e.target.value)}
              className="rounded-md border border-slate-300 px-2 py-1"
            />
            {docMutation.isError && <span className="text-red-600">{(docMutation.error as Error).message}</span>}
            <button
              type="submit"
              disabled={docMutation.isPending}
              className="self-start rounded-md bg-indigo-600 px-2 py-1 font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              Save
            </button>
          </form>
        )}
        {documents?.length === 0 && <p className="text-slate-400">No documents yet.</p>}
        <div className="flex flex-col gap-1">
          {documents?.map((d) => (
            <div key={d.id} className="rounded-md border border-slate-200 p-2">
              {d.documentType} — {d.fileReference}
            </div>
          ))}
        </div>
      </div>

      {/* Resume Milestone */}
      <div>
        <h4 className="mb-1 font-semibold uppercase text-slate-400">Resume Milestone</h4>
        {!milestone && canMilestone && (
          <form
            onSubmit={(e) => {
              e.preventDefault()
              createMilestoneMutation.mutate()
            }}
            className="flex items-center gap-2 rounded-md border border-slate-200 p-2"
          >
            <input
              placeholder="Notes (optional)"
              value={milestoneNotes}
              onChange={(e) => setMilestoneNotes(e.target.value)}
              className="flex-1 rounded-md border border-slate-300 px-2 py-1"
            />
            <button
              type="submit"
              disabled={createMilestoneMutation.isPending}
              className="rounded-md bg-indigo-600 px-2 py-1 font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              Create
            </button>
            {createMilestoneMutation.isError && (
              <span className="text-red-600">{(createMilestoneMutation.error as Error).message}</span>
            )}
          </form>
        )}
        {!milestone && !canMilestone && <p className="text-slate-400">No resume milestone yet.</p>}
        {milestone && (
          <div className="flex items-center justify-between rounded-md border border-slate-200 p-2">
            <div>
              <div>{milestone.notes || 'No notes'}</div>
              <div className="text-slate-400">{milestone.finalized ? `Finalized ${milestone.finalizedAt}` : 'Not finalized'}</div>
            </div>
            {!milestone.finalized && canMilestone && (
              <button
                onClick={() => finalizeMilestoneMutation.mutate(milestone.id)}
                disabled={finalizeMilestoneMutation.isPending}
                className="font-medium text-indigo-600 hover:text-indigo-700 disabled:opacity-50"
              >
                Finalize
              </button>
            )}
          </div>
        )}
      </div>
    </div>
  )
}
