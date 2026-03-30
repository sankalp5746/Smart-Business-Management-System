// =============================================
// Auth Context — Global Authentication State
// =============================================
// Provides auth state (user, token, role, companyId)
// to all components via React Context.
//
// KEY FUNCTIONS:
// - login(data)  → Store token & user info
// - logout()     → Clear all auth data
// - isAuthenticated → Check if user is logged in

import { createContext, useContext, useState, useEffect } from 'react';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  // On mount, restore auth state from localStorage
  useEffect(() => {
    const token = localStorage.getItem('token');
    if (token) {
      setUser({
        token,
        userId: localStorage.getItem('userId'),
        name: localStorage.getItem('name'),
        email: localStorage.getItem('email'),
        role: localStorage.getItem('role'),
        companyId: localStorage.getItem('companyId'),
        companyName: localStorage.getItem('companyName'),
      });
    }
    setLoading(false);
  }, []);

  // LOGIN — Store auth data in localStorage + state
  const login = (data) => {
    localStorage.setItem('token', data.token);
    localStorage.setItem('userId', data.userId);
    localStorage.setItem('name', data.name);
    localStorage.setItem('email', data.email);
    localStorage.setItem('role', data.role);
    localStorage.setItem('companyId', data.companyId);
    localStorage.setItem('companyName', data.companyName);
    setUser(data);
  };

  // LOGOUT — Clear all stored auth data
  const logout = () => {
    localStorage.clear();
    setUser(null);
  };

  const value = {
    user,
    login,
    logout,
    loading,
    isAuthenticated: !!user,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

// Custom hook for easy access to auth context
export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
}
