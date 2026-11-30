import React, { useEffect, useState } from 'react';
import { api } from '../api/client';
import { FraudRule } from '../types';
import { Sliders, Check, RefreshCw } from 'lucide-react';

export const RuleManagement: React.FC = () => {
  const [rules, setRules] = useState<FraudRule[]>([]);
  const [loading, setLoading] = useState(true);

  const fetchRules = async () => {
    try {
      const res = await api.getRules();
      setRules(res);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchRules();
  }, []);

  const handleToggle = async (rule: FraudRule) => {
    await api.updateRule(rule.ruleId, rule.currentWeight, !rule.enabled);
    fetchRules();
  };

  const handleWeightChange = async (rule: FraudRule, newWeight: number) => {
    await api.updateRule(rule.ruleId, newWeight, rule.enabled);
    fetchRules();
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-white tracking-tight">Detection Rule Configuration</h1>
          <p className="text-sm text-slate-400 mt-0.5">Admin control plane for risk weights, enable toggles, and strategy thresholds</p>
        </div>
        <button
          onClick={fetchRules}
          className="flex items-center gap-1.5 px-3 py-1.5 bg-[#141B2D] border border-[#1F2937] hover:border-blue-500 text-slate-300 rounded-lg text-xs font-mono"
        >
          <RefreshCw className="w-3.5 h-3.5" /> Refresh
        </button>
      </div>

      <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl overflow-hidden shadow-xl">
        <table className="w-full text-left text-sm text-slate-300">
          <thead className="bg-[#141B2D] text-xs font-semibold text-slate-400 uppercase tracking-wider font-mono">
            <tr>
              <th className="py-3 px-4">Rule ID</th>
              <th className="py-3 px-4">Rule Name & Strategy</th>
              <th className="py-3 px-4">Description</th>
              <th className="py-3 px-4">Weight (0-100)</th>
              <th className="py-3 px-4 text-right">Status</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-[#1F2937]">
            {rules.map((rule) => (
              <tr key={rule.ruleId} className="hover:bg-[#161F30]/50 transition-colors">
                <td className="py-3.5 px-4 font-mono font-bold text-blue-400">{rule.ruleId}</td>
                <td className="py-3.5 px-4 font-semibold text-white">{rule.name}</td>
                <td className="py-3.5 px-4 text-xs text-slate-400 max-w-sm">{rule.description}</td>
                <td className="py-3.5 px-4 font-mono text-xs">
                  <div className="flex items-center gap-2">
                    <input
                      type="range"
                      min="10"
                      max="100"
                      value={rule.currentWeight}
                      onChange={(e) => handleWeightChange(rule, Number(e.target.value))}
                      className="w-24 accent-blue-600"
                    />
                    <span className="font-bold text-white w-8">{rule.currentWeight}</span>
                  </div>
                </td>
                <td className="py-3.5 px-4 text-right">
                  <button
                    onClick={() => handleToggle(rule)}
                    className={`px-3 py-1 rounded-full text-xs font-mono font-bold transition-colors ${
                      rule.enabled
                        ? 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30'
                        : 'bg-slate-800 text-slate-500'
                    }`}
                  >
                    {rule.enabled ? 'ACTIVE' : 'DISABLED'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};
