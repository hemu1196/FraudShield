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

const API_BASE = '/api/v1';

async function request<T>(endpoint: string, options: RequestInit = {}): Promise<T> {
  const token = localStorage.getItem('fraudshield_token');
  const headers = new Headers(options.headers || {});
  headers.set('Content-Type', 'application/json');
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(`${API_BASE}${endpoint}`, {
    ...options,
    headers,
  });

  if (!response.ok) {
    const errorBody = await response.text();
    let errorMsg = `HTTP Error ${response.status}`;
    try {
      const parsed = JSON.parse(errorBody);
      errorMsg = parsed.message || errorMsg;
    } catch {}
    throw new Error(errorMsg);
  }

  return response.json();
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
    fetch(`/api/v1/simulator/inject/${scenario}`, { method: 'POST' }),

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
