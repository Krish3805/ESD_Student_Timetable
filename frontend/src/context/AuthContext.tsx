import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { apiFetch, ApiRequestError, getStoredToken, setStoredToken } from '../api/client';
import type { UserProfile } from '../types/erp';

interface AuthContextValue {
  user: UserProfile | null;
  token: string | null;
  loading: boolean;
  authError: string | null;
  applyToken: (newToken: string) => Promise<UserProfile | null>;
  refreshProfile: () => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [token, setTokenState] = useState<string | null>(() => getStoredToken());
  const [user, setUser] = useState<UserProfile | null>(null);
  const [loading, setLoading] = useState<boolean>(() => Boolean(getStoredToken()));
  const [authError, setAuthError] = useState<string | null>(null);

  const logout = useCallback(() => {
    setStoredToken(null);
    setTokenState(null);
    setUser(null);
    setAuthError(null);
  }, []);

  const loadProfile = useCallback(async (activeToken: string): Promise<UserProfile | null> => {
    setStoredToken(activeToken);
    setTokenState(activeToken);
    setLoading(true);
    setAuthError(null);
    try {
      const profile = await apiFetch<UserProfile>('/api/auth/me');
      setUser(profile);
      return profile;
    } catch (err) {
      setStoredToken(null);
      setTokenState(null);
      setUser(null);
      if (err instanceof ApiRequestError) {
        setAuthError(err.message);
      } else {
        setAuthError('Unable to verify session with server.');
      }
      return null;
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (token) {
      void loadProfile(token);
    } else {
      setLoading(false);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const applyToken = useCallback(
    async (newToken: string) => loadProfile(newToken),
    [loadProfile]
  );

  const refreshProfile = useCallback(async () => {
    if (token) {
      await loadProfile(token);
    }
  }, [token, loadProfile]);

  return (
    <AuthContext.Provider value={{ user, token, loading, authError, applyToken, refreshProfile, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return ctx;
}
