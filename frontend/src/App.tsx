import React, { useState } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { Sidebar } from './components/layout/Sidebar';
import { Navbar } from './components/layout/Navbar';
import { Login } from './pages/Login';
import { Overview } from './pages/Overview';
import { LiveTransactions } from './pages/LiveTransactions';
import { Alerts } from './pages/Alerts';
import { Investigations } from './pages/Investigations';
import { NetworkGraph } from './pages/NetworkGraph';
import { AlgorithmLab } from './pages/AlgorithmLab';
import { Simulator } from './pages/Simulator';
import { RuleManagement } from './pages/RuleManagement';
import { CustomerAnalytics } from './pages/CustomerAnalytics';
import { PerformanceMonitoring } from './pages/PerformanceMonitoring';
import { AuditLogs } from './pages/AuditLogs';

const ProtectedLayout: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { isAuthenticated } = useAuth();
  const [collapsed, setCollapsed] = useState(false);

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  return (
    <div className="min-h-screen bg-[#070A0F] text-slate-100 flex">
      <Sidebar collapsed={collapsed} onToggle={() => setCollapsed(!collapsed)} />
      <div className={`flex-1 transition-all duration-300 ${collapsed ? 'ml-20' : 'ml-64'}`}>
        <Navbar collapsed={collapsed} onToggle={() => setCollapsed(!collapsed)} />
        <main className="pt-20 px-6 pb-12 max-w-7xl mx-auto">
          {children}
        </main>
      </div>
    </div>
  );
};

export const App: React.FC = () => {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/" element={<ProtectedLayout><Overview /></ProtectedLayout>} />
          <Route path="/transactions" element={<ProtectedLayout><LiveTransactions /></ProtectedLayout>} />
          <Route path="/alerts" element={<ProtectedLayout><Alerts /></ProtectedLayout>} />
          <Route path="/investigations" element={<ProtectedLayout><Investigations /></ProtectedLayout>} />
          <Route path="/network-graph" element={<ProtectedLayout><NetworkGraph /></ProtectedLayout>} />
          <Route path="/lab" element={<ProtectedLayout><AlgorithmLab /></ProtectedLayout>} />
          <Route path="/simulator" element={<ProtectedLayout><Simulator /></ProtectedLayout>} />
          <Route path="/rules" element={<ProtectedLayout><RuleManagement /></ProtectedLayout>} />
          <Route path="/analytics" element={<ProtectedLayout><CustomerAnalytics /></ProtectedLayout>} />
          <Route path="/monitoring" element={<ProtectedLayout><PerformanceMonitoring /></ProtectedLayout>} />
          <Route path="/audit-logs" element={<ProtectedLayout><AuditLogs /></ProtectedLayout>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
};
