import React, { useEffect, useState } from 'react';
import { api } from '../api/client';
import { Transaction } from '../types';
import {
  Activity,
  Search,
  Filter,
  CheckCircle2,
  AlertTriangle,
  XCircle,
  Eye,
  RefreshCw,
  ExternalLink
} from 'lucide-react';

export const LiveTransactions: React.FC = () => {
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [selectedTx, setSelectedTx] = useState<Transaction | null>(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [filterTier, setFilterTier] = useState<string>('ALL');
  const [loading, setLoading] = useState(true);

  const fetchTransactions = async () => {
    try {
      const res = await api.getTransactions(0, 50);
      setTransactions(res.content);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchTransactions();
    const interval = setInterval(fetchTransactions, 2500);
    return () => clearInterval(interval);
  }, []);

  const filtered = transactions.filter((tx) => {
    const matchesSearch =
      tx.transactionId.toLowerCase().includes(searchTerm.toLowerCase()) ||
      tx.senderAccountId.toLowerCase().includes(searchTerm.toLowerCase()) ||
      tx.receiverAccountId.toLowerCase().includes(searchTerm.toLowerCase());
    const matchesTier = filterTier === 'ALL' || tx.riskClassification === filterTier;
    return matchesSearch && matchesTier;
  });

  const getTierBadge = (classification: string, score: number) => {
    switch (classification) {
      case 'CRITICAL':
        return (
          <span className="px-2.5 py-0.5 rounded-full text-xs font-mono font-bold bg-red-500/10 border border-red-500/30 text-red-400">
            CRITICAL ({score})
          </span>
        );
      case 'HIGH':
        return (
          <span className="px-2.5 py-0.5 rounded-full text-xs font-mono font-bold bg-orange-500/10 border border-orange-500/30 text-orange-400">
            HIGH ({score})
          </span>
        );
      case 'MEDIUM':
        return (
          <span className="px-2.5 py-0.5 rounded-full text-xs font-mono font-bold bg-yellow-500/10 border border-yellow-500/30 text-yellow-400">
            MEDIUM ({score})
          </span>
        );
      default:
        return (
          <span className="px-2.5 py-0.5 rounded-full text-xs font-mono font-bold bg-emerald-500/10 border border-emerald-500/30 text-emerald-400">
            LOW ({score})
          </span>
        );
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white tracking-tight">Live Transaction Stream</h1>
          <p className="text-sm text-slate-400 mt-0.5">Real-time Kafka consumer feed with dynamic rule hit attribution</p>
        </div>
        <div className="flex items-center gap-3">
          <button
            onClick={fetchTransactions}
            className="flex items-center gap-1.5 px-3 py-1.5 bg-[#141B2D] border border-[#1F2937] hover:border-blue-500/50 text-slate-300 rounded-lg text-xs font-mono transition-colors"
          >
            <RefreshCw className="w-3.5 h-3.5" />
            Refresh
          </button>
        </div>
      </div>

      {/* Filter and Search Bar */}
      <div className="flex flex-col sm:flex-row items-center gap-4 bg-[#0E131F] border border-[#1F2937] p-4 rounded-xl">
        <div className="relative flex-1 w-full">
          <Search className="w-4 h-4 absolute left-3 top-3 text-slate-500" />
          <input
            type="text"
            placeholder="Search by transaction ID or account number..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="w-full pl-9 pr-4 py-2 bg-[#141B2D] border border-[#1F2937] rounded-lg text-sm text-white focus:outline-none focus:border-blue-500"
          />
        </div>
        <div className="flex items-center gap-2 w-full sm:w-auto overflow-x-auto">
          {['ALL', 'CRITICAL', 'HIGH', 'MEDIUM', 'LOW'].map((tier) => (
            <button
              key={tier}
              onClick={() => setFilterTier(tier)}
              className={`px-3 py-1.5 rounded-lg text-xs font-mono font-medium transition-colors ${
                filterTier === tier
                  ? 'bg-blue-600 text-white'
                  : 'bg-[#141B2D] text-slate-400 hover:text-white border border-[#1F2937]'
              }`}
            >
              {tier}
            </button>
          ))}
        </div>
      </div>

      {/* Transactions Table */}
      <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl overflow-hidden shadow-xl">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm text-slate-300">
            <thead className="bg-[#141B2D] text-xs font-semibold text-slate-400 uppercase tracking-wider font-mono">
              <tr>
                <th className="py-3 px-4">Transaction ID</th>
                <th className="py-3 px-4">Sender & Receiver</th>
                <th className="py-3 px-4">Amount</th>
                <th className="py-3 px-4">Channel & Geolocation</th>
                <th className="py-3 px-4">Risk Tier</th>
                <th className="py-3 px-4">Decision</th>
                <th className="py-3 px-4 text-right">Inspect</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#1F2937]">
              {filtered.map((tx) => (
                <tr key={tx.transactionId} className="hover:bg-[#161F30]/60 transition-colors">
                  <td className="py-3 px-4 font-mono font-semibold text-white">
                    {tx.transactionId}
                  </td>
                  <td className="py-3 px-4">
                    <div className="flex flex-col font-mono text-xs">
                      <span className="text-white">{tx.senderAccountId}</span>
                      <span className="text-slate-500">&rarr; {tx.receiverAccountId}</span>
                    </div>
                  </td>
                  <td className="py-3 px-4 font-mono font-bold text-white">
                    ${Number(tx.amount).toFixed(2)} {tx.currency}
                  </td>
                  <td className="py-3 px-4">
                    <div className="flex flex-col text-xs">
                      <span className="text-slate-200 font-mono">{tx.channel}</span>
                      <span className="text-slate-500">{tx.city || 'Digital/Unknown'}, {tx.countryCode || 'US'}</span>
                    </div>
                  </td>
                  <td className="py-3 px-4">
                    {getTierBadge(tx.riskClassification, tx.riskScore)}
                  </td>
                  <td className="py-3 px-4">
                    <span className="text-xs font-mono text-slate-300">
                      {tx.simulatedDecision}
                    </span>
                  </td>
                  <td className="py-3 px-4 text-right">
                    <button
                      onClick={() => setSelectedTx(tx)}
                      className="p-1.5 bg-[#141B2D] hover:bg-blue-600/20 text-slate-400 hover:text-blue-400 rounded border border-[#1F2937] transition-colors"
                      title="Inspect Rules & Evidence"
                    >
                      <Eye className="w-4 h-4" />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Transaction Details Modal */}
      {selectedTx && (
        <div className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-[#0E131F] border border-[#1F2937] rounded-2xl w-full max-w-2xl max-h-[85vh] overflow-y-auto p-6 shadow-2xl space-y-5">
            <div className="flex items-center justify-between border-b border-[#1F2937] pb-4">
              <div>
                <h3 className="text-lg font-bold text-white flex items-center gap-2">
                  Transaction Audit Inspector
                  <span className="text-xs px-2 py-0.5 rounded bg-blue-500/20 text-blue-400 font-mono">
                    {selectedTx.transactionId}
                  </span>
                </h3>
                <p className="text-xs text-slate-400 mt-0.5">Scored by Core Java Fraud Detection Strategy Engine</p>
              </div>
              <button
                onClick={() => setSelectedTx(null)}
                className="text-slate-400 hover:text-white text-lg font-bold p-1"
              >
                &times;
              </button>
            </div>

            {/* Core Info */}
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 bg-[#141B2D] p-4 rounded-xl text-xs font-mono">
              <div>
                <span className="text-slate-500 block">Risk Score</span>
                <span className="text-lg font-bold text-white">{selectedTx.riskScore}/100</span>
              </div>
              <div>
                <span className="text-slate-500 block">Classification</span>
                <span className="font-bold text-white">{selectedTx.riskClassification}</span>
              </div>
              <div>
                <span className="text-slate-500 block">Amount</span>
                <span className="font-bold text-emerald-400">${Number(selectedTx.amount).toFixed(2)}</span>
              </div>
              <div>
                <span className="text-slate-500 block">Latency</span>
                <span className="font-bold text-indigo-400">{selectedTx.detectionLatencyMs.toFixed(2)} ms</span>
              </div>
            </div>

            {/* Matched Rules Breakdown */}
            <div>
              <h4 className="text-sm font-semibold text-white mb-2">Triggered Detection Rules & Explainability</h4>
              {selectedTx.ruleHits && selectedTx.ruleHits.length > 0 ? (
                <div className="space-y-2">
                  {selectedTx.ruleHits.map((hit, i) => (
                    <div key={i} className="p-3 bg-[#141B2D] border border-red-500/20 rounded-lg space-y-1">
                      <div className="flex items-center justify-between">
                        <span className="text-xs font-mono font-bold text-red-400">[{hit.ruleId}] {hit.ruleName}</span>
                        <span className="text-xs font-mono px-2 py-0.5 bg-red-500/10 text-red-400 rounded">
                          +{hit.scoreContribution} pts
                        </span>
                      </div>
                      <p className="text-xs text-slate-300">{hit.explanation}</p>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="p-4 bg-emerald-500/10 border border-emerald-500/20 rounded-lg text-xs text-emerald-400">
                  No fraud detection rules triggered. Clean transaction baseline.
                </div>
              )}
            </div>

            <div className="pt-2 flex justify-end">
              <button
                onClick={() => setSelectedTx(null)}
                className="px-4 py-2 bg-blue-600 hover:bg-blue-500 text-white rounded-lg text-xs font-semibold"
              >
                Close Inspector
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
