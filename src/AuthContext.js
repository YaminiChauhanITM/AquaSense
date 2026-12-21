import React, { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { getCurrentUser, login as loginApi, logout as logoutApi, refreshSession, register as registerApi, setAccessToken } from './api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const handleSessionExpired = () => setUser(null);
    window.addEventListener('aquasense:session-expired', handleSessionExpired);

    refreshSession()
      .then(async ({ data }) => {
        setAccessToken(data.accessToken);
        const me = await getCurrentUser();
        setUser(me.data);
      })
      .catch(() => setUser(null))
      .finally(() => setLoading(false));

    return () => window.removeEventListener('aquasense:session-expired', handleSessionExpired);
  }, []);

  const login = async (credentials) => {
    const { data } = await loginApi(credentials);
    setAccessToken(data.accessToken);
    setUser(data.user);
    return data.user;
  };

  const register = async (request) => {
    const { data } = await registerApi(request);
    setAccessToken(data.accessToken);
    setUser(data.user);
    return data.user;
  };

  const logout = async () => {
    try { await logoutApi(); } finally { setAccessToken(null); setUser(null); }
  };

  const value = useMemo(() => ({ user, loading, login, register, logout }), [user, loading]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
