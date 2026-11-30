import React, { useEffect, useState } from 'react';
import { api } from '../api/client';
import { FileText, Download } from 'lucide-react';

export const AuditLogs: React.FC = () => {
  const [logs, setLogs] = useState<any[]>([]);

  useEffect(() => {
    api.getAuditLogs().then(res => setLogs(res.content)).catch(console.error);
  }, []);

  const handleExportCSV = () => {
    const csvContent = "data:text/csv;charset=utf-8," +
      "ID,Username,Action,ResourceType,ResourceId,Details,Timestamp\n" +
      logs.map(l => `${l.id},${l.username},${l.action},${l.resourceType},${l.resourceId},"${l.details}",${l.createdAt}`).join("\n");
    const encodedUri = encodeURI(csvContent);
    const link = document.createElement("a");
    link.setAttribute("href", encodedUri);
    link.setAttribute("download", `fraudshield_audit_logs_${Date.now()}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-white tracking-tight">Compliance & Audit Trail</h1>
          <p className="text-sm text-slate-400 mt-0.5">Immutable record of security events, configuration adjustments, and analyst resolutions</p>
        </div>
        <button
          onClick={handleExportCSV}
          className="flex items-center gap-1.5 px-3 py-1.5 bg-blue-600 hover:bg-blue-500 text-white rounded-lg text-xs font-mono font-semibold shadow-lg shadow-blue-600/20"
        >
          <Download className="w-3.5 h-3.5" /> Export CSV Report
        </button>
      </div>

      <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl overflow-hidden shadow-xl">
        <table className="w-full text-left text-sm text-slate-300 font-mono">
          <thead className="bg-[#141B2D] text-xs font-semibold text-slate-400 uppercase">
            <tr>
              <th className="py-3 px-4">Log ID</th>
              <th className="py-3 px-4">Operator</th>
              <th className="py-3 px-4">Action</th>
              <th className="py-3 px-4">Target Resource</th>
              <th className="py-3 px-4">Audit Details</th>
              <th className="py-3 px-4">Timestamp</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-[#1F2937] text-xs">
            {logs.map((log) => (
              <tr key={log.id} className="hover:bg-[#161F30]/50 transition-colors">
                <td className="py-3 px-4 font-bold text-white">#{log.id}</td>
                <td className="py-3 px-4 text-blue-400">@{log.username}</td>
                <td className="py-3 px-4 font-bold">{log.action}</td>
                <td className="py-3 px-4 text-slate-400">{log.resourceType}: {log.resourceId}</td>
                <td className="py-3 px-4 text-slate-300 max-w-xs truncate">{log.details}</td>
                <td className="py-3 px-4 text-slate-500">{new Date(log.createdAt).toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};
