import { useState, type FormEvent } from 'react'
import { useAuth } from 'react-oidc-context'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { getProfileShares, markReady, shareProfile, updateResourceStage } from '../api/client'
import { useMe } from '../api/useMe'
import type { BatchResourceResponse, HtdResourceStage } from '../api/types'
import { ProfileShareRow } from './ProfileShareRow'
import { ResourceOps } from './ResourceOps'

const CAN_ASSIGN_AND_STAGE = ['SYS_ADMIN', 'RC_MANAGER', 'MENTOR']
const CAN_RFD_SHARE_DEPLOY = ['SYS_ADMIN', 'RC_MANAGER']

const STAGE_OPTIONS: HtdResourceStage[] = ['ONBOARDING', 'TRAINING', 'MOCK_EVALUATION', 'RFD', 'DEPLOYED', 'EXITED']

function short(id: string) {
  return id.slice(0, 8)
}

export function ResourceRow({ resource }: { resource: BatchResourceResponse }) {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''
  const queryClient = useQueryClient()
  const { data: myProfile } = useMe()
  const role = myProfile?.role

  const [expanded, setExpanded] = useState(false)
  const [stage, setStage] = useState<HtdResourceStage>(resource.stage)
  const [skillSummary, setSkillSummary] = useState('')
  const [rfdResourceId, setRfdResourceId] = useState<string | null>(null)
  const [showShareForm, setShowShareForm] = useState(false)
  const [demandId, setDemandId] = useState('')
  const [showOps, setShowOps] = useState(false)

  const { data: shares } = useQuery({
    queryKey: ['profileShares', rfdResourceId],
    queryFn: () => getProfileShares(token, rfdResourceId!),
    enabled: expanded && !!rfdResourceId && !!token,
  })

  const stageMutation = useMutation({
    mutationFn: () => updateResourceStage(token, resource.id, stage),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['batchResources', resource.batchId] }),
  })

  const markReadyMutation = useMutation({
    mutationFn: () => markReady(token, resource.id, skillSummary || undefined),
    onSuccess: (data) => {
      setRfdResourceId(data.id)
      queryClient.invalidateQueries({ queryKey: ['batchResources', resource.batchId] })
    },
  })

  const shareMutation = useMutation({
    mutationFn: () => shareProfile(token, rfdResourceId!, demandId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['profileShares', rfdResourceId] })
      setDemandId('')
      setShowShareForm(false)
    },
  })

  function handleShare(e: FormEvent) {
    e.preventDefault()
    shareMutation.mutate()
  }

  const canAssignAndStage = CAN_ASSIGN_AND_STAGE.includes(role ?? '')
  const canRfdShareDeploy = CAN_RFD_SHARE_DEPLOY.includes(role ?? '')
  const isReadyOrBeyond = resource.stage === 'RFD' || resource.stage === 'DEPLOYED'

  return (
    <div className="rounded-md border border-slate-200">
      <button onClick={() => setExpanded((x) => !x)} className="flex w-full items-center justify-between p-3 text-left text-sm">
        <span>Candidate {short(resource.candidateId)}</span>
        <span className="text-xs font-medium text-slate-500">{resource.stage}</span>
      </button>

      {expanded && (
        <div className="border-t border-slate-100 p-3 text-sm">
          {canAssignAndStage && (
            <div className="mb-3 flex items-center gap-2">
              <select
                value={stage}
                onChange={(e) => setStage(e.target.value as HtdResourceStage)}
                className="rounded-md border border-slate-300 px-2 py-1 text-xs"
              >
                {STAGE_OPTIONS.map((s) => (
                  <option key={s} value={s}>
                    {s}
                  </option>
                ))}
              </select>
              <button
                onClick={() => stageMutation.mutate()}
                disabled={stageMutation.isPending || stage === resource.stage}
                className="rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                Update Stage
              </button>
              {stageMutation.isError && <span className="text-xs text-red-600">{(stageMutation.error as Error).message}</span>}
            </div>
          )}

          {!isReadyOrBeyond && canRfdShareDeploy && (
            <div className="mb-3 flex items-center gap-2">
              <input
                placeholder="Skill summary (optional)"
                value={skillSummary}
                onChange={(e) => setSkillSummary(e.target.value)}
                className="flex-1 rounded-md border border-slate-300 px-2 py-1 text-xs"
              />
              <button
                onClick={() => markReadyMutation.mutate()}
                disabled={markReadyMutation.isPending}
                className="whitespace-nowrap rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                Mark Ready
              </button>
              {markReadyMutation.isError && (
                <span className="text-xs text-red-600">{(markReadyMutation.error as Error).message}</span>
              )}
            </div>
          )}

          {isReadyOrBeyond && !rfdResourceId && (
            <p className="text-xs text-slate-400">Already marked ready — reload lost the link this session.</p>
          )}

          {isReadyOrBeyond && rfdResourceId && (
            <div>
              <div className="mb-1 flex items-center justify-between">
                <h4 className="text-xs font-semibold uppercase text-slate-400">Profile Shares</h4>
                {canRfdShareDeploy && (
                  <button
                    onClick={() => setShowShareForm((s) => !s)}
                    className="text-xs font-medium text-indigo-600 hover:text-indigo-700"
                  >
                    {showShareForm ? 'Cancel' : '+ Share to Demand'}
                  </button>
                )}
              </div>

              {showShareForm && (
                <form onSubmit={handleShare} className="mb-2 flex items-center gap-2 rounded-md border border-slate-200 p-2">
                  <input
                    required
                    placeholder="Demand ID"
                    value={demandId}
                    onChange={(e) => setDemandId(e.target.value)}
                    className="flex-1 rounded-md border border-slate-300 px-2 py-1 text-xs"
                  />
                  <button
                    type="submit"
                    disabled={shareMutation.isPending}
                    className="rounded-md bg-indigo-600 px-2 py-1 text-xs font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
                  >
                    Save
                  </button>
                  {shareMutation.isError && <span className="text-xs text-red-600">{(shareMutation.error as Error).message}</span>}
                </form>
              )}

              {shares?.length === 0 && <p className="text-xs text-slate-400">Not shared with any client yet.</p>}
              <div className="flex flex-col gap-2">
                {shares?.map((s) => (
                  <ProfileShareRow key={s.id} share={s} batchId={resource.batchId} rfdResourceId={rfdResourceId} />
                ))}
              </div>
            </div>
          )}

          <div className="mt-3">
            <button
              onClick={() => setShowOps((s) => !s)}
              className="text-xs font-medium text-indigo-600 hover:text-indigo-700"
            >
              {showOps ? 'Hide Training Ops ▴' : 'Training Ops ▾'}
            </button>
            {showOps && (
              <div className="mt-2">
                <ResourceOps batchResourceId={resource.id} />
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  )
}
