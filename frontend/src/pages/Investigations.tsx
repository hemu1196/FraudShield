import React, { useEffect, useState } from 'react';
import { api } from '../api/client';
import { InvestigationCase } from '../types';
import { FolderSearch, Plus, CheckCircle, MessageSquare } from 'lucide-react';

export const Investigations: React.FC = () => {
  const [cases, setCases] = useState<InvestigationCase[]>([]);
  const [selectedCase, setSelectedCase] = useState<InvestigationCase | null>(null);
  const [newNote, setNewNote] = useState('');
  const [resolutionReason, setResolutionReason] = useState('');

  const fetchCases = async () => {
    try {
      const res = await api.getCases();
      setCases(res.content);
      if (res.content.length > 0 && !selectedCase) {
        setSelectedCase(res.content[0]);
      }
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => {
    fetchCases();
  }, []);

  const handleAddNote = async () => {
    if (!selectedCase || !newNote.trim()) return;
    await api.addCaseNote(selectedCase.id, newNote);
    setNewNote('');
    const updated = await api.getCaseById(selectedCase.id);
    setSelectedCase(updated);
    fetchCases();
  };

  const handleResolve = async (resolution: string) => {
    if (!selectedCase || !resolutionReason.trim()) return;
    await api.resolveCase(selectedCase.id, resolution, resolutionReason);
    setResolutionReason('');
    const updated = await api.getCaseById(selectedCase.id);
    setSelectedCase(updated);
    fetchCases();
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-white tracking-tight">Case Management</h1>
        <p className="text-sm text-slate-400 mt-0.5">Formal analyst investigation workflows, evidence documentation & resolution logging</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Cases List */}
        <div className="bg-[#0E131F] border border-[#1F2937] rounded-xl p-4 space-y-3">
          <h2 className="text-xs font-semibold text-slate-400 uppercase tracking-wider font-mono">
            Active Cases ({cases.length})
          </h2>
          <div className="space-y-2 overflow-y-auto max-h-[600px]">
            {cases.map((c) => (
              <div
                key={c.id}
                onClick={() => setSelectedCase(c)}
                className={`p-3.5 rounded-lg border cursor-pointer transition-colors ${
                  selectedCase?.id === c.id
                    ? 'bg-blue-600/10 border-blue-500'
                    : 'bg-[#141B2D] border-[#1F2937] hover:border-slate-600'
                }`}
              >
                <div className="flex items-center justify-between">
                  <span className="font-mono text-xs font-bold text-white">{c.caseNumber}</span>
                  <span className={`text-[10px] px-2 py-0.5 rounded font-mono ${
                    c.status === 'CLOSED' ? 'bg-slate-700 text-slate-300' : 'bg-blue-500/20 text-blue-400'
                  }`}>
                    {c.status}
                  </span>
                </div>
                <div className="mt-2 text-xs text-slate-400 font-mono">
                  Alert: <span className="text-slate-200">{c.alertId}</span>
                </div>
                <div className="text-xs text-slate-500 mt-1">
                  Assigned: @{c.assignedAnalyst || 'unassigned'}
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Case Dossier View */}
        <div className="lg:col-span-2 bg-[#0E131F] border border-[#1F2937] rounded-xl p-6 space-y-6">
          {selectedCase ? (
            <>
              <div className="flex items-center justify-between border-b border-[#1F2937] pb-4">
                <div>
                  <h2 className="text-xl font-bold text-white font-mono">{selectedCase.caseNumber}</h2>
                  <p className="text-xs text-slate-400 mt-0.5">Linked to Alert: {selectedCase.alertId}</p>
                </div>
                <div className="flex items-center gap-2">
                  <span className="text-xs font-mono px-3 py-1 bg-[#141B2D] border border-[#1F2937] text-white rounded-lg">
                    Status: <strong className="text-blue-400">{selectedCase.status}</strong>
                  </span>
                </div>
              </div>

              {/* Case Notes History */}
              <div className="space-y-4">
                <h3 className="text-sm font-semibold text-white flex items-center gap-2">
                  <MessageSquare className="w-4 h-4 text-blue-400" />
                  Investigation Audit Notes ({selectedCase.notes?.length || 0})
                </h3>

                <div className="space-y-2.5 max-h-56 overflow-y-auto">
                  {selectedCase.notes && selectedCase.notes.length > 0 ? (
                    selectedCase.notes.map((note) => (
                      <div key={note.id} className="p-3 bg-[#141B2D] border border-[#1F2937] rounded-lg text-xs space-y-1">
                        <div className="flex justify-between text-slate-400 font-mono text-[11px]">
                          <span className="text-blue-400 font-bold">@{note.authorUsername}</span>
                          <span>{new Date(note.createdAt).toLocaleTimeString()}</span>
                        </div>
                        <p className="text-slate-200">{note.noteText}</p>
                      </div>
                    ))
                  ) : (
                    <div className="p-4 text-center text-xs text-slate-500 border border-dashed border-[#1F2937] rounded-lg">
                      No investigation notes yet.
                    </div>
                  )}
                </div>

                {/* Add Note Input */}
                <div className="flex gap-2">
                  <input
                    type="text"
                    placeholder="Append investigative findings, IP checks, phone verification..."
                    value={newNote}
                    onChange={(e) => setNewNote(e.target.value)}
                    className="flex-1 px-3.5 py-2 bg-[#141B2D] border border-[#1F2937] rounded-lg text-xs text-white focus:outline-none focus:border-blue-500"
                  />
                  <button
                    onClick={handleAddNote}
                    className="px-4 py-2 bg-blue-600 hover:bg-blue-500 text-white rounded-lg text-xs font-semibold font-mono"
                  >
                    Add Note
                  </button>
                </div>
              </div>

              {/* Case Resolution Form */}
              {selectedCase.status !== 'CLOSED' && (
                <div className="pt-4 border-t border-[#1F2937] space-y-3">
                  <h3 className="text-sm font-semibold text-white">Resolve & Conclude Case</h3>
                  <textarea
                    placeholder="Provide mandatory reason for decision (e.g., Confirmed stolen credentials / Card testing confirmed)..."
                    value={resolutionReason}
                    onChange={(e) => setResolutionReason(e.target.value)}
                    rows={2}
                    className="w-full p-3 bg-[#141B2D] border border-[#1F2937] rounded-lg text-xs text-white focus:outline-none focus:border-blue-500"
                  ></textarea>
                  <div className="flex gap-3">
                    <button
                      onClick={() => handleResolve('CONFIRMED_FRAUD')}
                      className="px-4 py-2 bg-red-600 hover:bg-red-500 text-white rounded-lg text-xs font-semibold font-mono"
                    >
                      Confirm Fraud & Block Entity
                    </button>
                    <button
                      onClick={() => handleResolve('FALSE_POSITIVE')}
                      className="px-4 py-2 bg-slate-700 hover:bg-slate-600 text-white rounded-lg text-xs font-semibold font-mono"
                    >
                      Mark False Positive
                    </button>
                  </div>
                </div>
              )}
            </>
          ) : (
            <div className="h-64 flex items-center justify-center text-sm text-slate-500">
              Select an investigation case to view details
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
