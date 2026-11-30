import React, { createContext, useContext, useState, useEffect } from 'react';
import { AuthResponse } from '../types';
import { api } from '../api/client';

interface AuthContextType {
  user: AuthResponse | null;
  login: (data: any) => Promise<void>;
  logout: () => void;
  isAuthenticated: boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<AuthResponse | null>(() => {
    const saved = localStorage.getItem('fraudshield_user');
    return saved ? JSON.parse(saved) : null;
  });

  const login = async (credentials: any) => {
    const res = await api.login(credentials);
    localStorage.setItem('fraudshield_token', res.token);
    localStorage.setItem('fraudshield_user', JSON.stringify(res));
    setUser(res);
  };

  const logout = () => {
    localStorage.removeItem('fraudshield_token');
    localStorage.removeItem('fraudshield_user');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, logout, isAuthenticated: !!user }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within an AuthProvider');
  return context;
};
