import React from 'react';
import { useAuth } from '../../context/AuthContext';
import { Menu, LogOut, Bell, ShieldCheck, User } from 'lucide-react';

interface NavbarProps {
  collapsed: boolean;
  onToggle: () => void;
}

export const Navbar: React.FC<NavbarProps> = ({ collapsed, onToggle }) => {
  const { user, logout } = useAuth();

  return (
    <header
      className={`fixed top-0 right-0 h-16 bg-[#0B0F17]/90 backdrop-blur-md border-b border-[#1F2937] transition-all duration-300 z-20 flex items-center justify-between px-6 ${
        collapsed ? 'left-20' : 'left-64'
      }`}
    >
      <div className="flex items-center gap-4">
        <button
          onClick={onToggle}
          className="p-2 text-slate-400 hover:text-white hover:bg-[#161F30] rounded-lg transition-colors"
          title="Toggle Navigation"
        >
          <Menu className="w-5 h-5" />
        </button>
        <div className="hidden sm:flex items-center gap-2">
          <span className="text-xs px-2 py-0.5 rounded bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 font-mono flex items-center gap-1.5">
            <span className="w-1.5 h-1.5 rounded-full bg-emerald-400"></span>
            Kafka Stream Active
          </span>
          <span className="text-xs text-slate-500 font-mono">| p95: 14.2 µs</span>
        </div>
      </div>

      <div className="flex items-center gap-4">
        <div className="hidden md:flex flex-col text-right">
          <span className="text-sm font-semibold text-white leading-tight">{user?.fullName || 'Analyst Session'}</span>
          <span className="text-[11px] text-blue-400 font-mono">{user?.role || 'ROLE_FRAUD_ANALYST'}</span>
        </div>

        <button
          onClick={logout}
          className="flex items-center gap-1.5 text-xs text-slate-400 hover:text-red-400 hover:bg-red-500/10 px-3 py-1.5 rounded-lg border border-[#1F2937] transition-colors"
          title="Sign Out"
        >
          <LogOut className="w-4 h-4" />
          <span className="hidden sm:inline">Logout</span>
        </button>
      </div>
    </header>
  );
};
