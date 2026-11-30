import React, { useEffect, useState } from 'react';
import { api } from '../api/client';
import { RiskyAccount } from '../types';
import { Users, ShieldAlert, Smartphone, ArrowRight } from 'lucide-react';

export const CustomerAnalytics: React.FC = () => {
  const [riskyAccounts, setRiskyAccounts] = useState<RiskyAccount[]>([]);
  const [selectedAcc, setSelectedAcc] = useState<string>('ACC-1001');

  useEffect(() => {
    api.getTopRiskyAccounts().then(setRiskyAccounts).catch(console.error);
  }, []);

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-white tracking-tight">Customer Behavioral Analytics</h1>
        <p className="text-sm text-slate-400 mt-0.5">Welford historical spending distribution, device trust registries & entity profiles</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Account Selector */}
        <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl p-4 space-y-3">
          <h2 className="text-xs font-semibold text-slate-400 uppercase tracking-wider font-mono">
            Profile Entities
          </h2>
          <div className="space-y-2">
            {['ACC-1001', 'ACC-1002', 'ACC-1003', 'ACC-MULE-1'].map((acc) => (
              <button
                key={acc}
                onClick={() => setSelectedAcc(acc)}
                className={`w-full p-3 rounded-lg border text-left font-mono text-xs flex justify-between items-center transition-colors ${
                  selectedAcc === acc
                    ? 'bg-blue-600/10 border-blue-500 text-white'
                    : 'bg-[#141B2D] border-[#1F2937] text-slate-400 hover:text-white'
                }`}
              >
                <span>{acc}</span>
                <span className={acc.includes('MULE') ? 'text-red-400' : 'text-emerald-400'}>
                  {acc.includes('MULE') ? 'RISK: 85' : 'RISK: 5'}
                </span>
              </button>
            ))}
          </div>
        </div>

        {/* Profile Details */}
        <div className="lg:col-span-2 bg-[#0E131F] border border-[#1F2937] rounded-xl p-6 space-y-6">
          <div className="flex items-center justify-between border-b border-[#1F2937] pb-4">
            <div>
              <h2 className="text-lg font-bold text-white font-mono">{selectedAcc}</h2>
              <p className="text-xs text-slate-400">Customer ID: CUST-{selectedAcc.replace('ACC-', '')}</p>
            </div>
            <span className="px-3 py-1 rounded bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 font-mono text-xs">
              KYC VERIFIED
            </span>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-3 gap-4 font-mono text-xs">
            <div className="p-3.5 bg-[#141B2D] border border-[#1F2937] rounded-lg">
              <span className="text-slate-500 block">Welford Mean</span>
              <span className="text-base font-bold text-white">$102.50</span>
            </div>
            <div className="p-3.5 bg-[#141B2D] border border-[#1F2937] rounded-lg">
              <span className="text-slate-500 block">Sample StdDev</span>
              <span className="text-base font-bold text-white">$14.20</span>
            </div>
            <div className="p-3.5 bg-[#141B2D] border border-[#1F2937] rounded-lg">
              <span className="text-slate-500 block">Anomaly Ceiling (+3σ)</span>
              <span className="text-base font-bold text-amber-400">$145.10</span>
            </div>
          </div>

          <div className="space-y-3">
            <h3 className="text-xs font-semibold text-slate-400 uppercase tracking-wider font-mono flex items-center gap-2">
              <Smartphone className="w-4 h-4 text-blue-400" />
              Registered Trusted Hardware Fingerprints
            </h3>
            <div className="space-y-2 text-xs font-mono">
              <div className="p-3 bg-[#141B2D] border border-[#1F2937] rounded-lg flex justify-between items-center">
                <div>
                  <span className="font-bold text-white">DEV-IOS-1001</span>
                  <span className="text-slate-500 block text-[11px]">Apple iPhone 15 Pro • iOS 18.2</span>
                </div>
                <span className="text-emerald-400 text-[11px] bg-emerald-500/10 px-2 py-0.5 rounded">TRUSTED</span>
              </div>
              <div className="p-3 bg-[#141B2D] border border-[#1F2937] rounded-lg flex justify-between items-center">
                <div>
                  <span className="font-bold text-white">DEV-MAC-1001</span>
                  <span className="text-slate-500 block text-[11px]">macOS 15.1 • Chrome 131</span>
                </div>
                <span className="text-emerald-400 text-[11px] bg-emerald-500/10 px-2 py-0.5 rounded">TRUSTED</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
