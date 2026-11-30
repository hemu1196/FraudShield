import React, { useState } from 'react';
import { api } from '../api/client';
import { AlgorithmLabResponse } from '../types';
import { Cpu, Play, CheckCircle2, Clock, Layers, Sparkles, BookOpen } from 'lucide-react';

const ALGORITHMS = [
  { id: 'DUPLICATE', name: '1. Duplicate Detector', ds: 'HashSet / HashMap', time: 'O(1)', space: 'O(W)' },
  { id: 'VELOCITY', name: '2. Sliding Window Velocity', ds: 'ArrayDeque', time: 'Amortized O(1)', space: 'O(A * W)' },
  { id: 'WELFORD', name: '3. Welford Anomaly Baseline', ds: 'Running Recurrence Stats', time: 'O(1)', space: 'O(1)' },
  { id: 'HAVERSINE', name: '4. Impossible Travel Distance', ds: 'Spherical Trigonometry', time: 'O(1)', space: 'O(1)' },
  { id: 'GRAPH_CYCLE', name: '7. Circular Cycle Detector', ds: 'DFS 3-Coloring Back-Edge', time: 'O(V + E)', space: 'O(V)' },
  { id: 'UNION_FIND', name: '8. Disjoint Set Union', ds: 'Union by Rank & Path Comp', time: 'Amortized O(α(N))', space: 'O(N)' },
  { id: 'PRIORITY_QUEUE', name: '10. Alert Prioritizer', ds: 'Binary Heap PriorityQueue', time: 'O(log K)', space: 'O(K)' },
  { id: 'TOP_K', name: '11. Top-K Risky Accounts', ds: 'Bounded Min-Heap', time: 'O(log K)', space: 'O(K)' },
  { id: 'BINARY_SEARCH', name: '12. Transaction Search', ds: 'In-Memory RandomAccess', time: 'O(log N)', space: 'O(1)' }
];

export const AlgorithmLab: React.FC = () => {
  const [selectedAlgo, setSelectedAlgo] = useState(ALGORITHMS[0].id);
  const [testAmount, setTestAmount] = useState('2500');
  const [result, setResult] = useState<AlgorithmLabResponse | null>(null);
  const [loading, setLoading] = useState(false);

  const handleRunAlgorithm = async (algoId: string) => {
    setSelectedAlgo(algoId);
    setLoading(true);
    try {
      const res = await api.executeAlgorithm(algoId, { amount: testAmount });
      setResult(res);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-white tracking-tight flex items-center gap-2">
          Algorithm Laboratory & Complexity Visualizer
          <span className="text-xs px-2.5 py-0.5 rounded-full bg-blue-500/20 text-blue-400 font-mono border border-blue-500/30">
            Portfolio Differentiator
          </span>
        </h1>
        <p className="text-sm text-slate-400 mt-0.5">
          Interactive evaluation sandbox demonstrating pure Java Data Structures and Algorithms with live latency benchmarks
        </p>
      </div>

      {/* Algorithm Selector Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
        {ALGORITHMS.map((algo) => (
          <button
            key={algo.id}
            onClick={() => handleRunAlgorithm(algo.id)}
            className={`p-4 rounded-xl border text-left transition-all ${
              selectedAlgo === algo.id
                ? 'bg-blue-600/10 border-blue-500 shadow-lg shadow-blue-500/10'
                : 'bg-[#0E131F] border-[#1F2937] hover:border-slate-600'
            }`}
          >
            <div className="flex items-center justify-between mb-1.5">
              <span className="font-bold text-sm text-white">{algo.name}</span>
              <span className="text-[10px] font-mono px-2 py-0.5 bg-[#141B2D] border border-[#1F2937] text-blue-400 rounded">
                {algo.time}
              </span>
            </div>
            <div className="text-xs text-slate-400 font-mono">{algo.ds}</div>
          </button>
        ))}
      </div>

      {/* Live Algorithm Execution Console */}
      <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl p-6 space-y-6">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-[#1F2937] pb-4">
          <div className="flex items-center gap-3">
            <div className="p-2.5 bg-blue-500/10 border border-blue-500/20 text-blue-400 rounded-lg">
              <Cpu className="w-5 h-5" />
            </div>
            <div>
              <h2 className="text-lg font-bold text-white">Live Benchmark & Execution Inspector</h2>
              <p className="text-xs text-slate-400">Direct invocation through Spring Boot Java DSA Engine API</p>
            </div>
          </div>

          <div className="flex items-center gap-3">
            {selectedAlgo === 'WELFORD' && (
              <div className="flex items-center gap-2 text-xs font-mono">
                <span className="text-slate-400">Test Amount ($):</span>
                <input
                  type="number"
                  value={testAmount}
                  onChange={(e) => setTestAmount(e.target.value)}
                  className="w-24 px-2 py-1 bg-[#141B2D] border border-[#1F2937] rounded text-white"
                />
              </div>
            )}
            <button
              onClick={() => handleRunAlgorithm(selectedAlgo)}
              disabled={loading}
              className="flex items-center gap-2 px-4 py-2 bg-blue-600 hover:bg-blue-500 text-white rounded-lg text-xs font-semibold font-mono shadow-lg shadow-blue-600/30 transition-all"
            >
              <Play className="w-3.5 h-3.5 fill-current" />
              <span>{loading ? 'Evaluating...' : 'Execute In Sandbox'}</span>
            </button>
          </div>
        </div>

        {/* Results Panel */}
        {result ? (
          <div className="space-y-6">
            {/* Complexity Cards */}
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              <div className="bg-[#141B2D] border border-[#1F2937] p-4 rounded-xl font-mono text-xs">
                <span className="text-slate-400 flex items-center gap-1.5 mb-1">
                  <Clock className="w-3.5 h-3.5 text-blue-400" /> Time Complexity
                </span>
                <span className="text-base font-bold text-emerald-400">{result.timeComplexity}</span>
              </div>
              <div className="bg-[#141B2D] border border-[#1F2937] p-4 rounded-xl font-mono text-xs">
                <span className="text-slate-400 flex items-center gap-1.5 mb-1">
                  <Layers className="w-3.5 h-3.5 text-indigo-400" /> Space Complexity
                </span>
                <span className="text-base font-bold text-indigo-400">{result.spaceComplexity}</span>
              </div>
              <div className="bg-[#141B2D] border border-[#1F2937] p-4 rounded-xl font-mono text-xs">
                <span className="text-slate-400 flex items-center gap-1.5 mb-1">
                  <Sparkles className="w-3.5 h-3.5 text-amber-400" /> Microbenchmark Latency
                </span>
                <span className="text-base font-bold text-amber-400">
                  {result.executionTimeNanos.toLocaleString()} ns ({ (result.executionTimeNanos / 1000).toFixed(2) } µs)
                </span>
              </div>
            </div>

            {/* Structured Output Data */}
            <div className="space-y-2">
              <h3 className="text-xs font-semibold text-slate-400 uppercase tracking-wider font-mono">
                Actual Engine Output Data
              </h3>
              <pre className="p-4 bg-[#070A0F] border border-[#1F2937] rounded-xl text-xs font-mono text-emerald-400 overflow-x-auto">
                {JSON.stringify(result.outputData, null, 2)}
              </pre>
            </div>

            {/* Educational & Interview Takeaways */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4 pt-2">
              <div className="p-4 bg-blue-950/20 border border-blue-500/20 rounded-xl space-y-1">
                <h4 className="text-xs font-bold text-blue-400 font-mono flex items-center gap-1.5">
                  <BookOpen className="w-3.5 h-3.5" /> Implementation & Architectural Mechanics
                </h4>
                <p className="text-xs text-slate-300 leading-relaxed">{result.educationalExplanation}</p>
              </div>

              <div className="p-4 bg-emerald-950/20 border border-emerald-500/20 rounded-xl space-y-1">
                <h4 className="text-xs font-bold text-emerald-400 font-mono flex items-center gap-1.5">
                  <CheckCircle2 className="w-3.5 h-3.5" /> Interview Discussion Defense Point
                </h4>
                <p className="text-xs text-slate-300 leading-relaxed">{result.interviewTakeaway}</p>
              </div>
            </div>
          </div>
        ) : (
          <div className="h-48 flex items-center justify-center text-sm text-slate-500 font-mono">
            Click 'Execute In Sandbox' to run the selected algorithm with real-time nanosecond benchmarks.
          </div>
        )}
      </div>
    </div>
  );
};
