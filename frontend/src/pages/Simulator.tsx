import React, { useEffect, useState } from 'react';
import { api } from '../api/client';
import { SimulatorStatus } from '../types';
import { PlayCircle, PauseCircle, StopCircle, Zap, ShieldAlert, FastForward } from 'lucide-react';

export const Simulator: React.FC = () => {
  const [status, setStatus] = useState<SimulatorStatus | null>(null);
  const [tps, setTps] = useState(25);
  const [fraudPct, setFraudPct] = useState(15);
  const [loading, setLoading] = useState(false);

  const fetchStatus = async () => {
    try {
      const res = await api.getSimulatorStatus();
      setStatus(res);
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => {
    fetchStatus();
    const interval = setInterval(fetchStatus, 2000);
    return () => clearInterval(interval);
  }, []);

  const handleStart = async () => {
    setLoading(true);
    await api.startSimulator({
      transactionsPerSecond: tps,
      totalTransactions: 0,
      fraudPercentage: fraudPct,
      scenario: 'ALL',
      seed: 42
    });
    fetchStatus();
    setLoading(false);
  };

  const handleStop = async () => {
    await api.stopSimulator();
    fetchStatus();
  };

  const handlePause = async () => {
    await api.pauseSimulator();
    fetchStatus();
  };

  const handleResume = async () => {
    await api.resumeSimulator();
    fetchStatus();
  };

  const handleInject = async (scenario: string) => {
    await api.injectScenario(scenario);
    fetchStatus();
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-white tracking-tight">Synthetic Transaction Simulator</h1>
        <p className="text-sm text-slate-400 mt-0.5">High-throughput scenario generator for Kafka streaming validation & stress testing</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Controls Card */}
        <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl p-6 space-y-5">
          <h2 className="text-base font-bold text-white flex items-center gap-2">
            <Zap className="w-4 h-4 text-amber-400" />
            Simulation Parameters
          </h2>

          <div className="space-y-4 text-xs font-mono">
            <div>
              <div className="flex justify-between mb-1 text-slate-300">
                <span>Throughput: {tps} TPS</span>
                <span className="text-slate-500">Max 200</span>
              </div>
              <input
                type="range"
                min="5"
                max="150"
                value={tps}
                disabled={status?.isRunning}
                onChange={(e) => setTps(Number(e.target.value))}
                className="w-full accent-blue-600"
              />
            </div>

            <div>
              <div className="flex justify-between mb-1 text-slate-300">
                <span>Fraud Anomaly Ratio: {fraudPct}%</span>
                <span className="text-slate-500">0% - 50%</span>
              </div>
              <input
                type="range"
                min="0"
                max="50"
                value={fraudPct}
                disabled={status?.isRunning}
                onChange={(e) => setFraudPct(Number(e.target.value))}
                className="w-full accent-red-600"
              />
            </div>
          </div>

          <div className="pt-2 flex flex-col gap-2">
            {!status?.isRunning ? (
              <button
                onClick={handleStart}
                disabled={loading}
                className="w-full py-2.5 bg-emerald-600 hover:bg-emerald-500 text-white rounded-lg text-xs font-bold font-mono flex items-center justify-center gap-2 shadow-lg shadow-emerald-600/20"
              >
                <PlayCircle className="w-4 h-4" /> Start Simulator
              </button>
            ) : (
              <div className="flex gap-2">
                {status.isPaused ? (
                  <button
                    onClick={handleResume}
                    className="flex-1 py-2.5 bg-blue-600 hover:bg-blue-500 text-white rounded-lg text-xs font-bold font-mono flex items-center justify-center gap-1.5"
                  >
                    <PlayCircle className="w-4 h-4" /> Resume
                  </button>
                ) : (
                  <button
                    onClick={handlePause}
                    className="flex-1 py-2.5 bg-amber-600 hover:bg-amber-500 text-white rounded-lg text-xs font-bold font-mono flex items-center justify-center gap-1.5"
                  >
                    <PauseCircle className="w-4 h-4" /> Pause
                  </button>
                )}
                <button
                  onClick={handleStop}
                  className="flex-1 py-2.5 bg-red-600 hover:bg-red-500 text-white rounded-lg text-xs font-bold font-mono flex items-center justify-center gap-1.5"
                >
                  <StopCircle className="w-4 h-4" /> Stop
                </button>
              </div>
            )}
          </div>
        </div>

        {/* Live Simulator Status Telemetry */}
        <div className="lg:col-span-2 bg-[#0E131F] border border-[#1F2937] rounded-xl p-6 space-y-6">
          <div className="flex items-center justify-between border-b border-[#1F2937] pb-4">
            <div>
              <h2 className="text-base font-bold text-white">Execution Telemetry</h2>
              <p className="text-xs text-slate-400 font-mono">Run ID: {status?.runId || 'NONE'}</p>
            </div>
            <span
              className={`px-3 py-1 rounded-full text-xs font-mono font-bold ${
                status?.isRunning && !status?.isPaused
                  ? 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 animate-pulse'
                  : status?.isPaused
                  ? 'bg-amber-500/20 text-amber-400'
                  : 'bg-slate-800 text-slate-400'
              }`}
            >
              {status?.isRunning ? (status.isPaused ? 'PAUSED' : 'STREAMING') : 'IDLE'}
            </span>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
            <div className="bg-[#141B2D] p-4 rounded-xl border border-[#1F2937] font-mono text-xs">
              <span className="text-slate-500 block">Total Generated</span>
              <span className="text-2xl font-bold text-white">{status?.totalGenerated.toLocaleString() || 0}</span>
            </div>
            <div className="bg-[#141B2D] p-4 rounded-xl border border-[#1F2937] font-mono text-xs">
              <span className="text-slate-500 block">Fraud Injected</span>
              <span className="text-2xl font-bold text-red-400">{status?.fraudGenerated.toLocaleString() || 0}</span>
            </div>
            <div className="bg-[#141B2D] p-4 rounded-xl border border-[#1F2937] font-mono text-xs">
              <span className="text-slate-500 block">Current Velocity</span>
              <span className="text-2xl font-bold text-emerald-400">{status?.currentTps || 0} TPS</span>
            </div>
            <div className="bg-[#141B2D] p-4 rounded-xl border border-[#1F2937] font-mono text-xs">
              <span className="text-slate-500 block">Active Scenario</span>
              <span className="text-sm font-bold text-blue-400 truncate block mt-1">{status?.activeScenario || 'NONE'}</span>
            </div>
          </div>

          {/* Quick Scenario Injectors */}
          <div className="space-y-3 pt-2">
            <h3 className="text-xs font-semibold text-slate-400 uppercase tracking-wider font-mono flex items-center gap-1.5">
              <FastForward className="w-3.5 h-3.5 text-blue-400" />
              On-Demand Attack Injections (Click to Inject into Live Feed)
            </h3>
            <div className="grid grid-cols-2 sm:grid-cols-3 gap-2 text-xs font-mono">
              <button
                onClick={() => handleInject('VELOCITY')}
                className="p-2.5 bg-[#141B2D] hover:bg-red-500/10 border border-[#1F2937] hover:border-red-500/40 text-slate-300 hover:text-red-400 rounded-lg text-left"
              >
                + High Velocity Rush
              </button>
              <button
                onClick={() => handleInject('TRAVEL')}
                className="p-2.5 bg-[#141B2D] hover:bg-red-500/10 border border-[#1F2937] hover:border-red-500/40 text-slate-300 hover:text-red-400 rounded-lg text-left"
              >
                + Impossible Travel
              </button>
              <button
                onClick={() => handleInject('CIRCULAR')}
                className="p-2.5 bg-[#141B2D] hover:bg-red-500/10 border border-[#1F2937] hover:border-red-500/40 text-slate-300 hover:text-red-400 rounded-lg text-left"
              >
                + Circular Layering Loop
              </button>
              <button
                onClick={() => handleInject('CARD_TESTING')}
                className="p-2.5 bg-[#141B2D] hover:bg-red-500/10 border border-[#1F2937] hover:border-red-500/40 text-slate-300 hover:text-red-400 rounded-lg text-left"
              >
                + Card Testing Attack
              </button>
              <button
                onClick={() => handleInject('SPENDING')}
                className="p-2.5 bg-[#141B2D] hover:bg-red-500/10 border border-[#1F2937] hover:border-red-500/40 text-slate-300 hover:text-red-400 rounded-lg text-left"
              >
                + Spending Anomaly Spike
              </button>
              <button
                onClick={() => handleInject('NORMAL')}
                className="p-2.5 bg-[#141B2D] hover:bg-emerald-500/10 border border-[#1F2937] hover:border-emerald-500/40 text-slate-300 hover:text-emerald-400 rounded-lg text-left"
              >
                + Normal Payment
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
