export interface MeResponse {
  id: string
  organizationId: string
  email: string
  displayName: string
  role: string
  clientId: string | null
  status: string
  createdAt: string
}

export interface FunnelStage {
  stage: string
  eventType: string
  total: number
}

export interface NotificationResponse {
  id: string
  eventType: string
  message: string
  read: boolean
  createdAt: string
}

export interface CandidateSearchResult {
  candidateId: string
  fullName: string
  email: string
  location: string | null
  status: string
  score: number | null
}

export interface CandidateResponse {
  id: string
  email: string
  firstName: string
  lastName: string
  phone: string | null
  location: string | null
  status: string
  createdAt: string
}

export interface CreateCandidateRequest {
  email: string
  firstName: string
  lastName: string
  phone?: string
  resumeText?: string
  location?: string
}

export interface UpdateCandidateRequest {
  firstName?: string
  lastName?: string
  phone?: string
  resumeText?: string
  location?: string
}

export interface BulkCandidateRow {
  email: string
  firstName: string
  lastName: string
  phone?: string
  resumeText?: string
  location?: string
}

export interface BulkCreateCandidatesRequest {
  candidates: BulkCandidateRow[]
  skipDuplicates: boolean
}

export interface BulkFailure {
  email: string
  error: string
}

export interface BulkCreateCandidatesResponse {
  succeeded: CandidateResponse[]
  failed: BulkFailure[]
}

export type ApplicationStatus = 'SUBMITTED' | 'IN_REVIEW' | 'INTERVIEWING' | 'OFFERED' | 'REJECTED' | 'WITHDRAWN'
export type InterviewStatus = 'SCHEDULED' | 'COMPLETED' | 'NO_SHOW' | 'CANCELLED'
export type InterviewOutcome = 'PASS' | 'REJECT' | 'NO_SHOW'
export type ClientReviewStatus = 'SHARED' | 'SELECTED' | 'REJECTED' | 'HELD'

export interface ApplicationResponse {
  id: string
  candidateId: string
  requisitionId: string
  status: ApplicationStatus
  pipelineStage: string
  submittedById: string
  createdAt: string
  matchScore: number | null
  matchVerdict: string | null
  screenedAt: string | null
  clientId: string | null
  clientReviewStatus: ClientReviewStatus | null
  sharedWithClientAt: string | null
  sharedById: string | null
  clientFeedbackAt: string | null
  clientFeedbackById: string | null
  clientFeedbackNotes: string | null
}

export interface ScreenApplicationRequest {
  resumeText: string
  jdText: string
}

export interface ScreeningResult {
  matchScore: number
  verdict: string
  strengths: string[]
  gaps: string[]
}

export interface HireQualityBand {
  band: string
  count: number
}

export interface CostPerHire {
  averageCtcFixed: number
  sampleSize: number
}

export interface SubmitApplicationRequest {
  candidateId: string
  requisitionId: string
  submittedById: string
}

export interface UpdateStatusRequest {
  status: ApplicationStatus
  actorId: string
}

export interface ApplicationHistoryResponse {
  id: string
  fromStatus: ApplicationStatus | null
  toStatus: ApplicationStatus
  actorId: string
  occurredAt: string
}

export interface InterviewResponse {
  id: string
  applicationId: string
  round: number
  panelistId: string
  scheduledAt: string
  durationMinutes: number
  status: InterviewStatus
  scorecardNotes: string | null
  candidateNps: number | null
  createdAt: string
}

export interface ScheduleInterviewRequest {
  applicationId: string
  round: number
  panelistId: string
  scheduledAt: string
  durationMinutes?: number
}

export interface CompleteInterviewRequest {
  outcome: InterviewOutcome
  actorId: string
  scorecardNotes?: string
  candidateNps?: number
}

export interface UpdateInterviewRequest {
  scheduledAt?: string
  panelistId?: string
}

export type OfferStatus = 'DRAFT' | 'PENDING_APPROVAL' | 'APPROVED' | 'EXTENDED' | 'ACCEPTED' | 'DECLINED' | 'WITHDRAWN'
export type BgvCaseStatus = 'INITIATED' | 'IN_PROGRESS' | 'COMPLETED' | 'FLAGGED'
export type BgvCheckStatus = 'PENDING' | 'CLEAR' | 'FLAGGED'
export type BgvCheckType =
  | 'IDENTITY'
  | 'ADDRESS'
  | 'EDUCATION'
  | 'EMPLOYMENT'
  | 'REFERENCE'
  | 'CRIMINAL'
  | 'WATCHLIST'
  | 'DRUG_TEST'
export type OnboardingTaskStatus = 'PENDING' | 'IN_PROGRESS' | 'DONE'

export interface OfferResponse {
  id: string
  applicationId: string
  candidateId: string
  ctcFixed: number
  ctcVariable: number | null
  bandMin: number
  bandMax: number
  compaRatio: number
  bandBreach: boolean
  status: OfferStatus
  createdById: string
  createdAt: string
}

export interface CreateOfferRequest {
  applicationId: string
  candidateId: string
  ctcFixed: number
  ctcVariable?: number
  bandMin: number
  bandMax: number
  createdById: string
}

export interface UpdateOfferRequest {
  ctcFixed?: number
  ctcVariable?: number
  bandMin?: number
  bandMax?: number
  approverId?: string
}

export interface BgvCheckResponse {
  id: string
  checkType: BgvCheckType
  status: BgvCheckStatus
  createdAt: string
}

export interface BgvCaseResponse {
  id: string
  offerId: string
  vendor: string | null
  status: BgvCaseStatus
  reportRating: string | null
  createdAt: string
  checks: BgvCheckResponse[]
}

export interface TaskResponse {
  id: string
  offerId: string
  taskType: string
  ownerId: string
  approverId: string | null
  status: OnboardingTaskStatus
  createdAt: string
}

export interface CreateTaskRequest {
  offerId: string
  taskType: string
  ownerId: string
  approverId?: string
}

export interface UpdateTaskRequest {
  taskType?: string
  ownerId?: string
  approverId?: string
}

export type HtdBatchStatus = 'FORMING' | 'IN_TRAINING' | 'COMPLETED' | 'CANCELLED'
export type HtdResourceStage = 'ONBOARDING' | 'TRAINING' | 'MOCK_EVALUATION' | 'RFD' | 'DEPLOYED' | 'EXITED'
export type RfdResourceStatus = 'AVAILABLE' | 'SHARED' | 'DEPLOYED'
export type ProfileShareStatus = 'SHARED' | 'CLIENT_INTERESTED' | 'CLIENT_REJECTED' | 'DEPLOYED'
export type DeploymentStatus = 'ACTIVE' | 'COMPLETED' | 'TERMINATED'

export interface BatchResponse {
  id: string
  batchCode: string
  rcManagerId: string
  mentorId: string
  status: HtdBatchStatus
  startDate: string | null
  createdAt: string
}

export interface CreateBatchRequest {
  batchCode: string
  rcManagerId: string
  mentorId: string
  startDate?: string
}

export interface BatchResourceResponse {
  id: string
  batchId: string
  candidateId: string
  stage: HtdResourceStage
  scrumTeamId: string | null
  createdAt: string
}

export interface RfdResourceResponse {
  id: string
  batchResourceId: string
  status: RfdResourceStatus
  skillSummary: string | null
  createdAt: string
}

export interface ProfileShareResponse {
  id: string
  rfdResourceId: string
  demandId: string
  status: ProfileShareStatus
  sharedAt: string
  createdAt: string
}

export interface DeploymentRecordResponse {
  id: string
  profileShareId: string
  clientId: string
  deployedAt: string
  billingRate: number | null
  status: DeploymentStatus
  createdAt: string
}

export type ClientAccountStatus = 'ACTIVE' | 'SUSPENDED'
export type ClientApprovalStatus = 'PENDING' | 'APPROVED' | 'REJECTED'
export type DemandStatus = 'RAISED' | 'RC_ASSIGNED' | 'REQUISITION_CREATED' | 'CANCELLED'
export type AtsStage = 'CLIENT_DEMAND' | 'REQUISITION'
export type RequisitionStatus = 'DRAFT' | 'OPEN' | 'CLOSED'

export interface ClientResponse {
  id: string
  name: string
  accountCode: string
  accountStatus: ClientAccountStatus
  approvalStatus: ClientApprovalStatus
  billingModel: string | null
  marginTargetPercent: number | null
  createdAt: string
}

export interface CreateClientRequest {
  name: string
  accountCode: string
  billingModel?: string
  marginTargetPercent?: number
}

export interface UpdateClientRequest {
  name?: string
  accountCode?: string
  accountStatus?: ClientAccountStatus
  approvalStatus?: ClientApprovalStatus
  billingModel?: string
  marginTargetPercent?: number
}

export interface CostCenterResponse {
  id: string
  name: string
  code: string
}

export interface CreateCostCenterRequest {
  name: string
  code: string
}

export interface UpdateCostCenterRequest {
  name?: string
  code?: string
}

export interface RoleTaxonomyResponse {
  id: string
  title: string
  version: number
}

export interface CreateRoleTaxonomyRequest {
  title: string
}

export interface UpdateRoleTaxonomyRequest {
  title?: string
}

export interface LookupProjectResponse {
  id: string
  clientId: string
  name: string
}

export interface CreateLookupProjectRequest {
  clientId: string
  name: string
}

export interface UpdateLookupProjectRequest {
  name?: string
}

export interface TalentPoolResponse {
  id: string
  name: string
  createdAt: string
}

export interface CreateTalentPoolRequest {
  name: string
}

export interface UpdateTalentPoolRequest {
  name?: string
}

export interface TalentPoolMemberResponse {
  id: string
  poolId: string
  candidateId: string
  addedAt: string
}

export interface ClientDemandResponse {
  id: string
  demandCode: string
  clientId: string
  projectId: string | null
  status: DemandStatus
  atsStage: AtsStage
  assignedRcManagerId: string | null
  assignedRcLeadId: string | null
  raisedById: string
  createdAt: string
}

export interface RaiseDemandRequest {
  demandCode: string
  /** Omit for CLIENT-role callers — the server derives it from their own token. */
  clientId?: string
  projectId?: string
  raisedById: string
}

export interface AssignTeamRequest {
  rcManagerId: string
  rcLeadId?: string
}

export interface RequisitionResponse {
  id: string
  clientDemandId: string
  costCenterId: string | null
  roleTaxonomyId: string | null
  hiringManagerId: string | null
  createdById: string
  approvalLevel: number
  status: RequisitionStatus
  jdText: string | null
  createdAt: string
}

export interface CreateRequisitionRequest {
  clientDemandId: string
  costCenterId?: string
  roleTaxonomyId?: string
  hiringManagerId?: string
  createdById: string
  jdText?: string
}

export interface UpdateRequisitionRequest {
  hiringManagerId?: string
  jdText?: string
  costCenterId?: string
  roleTaxonomyId?: string
}

export type PlanTier = 'STANDARD' | 'PROFESSIONAL' | 'ENTERPRISE'
export type OrganizationStatus = 'ACTIVE' | 'SUSPENDED'
export type UserStatus = 'ACTIVE' | 'SUSPENDED'
export type AtsRole =
  | 'HR_ADMIN'
  | 'RECRUITER'
  | 'HIRING_MANAGER'
  | 'CHRO'
  | 'SALES_HEAD'
  | 'BU_HEAD'
  | 'BD_MANAGER'
  | 'BDE'
  | 'RC_MANAGER'
  | 'RC_LEAD'
  | 'MENTOR'
  | 'ASSOCIATE'
  | 'CLIENT'
  | 'SYS_ADMIN'

export interface OrganizationResponse {
  id: string
  name: string
  slug: string
  planTier: PlanTier
  status: OrganizationStatus
  createdAt: string
}

export interface CreateOrganizationRequest {
  name: string
  slug: string
  planTier: PlanTier
}

export interface UpdateOrganizationRequest {
  name?: string
  planTier?: PlanTier
  status?: OrganizationStatus
}

export interface AppUserResponse {
  id: string
  organizationId: string
  email: string
  displayName: string
  role: AtsRole
  clientId: string | null
  status: UserStatus
  createdAt: string
}

export interface CreateUserRequest {
  email: string
  displayName: string
  role: AtsRole
  temporaryPassword: string
  clientId?: string
}

export interface UpdateUserRequest {
  displayName?: string
  role?: AtsRole
  clientId?: string
  status?: UserStatus
}

export interface MockEvaluationResponse {
  id: string
  batchResourceId: string
  mockNumber: number
  evaluatorId: string
  score: number | null
  feedback: string | null
  createdAt: string
}

export interface RecordMockEvaluationRequest {
  batchResourceId: string
  mockNumber: number
  evaluatorId: string
  score?: number
  feedback?: string
}

export interface ScrumTeamResponse {
  id: string
  batchId: string
  name: string
  createdAt: string
}

export interface CreateScrumTeamRequest {
  batchId: string
  name: string
}

export interface RetrospectiveResponse {
  id: string
  batchId: string
  monthKey: string
  summary: string | null
  createdById: string
  createdAt: string
}

export interface CreateRetrospectiveRequest {
  batchId: string
  monthKey: string
  summary?: string
  createdById: string
}

export type ActionItemStatus = 'OPEN' | 'IN_PROGRESS' | 'DONE'

export interface ActionItemResponse {
  id: string
  retrospectiveId: string
  description: string
  ownerId: string
  status: ActionItemStatus
  dueDate: string | null
  createdAt: string
}

export interface CreateActionItemRequest {
  description: string
  ownerId: string
  dueDate?: string
}

export interface ChecklistItemResponse {
  id: string
  batchResourceId: string
  itemName: string
  complete: boolean
  completedAt: string | null
  createdAt: string
}

export interface CreateChecklistItemRequest {
  batchResourceId: string
  itemName: string
}

export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'EXCUSED'

export interface TrainingRecordResponse {
  id: string
  batchResourceId: string
  trainingDate: string
  topic: string | null
  attendanceStatus: AttendanceStatus | null
  score: number | null
  createdAt: string
}

export interface RecordTrainingRequest {
  batchResourceId: string
  trainingDate: string
  topic?: string
  attendanceStatus?: AttendanceStatus
  score?: number
}

export type InterviewRecommendation = 'PASS' | 'FAIL' | 'HOLD'

export interface HtdInterviewEvaluationResponse {
  id: string
  batchResourceId: string
  round: number
  evaluatorId: string
  score: number | null
  feedback: string | null
  recommendation: InterviewRecommendation | null
  createdAt: string
}

export interface RecordHtdEvaluationRequest {
  batchResourceId: string
  round: number
  evaluatorId: string
  score?: number
  feedback?: string
  recommendation?: InterviewRecommendation
}

export type HtdInterviewScheduleStatus = 'SCHEDULED' | 'COMPLETED' | 'CANCELLED'

export interface HtdInterviewScheduleResponse {
  id: string
  profileShareId: string
  clientId: string
  scheduledAt: string
  status: HtdInterviewScheduleStatus
  createdAt: string
}

export interface ScheduleHtdInterviewRequest {
  profileShareId: string
  clientId: string
  scheduledAt: string
}

export type DocumentType = 'RESUME' | 'ID_PROOF' | 'OFFER_LETTER' | 'CERTIFICATE' | 'OTHER'

export interface HtdDocumentResponse {
  id: string
  batchResourceId: string
  documentType: DocumentType
  fileReference: string
  uploadedById: string
  createdAt: string
}

export interface AddDocumentRequest {
  batchResourceId: string
  documentType: DocumentType
  fileReference: string
  uploadedById: string
}

export interface ResumeMilestoneResponse {
  id: string
  batchResourceId: string
  finalized: boolean
  finalizedAt: string | null
  notes: string | null
  createdAt: string
}

export interface CreateMilestoneRequest {
  batchResourceId: string
  notes?: string
}

export type AssociateStatus = 'ACTIVE' | 'ON_BENCH' | 'DEPLOYED' | 'EXITED'

export interface AssociateResponse {
  id: string
  organizationId: string
  candidateId: string
  status: AssociateStatus
  benchSince: string | null
  billable: boolean
  joinedAt: string
  createdAt: string
}

export type ProjectStatus = 'ACTIVE' | 'COMPLETED' | 'ON_HOLD'

export interface ProjectResponse {
  id: string
  code: string
  name: string
  clientId: string
  status: ProjectStatus
  startDate: string | null
  endDate: string | null
  skillsNeeded: string | null
  createdAt: string
}

export interface CreateProjectRequest {
  code: string
  name: string
  clientId: string
  startDate?: string
  endDate?: string
  skillsNeeded?: string
}

export interface AllocationResponse {
  id: string
  associateId: string
  projectId: string
  allocationPercent: number
  startDate: string
  effectiveDate: string | null
  endDate: string | null
  billable: boolean
  billingRate: number | null
  costRate: number | null
  utilizationTarget: number | null
  clientApprovedAt: string | null
  approvedById: string | null
  notes: string | null
  createdAt: string
}

export interface CreateAllocationRequest {
  associateId: string
  projectId: string
  allocationPercent?: number
  billable?: boolean
  billingRate?: number
  costRate?: number
  utilizationTarget?: number
  approvedById?: string
  notes?: string
}

export interface UpdateAllocationRequest {
  allocationPercent?: number
  endDate?: string
  billable?: boolean
  notes?: string
}

export type GoalStatus = 'ACTIVE' | 'COMPLETED' | 'CANCELLED'

export interface GoalResponse {
  id: string
  associateId: string | null
  clientId: string | null
  ownerId: string
  title: string
  description: string | null
  progress: number
  quarter: string
  status: GoalStatus
  kpiType: string | null
  weight: number | null
  approvedAt: string | null
  approvedById: string | null
  createdAt: string
}

export interface CreateGoalRequest {
  associateId?: string
  clientId?: string
  ownerId: string
  title: string
  description?: string
  quarter: string
  kpiType?: string
  weight?: number
}

export interface UpdateGoalRequest {
  progress?: number
  status?: GoalStatus
}

export type ReviewStatus = 'DRAFT' | 'IN_PROGRESS' | 'COMPLETED'

export interface PerformanceReviewResponse {
  id: string
  associateId: string
  clientId: string | null
  cycle: string
  status: ReviewStatus
  rating: number | null
  peerScore: number | null
  managerScore: number | null
  clientNps: number | null
  selfScore: number | null
  calibrationBand: string | null
  pipRequired: boolean
  reviewPeriodStart: string | null
  reviewPeriodEnd: string | null
  managerSignOffAt: string | null
  clientSignOffAt: string | null
  signedOffById: string | null
  comments: string | null
  createdAt: string
  updatedAt: string
}

export interface CreateReviewRequest {
  associateId: string
  clientId?: string
  cycle: string
  rating?: number
  peerScore?: number
  managerScore?: number
  clientNps?: number
  selfScore?: number
  calibrationBand?: string
  pipRequired?: boolean
  reviewPeriodStart?: string
  reviewPeriodEnd?: string
  comments?: string
}

export type CertificationStatus = 'ACTIVE' | 'EXPIRED' | 'REVOKED'

export interface CertificationResponse {
  id: string
  associateId: string
  name: string
  issuer: string | null
  validUntil: string | null
  status: CertificationStatus
  createdAt: string
}

export interface CreateCertificationRequest {
  associateId: string
  name: string
  issuer?: string
  validUntil?: string
}

export interface CareerPathResponse {
  id: string
  associateId: string
  targetRole: string
  skillGaps: string | null
  progress: number
  updatedAt: string
  createdAt: string
}

export interface CreateCareerPathRequest {
  associateId: string
  targetRole: string
  skillGaps?: string
}

export interface UpdateCareerPathRequest {
  progress?: number
  skillGaps?: string
}

export interface RecognitionResponse {
  id: string
  giverId: string
  receiverId: string
  associateId: string | null
  message: string
  points: number
  createdAt: string
}

export interface CreateRecognitionRequest {
  giverId: string
  receiverId: string
  associateId?: string
  message: string
  points?: number
}

export interface CandidateMatch {
  candidateId: string
  fullName: string
  email: string
  matchScore: number
  verdict: string
}

export interface SearchByJdRequest {
  jdText: string
  limit?: number
}
