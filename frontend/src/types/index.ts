export interface User {
  id: number;
  username: string;
  email: string;
  fullName: string;
  role: string;
  enabled: boolean;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  username: string;
  role: string;
  fullName: string;
}

export interface RuleHitSummary {
  ruleId: string;
  ruleName: string;
  scoreContribution: number;
  explanation: string;
  evidence: Record<string, any>;
}

export interface Transaction {
  transactionId: string;
  senderAccountId: string;
  receiverAccountId: string;
  customerId: string;
  amount: number;
  currency: string;
  channel: string;
  status: string;
  paymentMethod: string;
  merchantId?: string;
  merchantCategory?: string;
  deviceId?: string;
  city?: string;
  countryCode?: string;
  timestamp: string;
  riskScore: number;
  riskClassification: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  simulatedDecision: string;
  detectionLatencyMs: number;
  ruleHits: RuleHitSummary[];
}

export interface FraudAlert {
  id: string;
  transactionId: string;
  riskScore: number;
  severity: 'MEDIUM' | 'HIGH' | 'CRITICAL';
  status: 'OPEN' | 'ASSIGNED' | 'RESOLVED' | 'DISMISSED';
  assignedTo?: string;
  triggerSummary: string;
  createdAt: string;
  resolvedAt?: string;
}

export interface InvestigationNote {
  id: number;
  caseId: string;
  authorUsername: string;
  noteText: string;
  createdAt: string;
}

export interface InvestigationCase {
  id: string;
  alertId: string;
  caseNumber: string;
  assignedAnalyst?: string;
  status: string;
  resolution?: string;
  resolutionReason?: string;
  createdAt: string;
  updatedAt: string;
  notes: InvestigationNote[];
}

export interface OverviewMetrics {
  totalTransactions: number;
  flaggedTransactions: number;
  criticalRiskTransactions: number;
  transactionsPerSecond: number;
  averageLatencyMs: number;
  openInvestigations: number;
  fraudRatePercentage: number;
  riskDistribution: Record<string, number>;
  channelDistribution: Record<string, number>;
}

export interface RiskyAccount {
  accountId: string;
  aggregateRiskScore: number;
  flaggedTransactionCount: number;
  lastIncidentTime: string;
}

export interface TrendPoint {
  timeBucket: string;
  totalCount: number;
  flaggedCount: number;
  averageRiskScore: number;
}

export interface GraphNode {
  id: string;
  label: string;
  type: string;
  riskScore: number;
  transactionCount: number;
}

export interface GraphEdge {
  id: string;
  source: string;
  target: string;
  amount: number;
  timestamp: string;
  transactionId: string;
}

export interface NetworkGraphResponse {
  nodes: GraphNode[];
  edges: GraphEdge[];
  cycleAccounts: string[];
}

export interface FraudRule {
  ruleId: string;
  name: string;
  description: string;
  defaultWeight: number;
  currentWeight: number;
  enabled: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface SimulatorStatus {
  runId: string;
  isRunning: boolean;
  isPaused: boolean;
  totalGenerated: number;
  fraudGenerated: number;
  currentTps: number;
  activeScenario: string;
  startedAt?: string;
}

export interface AlgorithmLabResponse {
  algorithmName: string;
  timeComplexity: string;
  spaceComplexity: string;
  executionTimeNanos: number;
  outputData: any;
  educationalExplanation: string;
  interviewTakeaway: string;
}
