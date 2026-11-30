import React, { useEffect, useState } from 'react';
import { api } from '../api/client';
import { FraudAlert } from '../types';
import { AlertTriangle, CheckCircle, UserCheck, RefreshCw } from 'lucide-react';

export const Alerts: React.FC = () => {
  const [alerts, setAlerts] = useState<FraudAlert[]>([]);
  const [loading, setLoading] = useState(true);

  const fetchAlerts = async () => {
    try {
      const res = await api.getAlerts();
      setAlerts(res.content);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAlerts();
    const interval = setInterval(fetchAlerts, 4000);
    return () => clearInterval(interval);
  }, []);

  const handleAssign = async (alertId: string) => {
    await api.assignAlert(alertId, 'analyst');
    fetchAlerts();
  };

  const handleResolve = async (alertId: string) => {
    await api.resolveAlert(alertId, 'Confirmed verified after customer phone contact.');
    fetchAlerts();
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-white tracking-tight">Fraud Investigation Queue</h1>
          <p className="text-sm text-slate-400 mt-0.5">PriorityQueue-ordered triage with deterministic tie-breaking & anti-starvation aging</p>
        </div>
        <button
          onClick={fetchAlerts}
          className="flex items-center gap-1.5 px-3 py-1.5 bg-[#141B2D] border border-[#1F2937] hover:border-blue-500/50 text-slate-300 rounded-lg text-xs font-mono transition-colors"
        >
          <RefreshCw className="w-3.5 h-3.5" />
          Refresh Queue
        </button>
      </div>

      <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl overflow-hidden shadow-xl">
        <table className="w-full text-left text-sm text-slate-300">
          <thead className="bg-[#141B2D] text-xs font-semibold text-slate-400 uppercase tracking-wider font-mono">
            <tr>
              <th className="py-3 px-4">Alert ID</th>
              <th className="py-3 px-4">Transaction ID</th>
              <th className="py-3 px-4">Risk Severity</th>
              <th className="py-3 px-4">Trigger Summary</th>
              <th className="py-3 px-4">Status & Assignee</th>
              <th className="py-3 px-4 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-[#1F2937]">
            {alerts.map((alert) => (
              <tr key={alert.id} className="hover:bg-[#161F30]/50 transition-colors">
                <td className="py-3 px-4 font-mono font-bold text-white">{alert.id}</td>
                <td className="py-3 px-4 font-mono text-xs text-blue-400">{alert.transactionId}</td>
                <td className="py-3 px-4 font-mono">
                  <span
                    className={`px-2 py-0.5 rounded text-xs font-bold ${
                      alert.severity === 'CRITICAL'
                        ? 'bg-red-500/20 text-red-400 border border-red-500/30'
                        : 'bg-orange-500/20 text-orange-400 border border-orange-500/30'
                    }`}
                  >
                    {alert.severity} ({alert.riskScore})
                  </span>
                </td>
                <td className="py-3 px-4 text-xs max-w-xs truncate">{alert.triggerSummary}</td>
                <td className="py-3 px-4 text-xs font-mono">
                  <span className="text-slate-400">{alert.status}</span>
                  {alert.assignedTo && <span className="text-blue-400 block">@{alert.assignedTo}</span>}
                </td>
                <td className="py-3 px-4 text-right space-x-2">
                  {alert.status === 'OPEN' && (
                    <button
                      onClick={() => handleAssign(alert.id)}
                      className="px-2.5 py-1 bg-blue-600/20 border border-blue-500/30 text-blue-400 hover:bg-blue-600 hover:text-white rounded text-xs font-mono transition-colors"
                    >
                      Assign
                    </button>
                  )}
                  {alert.status !== 'RESOLVED' && (
                    <button
                      onClick={() => handleResolve(alert.id)}
                      className="px-2.5 py-1 bg-emerald-600/20 border border-emerald-500/30 text-emerald-400 hover:bg-emerald-600 hover:text-white rounded text-xs font-mono transition-colors"
                    >
                      Resolve
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};
