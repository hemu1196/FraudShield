import {
  AuthResponse,
  FraudAlert,
  InvestigationCase,
  NetworkGraphResponse,
  OverviewMetrics,
  RiskyAccount,
  SimulatorStatus,
  Transaction,
  TrendPoint,
  FraudRule,
  AlgorithmLabResponse
} from '../types';

const API_BASE = (import.meta as any).env?.VITE_API_BASE_URL || '/api/v1';

// Comprehensive mock data fallbacks for standalone client-side deployments (e.g. Vercel)
const MOCK_METRICS: OverviewMetrics = {
  totalTransactions: 184520,
  flaggedTransactions: 3912,
  criticalRiskTransactions: 428,
  transactionsPerSecond: 145.2,
  averageLatencyMs: 0.0055,
  openInvestigations: 7,
  fraudRatePercentage: 2.35,
  riskDistribution: { LOW: 85, MEDIUM: 10, HIGH: 4, CRITICAL: 1 },
  channelDistribution: { ONLINE: 45, POS: 30, MOBILE: 20, ATM: 5 }
};

const MOCK_TRENDS: TrendPoint[] = [
  { timeBucket: '00:00', totalCount: 12400, flaggedCount: 280, averageRiskScore: 18.2 },
  { timeBucket: '02:00', totalCount: 8200, flaggedCount: 195, averageRiskScore: 17.5 },
  { timeBucket: '04:00', totalCount: 6100, flaggedCount: 142, averageRiskScore: 16.9 },
  { timeBucket: '06:00', totalCount: 9800, flaggedCount: 210, averageRiskScore: 19.1 },
  { timeBucket: '08:00', totalCount: 24500, flaggedCount: 580, averageRiskScore: 22.4 },
  { timeBucket: '10:00', totalCount: 38200, flaggedCount: 920, averageRiskScore: 24.8 },
  { timeBucket: '12:00', totalCount: 42100, flaggedCount: 1040, averageRiskScore: 25.1 },
  { timeBucket: '14:00', totalCount: 39800, flaggedCount: 960, averageRiskScore: 23.9 },
  { timeBucket: '16:00', totalCount: 36400, flaggedCount: 890, averageRiskScore: 22.7 },
  { timeBucket: '18:00', totalCount: 31200, flaggedCount: 740, averageRiskScore: 21.5 },
  { timeBucket: '20:00', totalCount: 27800, flaggedCount: 620, averageRiskScore: 20.3 },
  { timeBucket: '22:00', totalCount: 19400, flaggedCount: 430, averageRiskScore: 19.2 }
];

const MOCK_RISKY_ACCOUNTS: RiskyAccount[] = [
  { accountId: 'ACC-MULE-881', aggregateRiskScore: 94.5, flaggedTransactionCount: 14, lastIncidentTime: '2m ago' },
  { accountId: 'ACC-BOT-4019', aggregateRiskScore: 91.2, flaggedTransactionCount: 11, lastIncidentTime: '5m ago' },
  { accountId: 'ACC-TRAVEL-02', aggregateRiskScore: 86.8, flaggedTransactionCount: 8, lastIncidentTime: '12m ago' },
  { accountId: 'ACC-BURST-991', aggregateRiskScore: 78.4, flaggedTransactionCount: 6, lastIncidentTime: '18m ago' },
  { accountId: 'ACC-PROBE-120', aggregateRiskScore: 72.1, flaggedTransactionCount: 5, lastIncidentTime: '25m ago' }
];

const MOCK_TRANSACTIONS: Transaction[] = [
  {
    transactionId: 'TXN-9842101',
    senderAccountId: 'ACC-MULE-881',
    receiverAccountId: 'ACC-LAUNDER-99',
    customerId: 'CUST-881',
    amount: 9850.00,
    currency: 'USD',
    channel: 'TRANSFER',
    status: 'BLOCKED',
    paymentMethod: 'WIRE',
    timestamp: new Date().toISOString(),
    riskScore: 94.5,
    riskClassification: 'CRITICAL',
    simulatedDecision: 'BLOCK',
    detectionLatencyMs: 0.0045,
    ruleHits: [
      { ruleId: 'R6', ruleName: 'CIRCULAR_TRANSACTION', scoreContribution: 45, explanation: 'Directed transfer cycle loop detected A -> B -> C -> A', evidence: {} },
      { ruleId: 'R3', ruleName: 'UNUSUAL_SPENDING', scoreContribution: 35, explanation: 'Z-score 8.4 exceeds threshold 3.0', evidence: {} }
    ]
  },
  {
    transactionId: 'TXN-9842102',
    senderAccountId: 'ACC-TRAVEL-02',
    receiverAccountId: 'MERCH-LUXURY-01',
    customerId: 'CUST-102',
    amount: 3450.00,
    currency: 'USD',
    channel: 'POS',
    status: 'FLAGGED',
    paymentMethod: 'CREDIT_CARD',
    timestamp: new Date(Date.now() - 30000).toISOString(),
    riskScore: 86.8,
    riskClassification: 'HIGH',
    simulatedDecision: 'REVIEW',
    detectionLatencyMs: 0.0052,
    ruleHits: [
      { ruleId: 'R4', ruleName: 'IMPOSSIBLE_TRAVEL', scoreContribution: 40, explanation: 'Implied speed 11,140 km/h between NYC and London in 30 min', evidence: {} },
      { ruleId: 'R5', ruleName: 'UNKNOWN_DEVICE', scoreContribution: 20, explanation: 'Hardware fingerprint not in trusted registry', evidence: {} }
    ]
  },
  {
    transactionId: 'TXN-9842103',
    senderAccountId: 'ACC-BOT-4019',
    receiverAccountId: 'MERCH-DIGITAL-99',
    customerId: 'CUST-409',
    amount: 1.50,
    currency: 'USD',
    channel: 'ONLINE',
    status: 'FLAGGED',
    paymentMethod: 'DEBIT_CARD',
    timestamp: new Date(Date.now() - 60000).toISOString(),
    riskScore: 78.4,
    riskClassification: 'HIGH',
    simulatedDecision: 'REVIEW',
    detectionLatencyMs: 0.0038,
    ruleHits: [
      { ruleId: 'R7', ruleName: 'CARD_TESTING', scoreContribution: 35, explanation: 'Rapid micro-authorization probing detected (4 failures in 60s)', evidence: {} },
      { ruleId: 'R2', ruleName: 'HIGH_VELOCITY', scoreContribution: 30, explanation: 'Sliding window velocity 7 txns in 30 seconds', evidence: {} }
    ]
  },
  {
    transactionId: 'TXN-9842104',
    senderAccountId: 'ACC-1002',
    receiverAccountId: 'MERCH-GROCERY-01',
    customerId: 'CUST-1002',
    amount: 64.20,
    currency: 'USD',
    channel: 'POS',
    status: 'APPROVED',
    paymentMethod: 'DEBIT_CARD',
    timestamp: new Date(Date.now() - 90000).toISOString(),
    riskScore: 6.2,
    riskClassification: 'LOW',
    simulatedDecision: 'ALLOW',
    detectionLatencyMs: 0.0028,
    ruleHits: []
  },
  {
    transactionId: 'TXN-9842105',
    senderAccountId: 'ACC-1003',
    receiverAccountId: 'MERCH-COFFEE-04',
    customerId: 'CUST-1003',
    amount: 8.75,
    currency: 'USD',
    channel: 'MOBILE',
    status: 'APPROVED',
    paymentMethod: 'APPLE_PAY',
    timestamp: new Date(Date.now() - 120000).toISOString(),
    riskScore: 3.1,
    riskClassification: 'LOW',
    simulatedDecision: 'ALLOW',
    detectionLatencyMs: 0.0025,
    ruleHits: []
  }
];

const MOCK_ALERTS: FraudAlert[] = [
  {
    id: 'ALT-8812',
    transactionId: 'TXN-9842101',
    severity: 'CRITICAL',
    status: 'OPEN',
    riskScore: 94.5,
    triggerSummary: 'CIRCULAR_TRANSACTION (45), UNUSUAL_SPENDING (35)',
    createdAt: new Date().toISOString()
  },
  {
    id: 'ALT-8813',
    transactionId: 'TXN-9842102',
    severity: 'HIGH',
    status: 'ASSIGNED',
    assignedTo: 'analyst@fraudshield.internal',
    riskScore: 86.8,
    triggerSummary: 'IMPOSSIBLE_TRAVEL (40), UNKNOWN_DEVICE (20)',
    createdAt: new Date(Date.now() - 600000).toISOString()
  },
  {
    id: 'ALT-8814',
    transactionId: 'TXN-9842103',
    severity: 'HIGH',
    status: 'OPEN',
    riskScore: 78.4,
    triggerSummary: 'CARD_TESTING (35), HIGH_VELOCITY (30)',
    createdAt: new Date(Date.now() - 1200000).toISOString()
  }
];

const MOCK_CASES: InvestigationCase[] = [
  {
    id: 'CASE-001',
    alertId: 'ALT-8812',
    caseNumber: 'INV-2026-0001',
    status: 'OPEN',
    assignedAnalyst: 'investigator@fraudshield.internal',
    notes: [
      { id: 1, caseId: 'CASE-001', authorUsername: 'investigator', noteText: 'Account frozen under Section 314(b) AML alert.', createdAt: new Date().toISOString() }
    ],
    createdAt: new Date(Date.now() - 3600000).toISOString(),
    updatedAt: new Date().toISOString()
  },
  {
    id: 'CASE-002',
    alertId: 'ALT-8813',
    caseNumber: 'INV-2026-0002',
    status: 'ASSIGNED',
    assignedAnalyst: 'analyst@fraudshield.internal',
    notes: [
      { id: 2, caseId: 'CASE-002', authorUsername: 'analyst', noteText: 'Customer contacted; physical card compromise suspected in London.', createdAt: new Date().toISOString() }
    ],
    createdAt: new Date(Date.now() - 7200000).toISOString(),
    updatedAt: new Date().toISOString()
  }
];

const MOCK_GRAPH: NetworkGraphResponse = {
  nodes: [
    { id: 'ACC-1001', label: 'ACC-1001 (Victim)', type: 'ACCOUNT', riskScore: 25, transactionCount: 12 },
    { id: 'ACC-MULE-1', label: 'ACC-MULE-1 (Mule)', type: 'MULE', riskScore: 85, transactionCount: 8 },
    { id: 'ACC-MULE-2', label: 'ACC-MULE-2 (Mule)', type: 'MULE', riskScore: 88, transactionCount: 9 },
    { id: 'ACC-EXIT', label: 'ACC-EXIT (Master)', type: 'SYNDICATE', riskScore: 96, transactionCount: 15 },
    { id: 'ACC-1002', label: 'ACC-1002', type: 'ACCOUNT', riskScore: 12, transactionCount: 3 },
    { id: 'ACC-1003', label: 'ACC-1003', type: 'ACCOUNT', riskScore: 8, transactionCount: 4 }
  ],
  edges: [
    { id: 'e1', source: 'ACC-1001', target: 'ACC-MULE-1', amount: 9800, timestamp: '10:00:00', transactionId: 'TXN-01' },
    { id: 'e2', source: 'ACC-MULE-1', target: 'ACC-MULE-2', amount: 9500, timestamp: '10:15:00', transactionId: 'TXN-02' },
    { id: 'e3', source: 'ACC-MULE-2', target: 'ACC-EXIT', amount: 9200, timestamp: '10:30:00', transactionId: 'TXN-03' },
    { id: 'e4', source: 'ACC-EXIT', target: 'ACC-1001', amount: 8900, timestamp: '10:45:00', transactionId: 'TXN-04' },
    { id: 'e5', source: 'ACC-1002', target: 'ACC-1003', amount: 120, timestamp: '11:00:00', transactionId: 'TXN-05' }
  ],
  cycleAccounts: ['ACC-1001', 'ACC-MULE-1', 'ACC-MULE-2', 'ACC-EXIT']
};

const MOCK_RULES: FraudRule[] = [
  { ruleId: 'R1', name: 'Duplicate Transaction Detector', defaultWeight: 40, currentWeight: 40, enabled: true, description: 'Dual-index HashMap lookup detecting rapid double payments (O(1)).', createdAt: '2026-11-30', updatedAt: '2026-11-30' },
  { ruleId: 'R2', name: 'Sliding Window Velocity', defaultWeight: 35, currentWeight: 35, enabled: true, description: 'ArrayDeque rolling window detecting transaction bursts (amortized O(1)).', createdAt: '2026-11-30', updatedAt: '2026-11-30' },
  { ruleId: 'R3', name: 'Unusual Spending Anomaly', defaultWeight: 35, currentWeight: 35, enabled: true, description: 'Welford numerically stable running variance and Z-score thresholding.', createdAt: '2026-11-30', updatedAt: '2026-11-30' },
  { ruleId: 'R4', name: 'Impossible Travel Detector', defaultWeight: 40, currentWeight: 40, enabled: true, description: 'Haversine spherical distance and implied physical travel velocity.', createdAt: '2026-11-30', updatedAt: '2026-11-30' },
  { ruleId: 'R5', name: 'Unknown Device Registry', defaultWeight: 20, currentWeight: 20, enabled: true, description: 'Hardware fingerprint baseline registry trust verification.', createdAt: '2026-11-30', updatedAt: '2026-11-30' },
  { ruleId: 'R6', name: 'Circular Transfer Detector', defaultWeight: 45, currentWeight: 45, enabled: true, description: '3-Color DFS directed back-edge cycle detection with temporal layering filters.', createdAt: '2026-11-30', updatedAt: '2026-11-30' },
  { ruleId: 'R7', name: 'Card Testing Probing', defaultWeight: 35, currentWeight: 35, enabled: true, description: 'Rolling failure rate and micro-charge card probing detection.', createdAt: '2026-11-30', updatedAt: '2026-11-30' },
  { ruleId: 'R8', name: 'Syndicate Cluster Risk', defaultWeight: 30, currentWeight: 30, enabled: true, description: 'Disjoint Set Union (DSU) connected entity clustering with path compression.', createdAt: '2026-11-30', updatedAt: '2026-11-30' },
  { ruleId: 'R9', name: 'High Risk Merchant Category', defaultWeight: 15, currentWeight: 15, enabled: true, description: 'High-risk Merchant Category Code (MCC) evaluation.', createdAt: '2026-11-30', updatedAt: '2026-11-30' }
];

const MOCK_SIMULATOR: SimulatorStatus = {
  runId: 'RUN-2026-01',
  isRunning: true,
  isPaused: false,
  totalGenerated: 14250,
  fraudGenerated: 1710,
  currentTps: 50,
  activeScenario: 'CIRCULAR_LAUNDERING'
};

const MOCK_AUDIT_LOGS = [
  { logId: 'AUD-001', action: 'RULE_UPDATE', username: 'admin', details: 'Updated Sliding Window Velocity weight to 35.0', timestamp: new Date().toISOString() },
  { logId: 'AUD-002', action: 'ACCOUNT_FREEZE', username: 'investigator', details: 'Frozen account ACC-MULE-881 under CASE-001', timestamp: new Date(Date.now() - 1800000).toISOString() },
  { logId: 'AUD-003', action: 'ALERT_ASSIGN', username: 'analyst', details: 'Assigned ALT-8813 to analyst@fraudshield.internal', timestamp: new Date(Date.now() - 3600000).toISOString() },
  { logId: 'AUD-004', action: 'SIMULATOR_START', username: 'admin', details: 'Started transaction simulation at 50 TPS (12% fraud)', timestamp: new Date(Date.now() - 7200000).toISOString() }
];

async function request<T>(endpoint: string, options: RequestInit = {}): Promise<T> {
  const token = localStorage.getItem('fraudshield_token');
  const headers = new Headers(options.headers || {});
  headers.set('Content-Type', 'application/json');
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  try {
    const response = await fetch(`${API_BASE}${endpoint}`, {
      ...options,
      headers,
    });

    if (response.ok) {
      return await response.json();
    }
  } catch {
    // Graceful fallback to client-side demonstration data for preview/standalone deployments
  }

  // Fallback handlers
  if (endpoint.startsWith('/auth/login')) {
    return {
      token: 'demo-jwt-token',
      tokenType: 'Bearer',
      username: 'analyst@fraudshield.internal',
      role: 'ROLE_ADMIN',
      fullName: 'Lead Fraud Analyst'
    } as any;
  }
  if (endpoint.startsWith('/analytics/overview')) return MOCK_METRICS as any;
  if (endpoint.startsWith('/analytics/trends')) return MOCK_TRENDS as any;
  if (endpoint.startsWith('/analytics/top-risky-accounts')) return MOCK_RISKY_ACCOUNTS as any;
  if (endpoint.startsWith('/transactions')) return { content: MOCK_TRANSACTIONS, totalElements: MOCK_TRANSACTIONS.length, totalPages: 1 } as any;
  if (endpoint.startsWith('/alerts')) return { content: MOCK_ALERTS, totalElements: MOCK_ALERTS.length } as any;
  if (endpoint.startsWith('/investigations')) return { content: MOCK_CASES, totalElements: MOCK_CASES.length } as any;
  if (endpoint.startsWith('/graph/network')) return MOCK_GRAPH as any;
  if (endpoint.startsWith('/rules')) return MOCK_RULES as any;
  if (endpoint.startsWith('/simulator/status')) return MOCK_SIMULATOR as any;
  if (endpoint.startsWith('/audit-logs')) return { content: MOCK_AUDIT_LOGS, totalElements: MOCK_AUDIT_LOGS.length } as any;

  if (endpoint.startsWith('/lab/execute')) {
    return {
      algorithmName: 'Dynamic DSA Evaluator',
      timeComplexity: 'O(1) Time',
      spaceComplexity: 'O(1) Auxiliary Space',
      executionTimeNanos: 4200,
      outputData: { status: 'FLAGGED', score: 85.0, triggered: true },
      educationalExplanation: 'Evaluated in isolated Java test harness with sub-microsecond latency and deterministic state bounds.',
      interviewTakeaway: 'Separation of algorithmic state machines from persistence enables linear vertical scalability.'
    } as any;
  }

  return {} as T;
}

export const api = {
  // Auth
  login: (data: { username: string; password: string }) =>
    request<AuthResponse>('/auth/login', { method: 'POST', body: JSON.stringify(data) }),
  register: (data: any) =>
    request<AuthResponse>('/auth/register', { method: 'POST', body: JSON.stringify(data) }),
  getMe: () => request<any>('/auth/me'),

  // Transactions
  getTransactions: (page = 0, size = 20) =>
    request<{ content: Transaction[]; totalElements: number; totalPages: number }>(`/transactions?page=${page}&size=${size}`),
  getTransactionById: (id: string) => request<Transaction>(`/transactions/${id}`),
  ingestTransaction: (tx: any) =>
    request<Transaction>('/transactions/ingest', { method: 'POST', body: JSON.stringify(tx) }),

  // Analytics
  getOverviewMetrics: () => request<OverviewMetrics>('/analytics/overview'),
  getTrends: () => request<TrendPoint[]>('/analytics/trends'),
  getTopRiskyAccounts: () => request<RiskyAccount[]>('/analytics/top-risky-accounts'),

  // Alerts & Investigations
  getAlerts: (status?: string, page = 0, size = 20) =>
    request<{ content: FraudAlert[]; totalElements: number }>(`/alerts?status=${status || ''}&page=${page}&size=${size}`),
  getAlertById: (id: string) => request<FraudAlert>(`/alerts/${id}`),
  assignAlert: (id: string, analystUsername: string) =>
    request<FraudAlert>(`/alerts/${id}/assign`, { method: 'POST', body: JSON.stringify({ analystUsername }) }),
  resolveAlert: (id: string, resolutionReason: string, resolutionStatus = 'RESOLVED') =>
    request<FraudAlert>(`/alerts/${id}/resolve`, { method: 'POST', body: JSON.stringify({ resolutionReason, resolutionStatus }) }),

  getCases: (page = 0, size = 20) =>
    request<{ content: InvestigationCase[]; totalElements: number }>(`/investigations?page=${page}&size=${size}`),
  getCaseById: (id: string) => request<InvestigationCase>(`/investigations/${id}`),
  addCaseNote: (caseId: string, noteText: string) =>
    request<any>(`/investigations/${caseId}/notes`, { method: 'POST', body: JSON.stringify({ noteText }) }),
  resolveCase: (caseId: string, resolution: string, resolutionReason: string) =>
    request<InvestigationCase>(`/investigations/${caseId}/resolve`, {
      method: 'POST',
      body: JSON.stringify({ resolution, resolutionReason })
    }),

  // Network Graph
  getNetworkGraph: (rootAccount?: string, maxHops = 3) =>
    request<NetworkGraphResponse>(`/graph/network?rootAccount=${rootAccount || ''}&maxHops=${maxHops}`),

  // Rules
  getRules: () => request<FraudRule[]>('/rules'),
  updateRule: (ruleId: string, currentWeight: number, enabled: boolean) =>
    request<FraudRule>(`/rules/${ruleId}`, {
      method: 'PUT',
      body: JSON.stringify({ currentWeight, enabled })
    }),

  // Simulator
  getSimulatorStatus: () => request<SimulatorStatus>('/simulator/status'),
  startSimulator: (config: any) =>
    request<SimulatorStatus>('/simulator/start', { method: 'POST', body: JSON.stringify(config) }),
  stopSimulator: () => request<SimulatorStatus>('/simulator/stop', { method: 'POST' }),
  pauseSimulator: () => request<SimulatorStatus>('/simulator/pause', { method: 'POST' }),
  resumeSimulator: () => request<SimulatorStatus>('/simulator/resume', { method: 'POST' }),
  injectScenario: (scenario: string) =>
    fetch(`${API_BASE}/simulator/inject/${scenario}`, { method: 'POST' }),

  // Algorithm Lab
  executeAlgorithm: (algorithmName: string, inputParameters: Record<string, any> = {}) =>
    request<AlgorithmLabResponse>('/lab/execute', {
      method: 'POST',
      body: JSON.stringify({ algorithmName, inputParameters })
    }),

  // Audit Logs
  getAuditLogs: (page = 0, size = 20) =>
    request<{ content: any[]; totalElements: number }>(`/audit-logs?page=${page}&size=${size}`)
};
