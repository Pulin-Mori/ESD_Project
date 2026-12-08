import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { getCurrentUser, logoutUser, TOKEN_STORAGE_KEY } from '../api';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  const fetchProfile = useCallback(async () => {
    const token = localStorage.getItem(TOKEN_STORAGE_KEY);
    if (!token) {
      setUser(null);
      setLoading(false);
      return null;
    }

    try {
      const profile = await getCurrentUser();
      setUser(profile);
      return profile;
    } catch {
      localStorage.removeItem(TOKEN_STORAGE_KEY);
      setUser(null);
      return null;
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchProfile();
  }, [fetchProfile]);

  const loginWithToken = useCallback(
    async (token) => {
      localStorage.setItem(TOKEN_STORAGE_KEY, token);
      setLoading(true);
      return fetchProfile();
    },
    [fetchProfile]
  );

  const logout = useCallback(async () => {
    try {
      await logoutUser();
    } catch {
      // Ignore network errors during logout cleanup
    } finally {
      localStorage.removeItem(TOKEN_STORAGE_KEY);
      setUser(null);
    }
  }, []);

  const isAdmin = Boolean(user && (user.admin || user.role === 'ROLE_ADMIN'));

  const value = useMemo(
    () => ({
      user,
      loading,
      isAdmin,
      isAuthenticated: Boolean(user),
      loginWithToken,
      logout
    }),
    [user, loading, isAdmin, loginWithToken, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = () => useContext(AuthContext);
