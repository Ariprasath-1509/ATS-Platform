import type {
  ActionItemResponse,
  ActionItemStatus,
  AddDocumentRequest,
  AllocationResponse,
  ApplicationHistoryResponse,
  ApplicationResponse,
  ClientReviewStatus,
  AppUserResponse,
  AssignTeamRequest,
  AssociateResponse,
  AttendanceStatus,
  BatchResourceResponse,
  BatchResponse,
  BgvCaseResponse,
  BgvCheckResponse,
  BgvCheckStatus,
  BulkCreateCandidatesRequest,
  BulkCreateCandidatesResponse,
  CandidateResponse,
  CandidateSearchResult,
  CareerPathResponse,
  CertificationResponse,
  ChecklistItemResponse,
  ClientDemandResponse,
  ClientResponse,
  CandidateMatch,
  CompleteInterviewRequest,
  CostCenterResponse,
  CostPerHire,
  CreateActionItemRequest,
  CreateAllocationRequest,
  CreateBatchRequest,
  CreateCandidateRequest,
  CreateCareerPathRequest,
  CreateCertificationRequest,
  CreateChecklistItemRequest,
  CreateClientRequest,
  CreateCostCenterRequest,
  CreateGoalRequest,
  CreateLookupProjectRequest,
  CreateMilestoneRequest,
  CreateOfferRequest,
  CreateOrganizationRequest,
  CreateProjectRequest,
  CreateRecognitionRequest,
  CreateRequisitionRequest,
  CreateRetrospectiveRequest,
  CreateReviewRequest,
  CreateRoleTaxonomyRequest,
  CreateScrumTeamRequest,
  CreateTalentPoolRequest,
  CreateTaskRequest,
  CreateUserRequest,
  DeploymentRecordResponse,
  FunnelStage,
  GoalResponse,
  HireQualityBand,
  HtdBatchStatus,
  HtdDocumentResponse,
  HtdInterviewEvaluationResponse,
  HtdInterviewScheduleResponse,
  HtdResourceStage,
  InterviewResponse,
  LookupProjectResponse,
  MeResponse,
  MockEvaluationResponse,
  NotificationResponse,
  OfferResponse,
  OnboardingTaskStatus,
  OrganizationResponse,
  PerformanceReviewResponse,
  ProfileShareResponse,
  ProfileShareStatus,
  RaiseDemandRequest,
  RecognitionResponse,
  RecordHtdEvaluationRequest,
  RecordMockEvaluationRequest,
  RecordTrainingRequest,
  RequisitionResponse,
  RequisitionStatus,
  ResumeMilestoneResponse,
  RetrospectiveResponse,
  RfdResourceResponse,
  RoleTaxonomyResponse,
  ScheduleHtdInterviewRequest,
  ScheduleInterviewRequest,
  ScreenApplicationRequest,
  ScreeningResult,
  SearchByJdRequest,
  ProjectResponse,
  ScrumTeamResponse,
  SubmitApplicationRequest,
  TalentPoolMemberResponse,
  TalentPoolResponse,
  TaskResponse,
  TrainingRecordResponse,
  UpdateAllocationRequest,
  UpdateCandidateRequest,
  UpdateCareerPathRequest,
  UpdateClientRequest,
  UpdateCostCenterRequest,
  UpdateGoalRequest,
  UpdateInterviewRequest,
  UpdateLookupProjectRequest,
  UpdateOfferRequest,
  UpdateOrganizationRequest,
  UpdateRequisitionRequest,
  UpdateRoleTaxonomyRequest,
  UpdateStatusRequest,
  UpdateTalentPoolRequest,
  UpdateTaskRequest,
  UpdateUserRequest,
} from './types'

const GATEWAY_URL = import.meta.env.VITE_GATEWAY_URL ?? 'http://localhost:8085'

async function apiFetch<T>(path: string, token: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${GATEWAY_URL}${path}`, {
    ...init,
    headers: {
      ...init?.headers,
      Authorization: `Bearer ${token}`,
      ...(init?.body ? { 'Content-Type': 'application/json' } : {}),
    },
  })

  if (!response.ok) {
    // Every service's GlobalExceptionHandler responds with {"error": "..."} —
    // surface that instead of a bare status code where the backend gave us one.
    let message = `${init?.method ?? 'GET'} ${path} failed: ${response.status}`
    try {
      const body = await response.json()
      if (body?.error) message = body.error
    } catch {
      // response body wasn't JSON — fall back to the generic message above
    }
    throw new Error(message)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return response.json() as Promise<T>
}

export function getMe(token: string) {
  return apiFetch<MeResponse>('/api/identity/me', token)
}

export function getFunnel(token: string) {
  return apiFetch<FunnelStage[]>('/api/analytics/funnel', token)
}

export function getHireQuality(token: string) {
  return apiFetch<HireQualityBand[]>('/api/analytics/hire-quality', token)
}

export function getCostPerHire(token: string) {
  return apiFetch<CostPerHire>('/api/analytics/cost-per-hire', token)
}

export function getNotifications(token: string) {
  return apiFetch<NotificationResponse[]>('/api/notifications', token)
}

export function markNotificationRead(token: string, id: string) {
  return apiFetch<NotificationResponse>(`/api/notifications/${id}/read`, token, { method: 'PATCH' })
}

export function searchCandidates(token: string, params: { q?: string; location?: string; status?: string }) {
  const query = new URLSearchParams()
  if (params.q) query.set('q', params.q)
  if (params.location) query.set('location', params.location)
  if (params.status) query.set('status', params.status)
  const qs = query.toString()
  return apiFetch<CandidateSearchResult[]>(`/api/search/candidates${qs ? `?${qs}` : ''}`, token)
}

export function getCandidates(token: string) {
  return apiFetch<CandidateResponse[]>('/api/sourcing/candidates', token)
}

export function getBench(token: string) {
  return apiFetch<CandidateResponse[]>('/api/sourcing/candidates/bench', token)
}

export function searchCandidatesByJd(token: string, payload: SearchByJdRequest) {
  return apiFetch<CandidateMatch[]>('/api/sourcing/candidates/search-by-jd', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function createCandidate(token: string, payload: CreateCandidateRequest) {
  return apiFetch<CandidateResponse>('/api/sourcing/candidates', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function createCandidatesBulk(token: string, payload: BulkCreateCandidatesRequest) {
  return apiFetch<BulkCreateCandidatesResponse>('/api/sourcing/candidates/bulk', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function deleteCandidate(token: string, id: string) {
  return apiFetch<void>(`/api/sourcing/candidates/${id}`, token, { method: 'DELETE' })
}

export function updateCandidate(token: string, id: string, payload: UpdateCandidateRequest) {
  return apiFetch<CandidateResponse>(`/api/sourcing/candidates/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function getTalentPools(token: string) {
  return apiFetch<TalentPoolResponse[]>('/api/sourcing/pools', token)
}

export function createTalentPool(token: string, payload: CreateTalentPoolRequest) {
  return apiFetch<TalentPoolResponse>('/api/sourcing/pools', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getTalentPool(token: string, id: string) {
  return apiFetch<TalentPoolResponse>(`/api/sourcing/pools/${id}`, token)
}

export function updateTalentPool(token: string, id: string, payload: UpdateTalentPoolRequest) {
  return apiFetch<TalentPoolResponse>(`/api/sourcing/pools/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function deleteTalentPool(token: string, id: string) {
  return apiFetch<void>(`/api/sourcing/pools/${id}`, token, { method: 'DELETE' })
}

export function getTalentPoolMembers(token: string, poolId: string) {
  return apiFetch<TalentPoolMemberResponse[]>(`/api/sourcing/pools/${poolId}/members`, token)
}

export function addTalentPoolMember(token: string, poolId: string, candidateId: string) {
  return apiFetch<TalentPoolMemberResponse>(`/api/sourcing/pools/${poolId}/members`, token, {
    method: 'POST',
    body: JSON.stringify({ candidateId }),
  })
}

export function removeTalentPoolMember(token: string, poolId: string, candidateId: string) {
  return apiFetch<void>(`/api/sourcing/pools/${poolId}/members/${candidateId}`, token, { method: 'DELETE' })
}

export function getApplications(token: string) {
  return apiFetch<ApplicationResponse[]>('/api/pipeline/applications', token)
}

export function submitApplication(token: string, payload: SubmitApplicationRequest) {
  return apiFetch<ApplicationResponse>('/api/pipeline/applications', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateApplicationStatus(token: string, id: string, payload: UpdateStatusRequest) {
  return apiFetch<ApplicationResponse>(`/api/pipeline/applications/${id}/status`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function getApplicationHistory(token: string, id: string) {
  return apiFetch<ApplicationHistoryResponse[]>(`/api/pipeline/applications/${id}/history`, token)
}

export function screenApplication(token: string, id: string, payload: ScreenApplicationRequest) {
  return apiFetch<ScreeningResult>(`/api/pipeline/applications/${id}/screen`, token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function shareApplicationWithClient(token: string, id: string, sharedById: string) {
  return apiFetch<ApplicationResponse>(`/api/pipeline/applications/${id}/share-with-client`, token, {
    method: 'PATCH',
    body: JSON.stringify({ sharedById }),
  })
}

export function recordClientFeedback(token: string, id: string, outcome: ClientReviewStatus, notes: string, actorId: string) {
  return apiFetch<ApplicationResponse>(`/api/pipeline/applications/${id}/client-feedback`, token, {
    method: 'PATCH',
    body: JSON.stringify({ outcome, notes, actorId }),
  })
}

/** Guarded server-side to SUBMITTED/IN_REVIEW applications -- soft-deletes by transitioning to WITHDRAWN, preserving history. */
export function withdrawApplication(token: string, id: string, actorId: string) {
  return apiFetch<ApplicationResponse>(`/api/pipeline/applications/${id}?actorId=${actorId}`, token, { method: 'DELETE' })
}

export function getInterviews(token: string, applicationId: string) {
  return apiFetch<InterviewResponse[]>(`/api/pipeline/interviews?applicationId=${applicationId}`, token)
}

export function getInterview(token: string, id: string) {
  return apiFetch<InterviewResponse>(`/api/pipeline/interviews/${id}`, token)
}

export function scheduleInterview(token: string, payload: ScheduleInterviewRequest) {
  return apiFetch<InterviewResponse>('/api/pipeline/interviews', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function completeInterview(token: string, id: string, payload: CompleteInterviewRequest) {
  return apiFetch<InterviewResponse>(`/api/pipeline/interviews/${id}/complete`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function cancelInterview(token: string, id: string) {
  return apiFetch<InterviewResponse>(`/api/pipeline/interviews/${id}/cancel`, token, { method: 'PATCH' })
}

export function rescheduleInterview(token: string, id: string, payload: UpdateInterviewRequest) {
  return apiFetch<InterviewResponse>(`/api/pipeline/interviews/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function getOffers(token: string) {
  return apiFetch<OfferResponse[]>('/api/offer/offers', token)
}

export function createOffer(token: string, payload: CreateOfferRequest) {
  return apiFetch<OfferResponse>('/api/offer/offers', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function acceptOffer(token: string, id: string) {
  return apiFetch<OfferResponse>(`/api/offer/offers/${id}/accept`, token, { method: 'PATCH' })
}

export function declineOffer(token: string, id: string) {
  return apiFetch<OfferResponse>(`/api/offer/offers/${id}/decline`, token, { method: 'PATCH' })
}

/** Guarded server-side to DRAFT offers -- once an offer enters the approval/extend workflow its economics can't be silently rewritten. */
export function updateOffer(token: string, id: string, payload: UpdateOfferRequest) {
  return apiFetch<OfferResponse>(`/api/offer/offers/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function deleteOffer(token: string, id: string) {
  return apiFetch<void>(`/api/offer/offers/${id}`, token, { method: 'DELETE' })
}

/** No BGV case yet (offer not accepted) is expected state, not an error — returns null on 404 instead of throwing. */
export async function getBgvCaseByOffer(token: string, offerId: string): Promise<BgvCaseResponse | null> {
  const response = await fetch(`${GATEWAY_URL}/api/offer/bgv-cases?offerId=${offerId}`, {
    headers: { Authorization: `Bearer ${token}` },
  })
  if (response.status === 404) return null
  if (!response.ok) throw new Error(`GET bgv-cases failed: ${response.status}`)
  return response.json()
}

export function updateCheckStatus(token: string, checkId: string, status: BgvCheckStatus) {
  return apiFetch<BgvCheckResponse>(`/api/offer/bgv-checks/${checkId}/status`, token, {
    method: 'PATCH',
    body: JSON.stringify({ status }),
  })
}

export function getOnboardingTasks(token: string, offerId: string) {
  return apiFetch<TaskResponse[]>(`/api/offer/onboarding-tasks?offerId=${offerId}`, token)
}

export function createOnboardingTask(token: string, payload: CreateTaskRequest) {
  return apiFetch<TaskResponse>('/api/offer/onboarding-tasks', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateTaskStatus(token: string, id: string, status: OnboardingTaskStatus) {
  return apiFetch<TaskResponse>(`/api/offer/onboarding-tasks/${id}/status`, token, {
    method: 'PATCH',
    body: JSON.stringify({ status }),
  })
}

export function getOnboardingTask(token: string, id: string) {
  return apiFetch<TaskResponse>(`/api/offer/onboarding-tasks/${id}`, token)
}

export function updateOnboardingTask(token: string, id: string, payload: UpdateTaskRequest) {
  return apiFetch<TaskResponse>(`/api/offer/onboarding-tasks/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function deleteOnboardingTask(token: string, id: string) {
  return apiFetch<void>(`/api/offer/onboarding-tasks/${id}`, token, { method: 'DELETE' })
}

export function getBatches(token: string) {
  return apiFetch<BatchResponse[]>('/api/htd/batches', token)
}

export function createBatch(token: string, payload: CreateBatchRequest) {
  return apiFetch<BatchResponse>('/api/htd/batches', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateBatchStatus(token: string, id: string, status: HtdBatchStatus) {
  return apiFetch<BatchResponse>(`/api/htd/batches/${id}/status`, token, {
    method: 'PATCH',
    body: JSON.stringify({ status }),
  })
}

export function getBatchResources(token: string, batchId: string) {
  return apiFetch<BatchResourceResponse[]>(`/api/htd/batches/${batchId}/resources`, token)
}

export function assignResource(token: string, batchId: string, candidateId: string) {
  return apiFetch<BatchResourceResponse>(`/api/htd/batches/${batchId}/resources`, token, {
    method: 'POST',
    body: JSON.stringify({ candidateId }),
  })
}

export function updateResourceStage(token: string, resourceId: string, stage: HtdResourceStage) {
  return apiFetch<BatchResourceResponse>(`/api/htd/resources/${resourceId}/stage`, token, {
    method: 'PATCH',
    body: JSON.stringify({ stage }),
  })
}

export function markReady(token: string, resourceId: string, skillSummary?: string) {
  return apiFetch<RfdResourceResponse>(`/api/htd/resources/${resourceId}/mark-ready`, token, {
    method: 'POST',
    body: JSON.stringify({ skillSummary }),
  })
}

export function getProfileShares(token: string, rfdResourceId: string) {
  return apiFetch<ProfileShareResponse[]>(`/api/htd/profile-shares?rfdResourceId=${rfdResourceId}`, token)
}

export function getProfileSharesByDemand(token: string, demandId: string) {
  return apiFetch<ProfileShareResponse[]>(`/api/htd/profile-shares/by-demand/${demandId}`, token)
}

export function shareProfile(token: string, rfdResourceId: string, demandId: string) {
  return apiFetch<ProfileShareResponse>('/api/htd/profile-shares', token, {
    method: 'POST',
    body: JSON.stringify({ rfdResourceId, demandId }),
  })
}

export function updateShareStatus(token: string, id: string, status: ProfileShareStatus) {
  return apiFetch<ProfileShareResponse>(`/api/htd/profile-shares/${id}/status`, token, {
    method: 'PATCH',
    body: JSON.stringify({ status }),
  })
}

export function createDeploymentRecord(token: string, profileShareId: string, clientId: string, billingRate?: number) {
  return apiFetch<DeploymentRecordResponse>('/api/htd/deployment-records', token, {
    method: 'POST',
    body: JSON.stringify({ profileShareId, clientId, billingRate }),
  })
}

export function getClients(token: string) {
  return apiFetch<ClientResponse[]>('/api/demand/clients', token)
}

export function createClient(token: string, payload: CreateClientRequest) {
  return apiFetch<ClientResponse>('/api/demand/clients', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateClient(token: string, id: string, payload: UpdateClientRequest) {
  return apiFetch<ClientResponse>(`/api/demand/clients/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function getCostCenters(token: string) {
  return apiFetch<CostCenterResponse[]>('/api/demand/cost-centers', token)
}

export function createCostCenter(token: string, payload: CreateCostCenterRequest) {
  return apiFetch<CostCenterResponse>('/api/demand/cost-centers', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateCostCenter(token: string, id: string, payload: UpdateCostCenterRequest) {
  return apiFetch<CostCenterResponse>(`/api/demand/cost-centers/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function deleteCostCenter(token: string, id: string) {
  return apiFetch<void>(`/api/demand/cost-centers/${id}`, token, { method: 'DELETE' })
}

export function getRoleTaxonomies(token: string) {
  return apiFetch<RoleTaxonomyResponse[]>('/api/demand/role-taxonomies', token)
}

export function createRoleTaxonomy(token: string, payload: CreateRoleTaxonomyRequest) {
  return apiFetch<RoleTaxonomyResponse>('/api/demand/role-taxonomies', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateRoleTaxonomy(token: string, id: string, payload: UpdateRoleTaxonomyRequest) {
  return apiFetch<RoleTaxonomyResponse>(`/api/demand/role-taxonomies/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function deleteRoleTaxonomy(token: string, id: string) {
  return apiFetch<void>(`/api/demand/role-taxonomies/${id}`, token, { method: 'DELETE' })
}

export function getLookupProjects(token: string) {
  return apiFetch<LookupProjectResponse[]>('/api/demand/projects', token)
}

export function createLookupProject(token: string, payload: CreateLookupProjectRequest) {
  return apiFetch<LookupProjectResponse>('/api/demand/projects', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateLookupProject(token: string, id: string, payload: UpdateLookupProjectRequest) {
  return apiFetch<LookupProjectResponse>(`/api/demand/projects/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function deleteLookupProject(token: string, id: string) {
  return apiFetch<void>(`/api/demand/projects/${id}`, token, { method: 'DELETE' })
}

export function getDemands(token: string) {
  return apiFetch<ClientDemandResponse[]>('/api/demand/demands', token)
}

export function raiseDemand(token: string, payload: RaiseDemandRequest) {
  return apiFetch<ClientDemandResponse>('/api/demand/demands', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function assignTeam(token: string, id: string, payload: AssignTeamRequest) {
  return apiFetch<ClientDemandResponse>(`/api/demand/demands/${id}/assign-team`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function cancelDemand(token: string, id: string) {
  return apiFetch<ClientDemandResponse>(`/api/demand/demands/${id}/cancel`, token, { method: 'PATCH' })
}

export function getRequisitions(token: string) {
  return apiFetch<RequisitionResponse[]>('/api/demand/requisitions', token)
}

export function getRequisition(token: string, id: string) {
  return apiFetch<RequisitionResponse>(`/api/demand/requisitions/${id}`, token)
}

export function createRequisition(token: string, payload: CreateRequisitionRequest) {
  return apiFetch<RequisitionResponse>('/api/demand/requisitions', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateRequisition(token: string, id: string, payload: UpdateRequisitionRequest) {
  return apiFetch<RequisitionResponse>(`/api/demand/requisitions/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

/** Guarded server-side to DRAFT requisitions. */
export function deleteRequisition(token: string, id: string) {
  return apiFetch<void>(`/api/demand/requisitions/${id}`, token, { method: 'DELETE' })
}

export function updateRequisitionStatus(token: string, id: string, status: RequisitionStatus) {
  return apiFetch<RequisitionResponse>(`/api/demand/requisitions/${id}/status`, token, {
    method: 'PATCH',
    body: JSON.stringify({ status }),
  })
}

export function getOrganizations(token: string) {
  return apiFetch<OrganizationResponse[]>('/api/identity/organizations', token)
}

export function createOrganization(token: string, payload: CreateOrganizationRequest) {
  return apiFetch<OrganizationResponse>('/api/identity/organizations', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateOrganization(token: string, id: string, payload: UpdateOrganizationRequest) {
  return apiFetch<OrganizationResponse>(`/api/identity/organizations/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function deleteOrganization(token: string, id: string) {
  return apiFetch<void>(`/api/identity/organizations/${id}`, token, { method: 'DELETE' })
}

export function getOrgUsers(token: string, orgId: string) {
  return apiFetch<AppUserResponse[]>(`/api/identity/organizations/${orgId}/users`, token)
}

export function createOrgUser(token: string, orgId: string, payload: CreateUserRequest) {
  return apiFetch<AppUserResponse>(`/api/identity/organizations/${orgId}/users`, token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateOrgUser(token: string, orgId: string, id: string, payload: UpdateUserRequest) {
  return apiFetch<AppUserResponse>(`/api/identity/organizations/${orgId}/users/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function deactivateOrgUser(token: string, orgId: string, id: string) {
  return apiFetch<void>(`/api/identity/organizations/${orgId}/users/${id}`, token, { method: 'DELETE' })
}

export function getMockEvaluations(token: string, batchResourceId: string) {
  return apiFetch<MockEvaluationResponse[]>(`/api/htd/mock-evaluations?batchResourceId=${batchResourceId}`, token)
}

export function recordMockEvaluation(token: string, payload: RecordMockEvaluationRequest) {
  return apiFetch<MockEvaluationResponse>('/api/htd/mock-evaluations', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getScrumTeams(token: string, batchId: string) {
  return apiFetch<ScrumTeamResponse[]>(`/api/htd/scrum-teams?batchId=${batchId}`, token)
}

export function createScrumTeam(token: string, payload: CreateScrumTeamRequest) {
  return apiFetch<ScrumTeamResponse>('/api/htd/scrum-teams', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getRetrospectives(token: string, batchId: string) {
  return apiFetch<RetrospectiveResponse[]>(`/api/htd/retrospectives?batchId=${batchId}`, token)
}

export function createRetrospective(token: string, payload: CreateRetrospectiveRequest) {
  return apiFetch<RetrospectiveResponse>('/api/htd/retrospectives', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getActionItems(token: string, retrospectiveId: string) {
  return apiFetch<ActionItemResponse[]>(`/api/htd/retrospectives/${retrospectiveId}/action-items`, token)
}

export function createActionItem(token: string, retrospectiveId: string, payload: CreateActionItemRequest) {
  return apiFetch<ActionItemResponse>(`/api/htd/retrospectives/${retrospectiveId}/action-items`, token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateActionItemStatus(token: string, id: string, status: ActionItemStatus) {
  return apiFetch<ActionItemResponse>(`/api/htd/action-items/${id}/status`, token, {
    method: 'PATCH',
    body: JSON.stringify({ status }),
  })
}

export function getChecklistItems(token: string, batchResourceId: string) {
  return apiFetch<ChecklistItemResponse[]>(`/api/htd/onboarding-checklist-items?batchResourceId=${batchResourceId}`, token)
}

export function createChecklistItem(token: string, payload: CreateChecklistItemRequest) {
  return apiFetch<ChecklistItemResponse>('/api/htd/onboarding-checklist-items', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function completeChecklistItem(token: string, id: string) {
  return apiFetch<ChecklistItemResponse>(`/api/htd/onboarding-checklist-items/${id}/complete`, token, { method: 'PATCH' })
}

export function getTrainingRecords(token: string, batchResourceId: string) {
  return apiFetch<TrainingRecordResponse[]>(`/api/htd/training-records?batchResourceId=${batchResourceId}`, token)
}

export function recordTraining(token: string, payload: RecordTrainingRequest) {
  return apiFetch<TrainingRecordResponse>('/api/htd/training-records', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getHtdInterviewEvaluations(token: string, batchResourceId: string) {
  return apiFetch<HtdInterviewEvaluationResponse[]>(`/api/htd/interview-evaluations?batchResourceId=${batchResourceId}`, token)
}

export function recordHtdEvaluation(token: string, payload: RecordHtdEvaluationRequest) {
  return apiFetch<HtdInterviewEvaluationResponse>('/api/htd/interview-evaluations', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getHtdInterviewSchedules(token: string, profileShareId: string) {
  return apiFetch<HtdInterviewScheduleResponse[]>(`/api/htd/interview-schedules?profileShareId=${profileShareId}`, token)
}

export function scheduleHtdInterview(token: string, payload: ScheduleHtdInterviewRequest) {
  return apiFetch<HtdInterviewScheduleResponse>('/api/htd/interview-schedules', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getResourceDocuments(token: string, batchResourceId: string) {
  return apiFetch<HtdDocumentResponse[]>(`/api/htd/resource-documents?batchResourceId=${batchResourceId}`, token)
}

export function addResourceDocument(token: string, payload: AddDocumentRequest) {
  return apiFetch<HtdDocumentResponse>('/api/htd/resource-documents', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export async function getResumeMilestone(token: string, batchResourceId: string): Promise<ResumeMilestoneResponse | null> {
  const response = await fetch(`${GATEWAY_URL}/api/htd/resume-milestones?batchResourceId=${batchResourceId}`, {
    headers: { Authorization: `Bearer ${token}` },
  })
  if (response.status === 404) return null
  if (!response.ok) throw new Error(`GET resume-milestones failed: ${response.status}`)
  return response.json()
}

export function createResumeMilestone(token: string, payload: CreateMilestoneRequest) {
  return apiFetch<ResumeMilestoneResponse>('/api/htd/resume-milestones', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function finalizeResumeMilestone(token: string, id: string) {
  return apiFetch<ResumeMilestoneResponse>(`/api/htd/resume-milestones/${id}/finalize`, token, { method: 'PATCH' })
}

export function getAssociates(token: string) {
  return apiFetch<AssociateResponse[]>('/api/deployment/associates', token)
}

export function getProjects(token: string) {
  return apiFetch<ProjectResponse[]>('/api/deployment/projects', token)
}

export function createProject(token: string, payload: CreateProjectRequest) {
  return apiFetch<ProjectResponse>('/api/deployment/projects', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getAllocations(token: string) {
  return apiFetch<AllocationResponse[]>('/api/deployment/allocations', token)
}

export function createAllocation(token: string, payload: CreateAllocationRequest) {
  return apiFetch<AllocationResponse>('/api/deployment/allocations', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateAllocation(token: string, id: string, payload: UpdateAllocationRequest) {
  return apiFetch<AllocationResponse>(`/api/deployment/allocations/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function getGoals(token: string) {
  return apiFetch<GoalResponse[]>('/api/performance/goals', token)
}

export function createGoal(token: string, payload: CreateGoalRequest) {
  return apiFetch<GoalResponse>('/api/performance/goals', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateGoal(token: string, id: string, payload: UpdateGoalRequest) {
  return apiFetch<GoalResponse>(`/api/performance/goals/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function getReviews(token: string) {
  return apiFetch<PerformanceReviewResponse[]>('/api/performance/reviews', token)
}

export function createReview(token: string, payload: CreateReviewRequest) {
  return apiFetch<PerformanceReviewResponse>('/api/performance/reviews', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getCertifications(token: string) {
  return apiFetch<CertificationResponse[]>('/api/performance/certifications', token)
}

export function createCertification(token: string, payload: CreateCertificationRequest) {
  return apiFetch<CertificationResponse>('/api/performance/certifications', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getCareerPaths(token: string) {
  return apiFetch<CareerPathResponse[]>('/api/performance/career-paths', token)
}

export function createCareerPath(token: string, payload: CreateCareerPathRequest) {
  return apiFetch<CareerPathResponse>('/api/performance/career-paths', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateCareerPath(token: string, id: string, payload: UpdateCareerPathRequest) {
  return apiFetch<CareerPathResponse>(`/api/performance/career-paths/${id}`, token, {
    method: 'PATCH',
    body: JSON.stringify(payload),
  })
}

export function getRecognitions(token: string) {
  return apiFetch<RecognitionResponse[]>('/api/performance/recognitions', token)
}

export function createRecognition(token: string, payload: CreateRecognitionRequest) {
  return apiFetch<RecognitionResponse>('/api/performance/recognitions', token, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export async function downloadCsv(token: string, path: string, filename: string): Promise<void> {
  const response = await fetch(`${GATEWAY_URL}${path}`, {
    headers: { Authorization: `Bearer ${token}` },
  })
  if (!response.ok) throw new Error(`GET ${path} failed: ${response.status}`)
  const blob = await response.blob()
  const url = URL.createObjectURL(blob)
  const anchor = document.createElement('a')
  anchor.href = url
  anchor.download = filename
  document.body.appendChild(anchor)
  anchor.click()
  anchor.remove()
  URL.revokeObjectURL(url)
}
