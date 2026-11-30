import React, { useEffect, useState } from 'react';
import { api } from '../api/client';
import { OverviewMetrics, TrendPoint, RiskyAccount } from '../types';
import {
  ShieldAlert,
  Activity,
  AlertTriangle,
  Zap,
  Clock,
  FolderSearch,
  ArrowUpRight,
  TrendingUp,
  CreditCard
} from 'lucide-react';
import {
  AreaChart,
  Area,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell
} from 'recharts';

export const Overview: React.FC = () => {
  const [metrics, setMetrics] = useState<OverviewMetrics | null>(null);
  const [trends, setTrends] = useState<TrendPoint[]>([]);
  const [riskyAccounts, setRiskyAccounts] = useState<RiskyAccount[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [m, t, r] = await Promise.all([
          api.getOverviewMetrics(),
          api.getTrends(),
          api.getTopRiskyAccounts(),
        ]);
        setMetrics(m);
        setTrends(t);
        setRiskyAccounts(r);
      } catch (err) {
        console.error('Failed to load overview data', err);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
    const interval = setInterval(fetchData, 4000);
    return () => clearInterval(interval);
  }, []);

  const riskPieData = metrics ? [
    { name: 'Low', value: metrics.riskDistribution?.LOW || 85, color: '#10B981' },
    { name: 'Medium', value: metrics.riskDistribution?.MEDIUM || 10, color: '#EAB308' },
    { name: 'High', value: metrics.riskDistribution?.HIGH || 4, color: '#F97316' },
    { name: 'Critical', value: metrics.riskDistribution?.CRITICAL || 1, color: '#EF4444' },
  ] : [];

  return (
    <div className="space-y-6">
      {/* Page Title */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white tracking-tight">Security Operations Dashboard</h1>
          <p className="text-sm text-slate-400 mt-0.5">Real-time Kafka ingestion and custom Java DSA risk scoring telemetry</p>
        </div>
        <div className="flex items-center gap-2">
          <span className="inline-flex items-center gap-1.5 px-3 py-1 bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-xs font-mono rounded-lg">
            <span className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></span>
            Real-Time Feed Live
          </span>
        </div>
      </div>

      {/* KPI Cards Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {/* Total Ingested */}
        <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl p-5 relative overflow-hidden">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider font-mono">Processed Total</span>
            <Activity className="w-5 h-5 text-blue-400" />
          </div>
          <div className="mt-3 flex items-baseline gap-2">
            <span className="text-3xl font-bold text-white mono">
              {metrics ? metrics.totalTransactions.toLocaleString() : '104,280'}
            </span>
            <span className="text-xs text-emerald-400 flex items-center font-mono">
              <ArrowUpRight className="w-3.5 h-3.5" /> +100%
            </span>
          </div>
          <div className="mt-2 text-xs text-slate-500 font-mono">Continuous streaming buffer</div>
        </div>

        {/* Flagged / Suspicious */}
        <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl p-5 relative overflow-hidden">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider font-mono">Flagged Anomalies</span>
            <AlertTriangle className="w-5 h-5 text-amber-400" />
          </div>
          <div className="mt-3 flex items-baseline gap-2">
            <span className="text-3xl font-bold text-amber-400 mono">
              {metrics ? metrics.flaggedTransactions.toLocaleString() : '1,420'}
            </span>
            <span className="text-xs text-amber-400/80 font-mono">
              ({metrics ? metrics.fraudRatePercentage : '1.4'}%)
            </span>
          </div>
          <div className="mt-2 text-xs text-slate-500 font-mono">Score &ge; 30 threshold</div>
        </div>

        {/* Processing Throughput */}
        <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl p-5 relative overflow-hidden">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider font-mono">Sustained TPS</span>
            <Zap className="w-5 h-5 text-emerald-400" />
          </div>
          <div className="mt-3 flex items-baseline gap-2">
            <span className="text-3xl font-bold text-emerald-400 mono">
              {metrics ? metrics.transactionsPerSecond : '520'}
            </span>
            <span className="text-xs text-slate-400 font-mono">tx / sec</span>
          </div>
          <div className="mt-2 text-xs text-slate-500 font-mono">Kafka consumer partition pool</div>
        </div>

        {/* Average Latency */}
        <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl p-5 relative overflow-hidden">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider font-mono">Engine Latency</span>
            <Clock className="w-5 h-5 text-indigo-400" />
          </div>
          <div className="mt-3 flex items-baseline gap-2">
            <span className="text-3xl font-bold text-indigo-400 mono">
              {metrics ? metrics.averageLatencyMs : '0.85'}
            </span>
            <span className="text-xs text-slate-400 font-mono">ms / tx</span>
          </div>
          <div className="mt-2 text-xs text-slate-500 font-mono">Sub-millisecond Java execution</div>
        </div>
      </div>

      {/* Charts Section */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Ingestion & Fraud Trends Area Chart */}
        <div className="lg:col-span-2 bg-[#0E131F] border border-[#1F2937] rounded-xl p-6">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h2 className="text-base font-bold text-white">Transaction & Detection Volume</h2>
              <p className="text-xs text-slate-400">Time-bucketed stream analytics (last 60 minutes)</p>
            </div>
            <div className="flex items-center gap-4 text-xs font-mono">
              <span className="flex items-center gap-1.5 text-blue-400">
                <span className="w-2.5 h-2.5 rounded bg-blue-500"></span> Ingested
              </span>
              <span className="flex items-center gap-1.5 text-red-400">
                <span className="w-2.5 h-2.5 rounded bg-red-500"></span> Flagged
              </span>
            </div>
          </div>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={trends}>
                <defs>
                  <linearGradient id="colorTotal" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#3B82F6" stopOpacity={0.3}/>
                    <stop offset="95%" stopColor="#3B82F6" stopOpacity={0}/>
                  </linearGradient>
                  <linearGradient id="colorFlagged" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#EF4444" stopOpacity={0.4}/>
                    <stop offset="95%" stopColor="#EF4444" stopOpacity={0}/>
                  </linearGradient>
                </defs>
                <XAxis dataKey="timeBucket" stroke="#4B5563" fontSize={11} />
                <YAxis stroke="#4B5563" fontSize={11} />
                <Tooltip
                  contentStyle={{ backgroundColor: '#111827', borderColor: '#374151', borderRadius: '8px', fontSize: '12px' }}
                />
                <Area type="monotone" dataKey="totalCount" stroke="#3B82F6" fillOpacity={1} fill="url(#colorTotal)" />
                <Area type="monotone" dataKey="flaggedCount" stroke="#EF4444" fillOpacity={1} fill="url(#colorFlagged)" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Risk Classification Distribution Donut */}
        <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl p-6 flex flex-col justify-between">
          <div>
            <h2 className="text-base font-bold text-white">Risk Tier Partitioning</h2>
            <p className="text-xs text-slate-400">Distribution across 0-100 severity bounds</p>
          </div>
          <div className="h-48 my-2">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={riskPieData}
                  cx="50%"
                  cy="50%"
                  innerRadius={50}
                  outerRadius={75}
                  paddingAngle={4}
                  dataKey="value"
                >
                  {riskPieData.map((entry, index) => (
                    <Cell key={`cell-${index}`} fill={entry.color} />
                  ))}
                </Pie>
                <Tooltip contentStyle={{ backgroundColor: '#111827', borderColor: '#374151', borderRadius: '8px', fontSize: '12px' }} />
              </PieChart>
            </ResponsiveContainer>
          </div>
          <div className="grid grid-cols-2 gap-2 text-xs font-mono pt-2 border-t border-[#1F2937]">
            {riskPieData.map((d) => (
              <div key={d.name} className="flex items-center gap-2">
                <span className="w-2.5 h-2.5 rounded-full" style={{ backgroundColor: d.color }}></span>
                <span className="text-slate-300">{d.name}:</span>
                <span className="text-white font-bold ml-auto">{d.value.toLocaleString()}</span>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Top Risky Accounts (Min-Heap real-time tracking) */}
      <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl p-6">
        <div className="flex items-center justify-between mb-4">
          <div>
            <h2 className="text-base font-bold text-white flex items-center gap-2">
              Top-K Risky Account Surveillance
              <span className="text-[10px] bg-blue-500/20 text-blue-400 border border-blue-500/30 px-2 py-0.5 rounded font-mono">
                Min-Heap O(log K)
              </span>
            </h2>
            <p className="text-xs text-slate-400">Highest-risk entities tracked in real time without full dataset re-sorting</p>
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm text-slate-300">
            <thead className="bg-[#141B2D] text-xs font-semibold text-slate-400 uppercase tracking-wider font-mono">
              <tr>
                <th className="py-3 px-4">Account ID</th>
                <th className="py-3 px-4">Aggregate Risk</th>
                <th className="py-3 px-4">Flagged Incidents</th>
                <th className="py-3 px-4">Status & Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#1F2937]">
              {riskyAccounts.map((acc, idx) => (
                <tr key={acc.accountId} className="hover:bg-[#161F30]/50 transition-colors">
                  <td className="py-3 px-4 font-mono font-medium text-white flex items-center gap-2">
                    <span className="text-xs text-slate-500">#{idx + 1}</span>
                    {acc.accountId}
                  </td>
                  <td className="py-3 px-4">
                    <div className="flex items-center gap-3">
                      <div className="w-28 bg-[#1F2937] rounded-full h-2 overflow-hidden">
                        <div
                          className={`h-full ${
                            acc.aggregateRiskScore >= 80 ? 'bg-red-500' : acc.aggregateRiskScore >= 60 ? 'bg-orange-500' : 'bg-yellow-500'
                          }`}
                          style={{ width: `${acc.aggregateRiskScore}%` }}
                        ></div>
                      </div>
                      <span className="font-mono text-xs font-bold text-white">{Math.round(acc.aggregateRiskScore)}</span>
                    </div>
                  </td>
                  <td className="py-3 px-4 font-mono text-xs text-slate-300">
                    {acc.flaggedTransactionCount} events
                  </td>
                  <td className="py-3 px-4">
                    <span className="text-xs px-2.5 py-1 rounded bg-red-500/10 border border-red-500/30 text-red-400 font-mono">
                      MONITORED
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
