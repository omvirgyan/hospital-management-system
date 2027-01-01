import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { api, clearTokens, getRefreshToken, storeTokens } from '../lib/api.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [booting, setBooting] = useState(true);

  useEffect(() => {
    let active = true;
    async function restore() {
      try {
        if (getRefreshToken()) await api.refresh();
        else if (!sessionStorage.getItem('astercare.access')) return;
        const me = await api.me();
        if (active) setUser(me);
      } catch {
        clearTokens();
      } finally {
        if (active) setBooting(false);
      }
    }
    restore();
    return () => { active = false; };
  }, []);

  const signIn = useCallback(async (email, password) => {
    const tokens = await api.login({ email, password });
    storeTokens(tokens);
    const me = await api.me();
    setUser(me);
    return me;
  }, []);

  const signUp = useCallback(async (payload) => {
    const tokens = await api.register(payload);
    storeTokens(tokens);
    const me = await api.me();
    setUser(me);
    return me;
  }, []);

  const signOut = useCallback(async () => {
    try { if (sessionStorage.getItem('astercare.access')) await api.post('/api/v1/auth/logout'); }
    catch { /* Clear local session even if the network is unavailable. */ }
    clearTokens();
    setUser(null);
  }, []);

  const value = useMemo(() => ({ user, setUser, booting, signIn, signUp, signOut }), [user, booting, signIn, signUp, signOut]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const value = useContext(AuthContext);
  if (!value) throw new Error('useAuth must be used within AuthProvider');
  return value;
}
