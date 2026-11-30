import React from 'react';
import { NavLink } from 'react-router-dom';
import {
  LayoutDashboard,
  Activity,
  AlertTriangle,
  FolderSearch,
  Share2,
  Sliders,
  Cpu,
  PlayCircle,
  BarChart3,
  FileText,
  ShieldAlert,
  Users
} from 'lucide-react';

interface SidebarProps {
  collapsed: boolean;
  onToggle: () => void;
}

export const Sidebar: React.FC<SidebarProps> = ({ collapsed }) => {
  const links = [
    { to: '/', label: 'Overview', icon: LayoutDashboard },
    { to: '/transactions', label: 'Live Monitor', icon: Activity },
    { to: '/alerts', label: 'Fraud Alerts', icon: AlertTriangle },
    { to: '/investigations', label: 'Investigations', icon: FolderSearch },
    { to: '/network-graph', label: 'Fraud Graph', icon: Share2 },
    { to: '/lab', label: 'Algorithm Lab', icon: Cpu, highlight: true },
    { to: '/simulator', label: 'Simulator', icon: PlayCircle },
    { to: '/analytics', label: 'Customer Risk', icon: Users },
    { to: '/rules', label: 'Rule Config', icon: Sliders },
    { to: '/monitoring', label: 'Telemetry & Ops', icon: BarChart3 },
    { to: '/audit-logs', label: 'Audit Logs', icon: FileText },
  ];

  return (
    <aside
      className={`fixed top-0 left-0 h-screen bg-[#0E131F] border-r border-[#1F2937] transition-all duration-300 z-30 flex flex-col ${
        collapsed ? 'w-20' : 'w-64'
      }`}
    >
      {/* Brand Header */}
      <div className="h-16 flex items-center px-5 border-b border-[#1F2937] gap-3">
        <div className="p-2 bg-blue-600/20 text-blue-500 rounded-lg flex-shrink-0">
          <ShieldAlert className="w-6 h-6" />
        </div>
        {!collapsed && (
          <div className="flex flex-col">
            <span className="font-bold text-lg text-white tracking-tight flex items-center gap-1.5">
              FraudShield <span className="text-[10px] bg-blue-500/20 text-blue-400 font-mono px-1.5 py-0.5 rounded border border-blue-500/30">PRO</span>
            </span>
            <span className="text-[11px] text-slate-400 font-mono">v1.2 Real-Time Engine</span>
          </div>
        )}
      </div>

      {/* Navigation Links */}
      <nav className="flex-1 overflow-y-auto px-3 py-4 space-y-1">
        {links.map((link) => {
          const Icon = link.icon;
          return (
            <NavLink
              key={link.to}
              to={link.to}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3.5 py-2.5 rounded-lg text-sm font-medium transition-colors ${
                  isActive
                    ? 'bg-blue-600 text-white shadow-lg shadow-blue-600/20'
                    : 'text-slate-400 hover:text-slate-100 hover:bg-[#161F30]'
                } ${link.highlight && !isActive ? 'border border-blue-500/30 text-blue-300 bg-blue-950/20' : ''}`
              }
              title={collapsed ? link.label : undefined}
            >
              <Icon className="w-5 h-5 flex-shrink-0" />
              {!collapsed && <span>{link.label}</span>}
              {!collapsed && link.highlight && (
                <span className="ml-auto text-[10px] bg-blue-500 text-white px-1.5 py-0.5 rounded font-mono">DSA</span>
              )}
            </NavLink>
          );
        })}
      </nav>

      {/* Footer Info */}
      {!collapsed && (
        <div className="p-4 border-t border-[#1F2937] text-xs text-slate-500 font-mono">
          <div className="flex items-center gap-2 mb-1">
            <span className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></span>
            <span className="text-slate-300">Engine Online</span>
          </div>
          <div>Port 8080 • Spring Boot 3.3</div>
        </div>
      )}
    </aside>
  );
};
