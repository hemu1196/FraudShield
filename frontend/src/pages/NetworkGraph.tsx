import React, { useEffect, useRef, useState } from 'react';
import cytoscape from 'cytoscape';
import { api } from '../api/client';
import { NetworkGraphResponse } from '../types';
import { Share2, RefreshCw, ZoomIn, ZoomOut, AlertOctagon } from 'lucide-react';

export const NetworkGraph: React.FC = () => {
  const containerRef = useRef<HTMLDivElement>(null);
  const cyRef = useRef<cytoscape.Core | null>(null);

  const [graphData, setGraphData] = useState<NetworkGraphResponse | null>(null);
  const [selectedNode, setSelectedNode] = useState<any>(null);
  const [loading, setLoading] = useState(true);

  const fetchGraph = async () => {
    try {
      const data = await api.getNetworkGraph('', 3);
      setGraphData(data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchGraph();
  }, []);

  useEffect(() => {
    if (!containerRef.current || !graphData) return;

    const elements: cytoscape.ElementDefinition[] = [];

    // Add Nodes
    graphData.nodes.forEach((n) => {
      const isCycle = graphData.cycleAccounts?.includes(n.id);
      elements.push({
        data: {
          id: n.id,
          label: n.label,
          type: n.type,
          risk: n.riskScore,
          isCycle: isCycle ? 'true' : 'false'
        }
      });
    });

    // Add Edges
    graphData.edges.forEach((e) => {
      elements.push({
        data: {
          id: e.id,
          source: e.source,
          target: e.target,
          amount: `$${Number(e.amount).toFixed(0)}`
        }
      });
    });

    const cy = cytoscape({
      container: containerRef.current,
      elements,
      style: [
        {
          selector: 'node',
          style: {
            'label': 'data(label)',
            'color': '#F3F4F6',
            'font-size': '11px',
            'font-family': 'JetBrains Mono',
            'text-valign': 'bottom',
            'text-margin-y': 6,
            'background-color': '#3B82F6',
            'width': 34,
            'height': 34,
            'border-width': 2,
            'border-color': '#1E3A8A'
          }
        },
        {
          selector: 'node[type = "MULE"], node[risk > 60]',
          style: {
            'background-color': '#EF4444',
            'border-color': '#991B1B'
          }
        },
        {
          selector: 'node[isCycle = "true"]',
          style: {
            'background-color': '#F97316',
            'border-width': 4,
            'border-color': '#FFEDD5'
          }
        },
        {
          selector: 'edge',
          style: {
            'width': 2,
            'line-color': '#374151',
            'target-arrow-color': '#374151',
            'target-arrow-shape': 'triangle',
            'curve-style': 'bezier',
            'label': 'data(amount)',
            'font-size': '9px',
            'color': '#9CA3AF',
            'font-family': 'JetBrains Mono'
          }
        }
      ],
      layout: {
        name: 'cose',
        animate: false,
        padding: 40
      }
    });

    cy.on('tap', 'node', (evt) => {
      setSelectedNode(evt.target.data());
    });

    cyRef.current = cy;

    return () => {
      cy.destroy();
    };
  }, [graphData]);

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white tracking-tight">Financial Account Fraud Graph</h1>
          <p className="text-sm text-slate-400 mt-0.5">Adjacency list directed network with BFS k-hop traversal and circular cycle discovery</p>
        </div>
        <div className="flex items-center gap-2">
          <button
            onClick={() => cyRef.current?.zoom(cyRef.current.zoom() * 1.2)}
            className="p-2 bg-[#141B2D] border border-[#1F2937] hover:border-blue-500 text-slate-300 rounded-lg text-xs"
            title="Zoom In"
          >
            <ZoomIn className="w-4 h-4" />
          </button>
          <button
            onClick={() => cyRef.current?.zoom(cyRef.current.zoom() * 0.8)}
            className="p-2 bg-[#141B2D] border border-[#1F2937] hover:border-blue-500 text-slate-300 rounded-lg text-xs"
            title="Zoom Out"
          >
            <ZoomOut className="w-4 h-4" />
          </button>
          <button
            onClick={fetchGraph}
            className="flex items-center gap-1.5 px-3 py-1.5 bg-[#141B2D] border border-[#1F2937] hover:border-blue-500 text-slate-300 rounded-lg text-xs font-mono"
          >
            <RefreshCw className="w-3.5 h-3.5" />
            Refresh
          </button>
        </div>
      </div>

      {graphData?.cycleAccounts && graphData.cycleAccounts.length > 0 && (
        <div className="p-4 bg-orange-500/10 border border-orange-500/30 rounded-xl flex items-center gap-3 text-orange-400 text-xs font-mono">
          <AlertOctagon className="w-5 h-5 flex-shrink-0" />
          <div>
            <strong className="font-bold">Circular Layering Loop Detected: </strong>
            {graphData.cycleAccounts.join(' → ')}
          </div>
        </div>
      )}

      {/* Graph Visualizer Container */}
      <div className="relative bg-[#0E131F] border border-[#1F2937] rounded-xl h-[600px] overflow-hidden shadow-2xl">
        <div ref={containerRef} className="w-full h-full"></div>

        {/* Legend */}
        <div className="absolute bottom-4 left-4 p-3 bg-[#0B0F17]/90 border border-[#1F2937] rounded-lg text-xs font-mono space-y-1.5 backdrop-blur">
          <div className="flex items-center gap-2">
            <span className="w-3 h-3 rounded-full bg-blue-500"></span> Standard Account
          </div>
          <div className="flex items-center gap-2">
            <span className="w-3 h-3 rounded-full bg-red-500"></span> Suspicious Mule / High Risk
          </div>
          <div className="flex items-center gap-2">
            <span className="w-3 h-3 rounded-full bg-orange-500 border border-white"></span> Circular Loop Participant
          </div>
        </div>

        {/* Selected Node Details Drawer */}
        {selectedNode && (
          <div className="absolute top-4 right-4 w-72 p-4 bg-[#0B0F17]/95 border border-[#1F2937] rounded-xl shadow-2xl backdrop-blur text-xs space-y-3 font-mono">
            <div className="flex justify-between items-center border-b border-[#1F2937] pb-2">
              <span className="font-bold text-white text-sm">{selectedNode.label}</span>
              <button onClick={() => setSelectedNode(null)} className="text-slate-400 hover:text-white">&times;</button>
            </div>
            <div className="space-y-1">
              <div className="text-slate-400">Classification: <span className="text-white font-bold">{selectedNode.type}</span></div>
              <div className="text-slate-400">Risk Score: <span className="text-red-400 font-bold">{selectedNode.risk}</span></div>
              <div className="text-slate-400">Cycle Detected: <span className="text-orange-400 font-bold">{selectedNode.isCycle}</span></div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
