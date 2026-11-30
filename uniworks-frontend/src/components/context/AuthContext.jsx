import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { fetchMe, loginRequest, registerRequest } from '../../services/authService';
import { getToken, setToken } from '../../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [currentUser, setCurrentUser] = useState(null);
  const [loading, setLoading] = useState(true);

  const clear = useCallback(() => {
    setToken(null);
    setCurrentUser(null);
  }, []);

  // On page load, restore the session from the saved token.
  useEffect(() => {
    let active = true;
    (async () => {
      if (!getToken()) {
        setLoading(false);
        return;
      }
      try {
        const me = await fetchMe();
        if (active) setCurrentUser(me);
      } catch {
        if (active) clear();
      } finally {
        if (active) setLoading(false);
      }
    })();
    return () => {
      active = false;
    };
  }, [clear]);

  // Any 401 from a protected call (expired token) logs the user out.
  useEffect(() => {
    window.addEventListener('uniworks:unauthorized', clear);
    return () => window.removeEventListener('uniworks:unauthorized', clear);
  }, [clear]);

  const login = async (email, password) => {
    const user = await loginRequest(email, password);
    setCurrentUser(user);
    return user;
  };

  const register = async (payload) => {
    const user = await registerRequest(payload);
    setCurrentUser(user);
    return user;
  };

  const refreshUser = async () => {
    const me = await fetchMe();
    setCurrentUser(me);
    return me;
  };

  const logout = () => clear();

  return (
    <AuthContext.Provider value={{ currentUser, loading, login, register, logout, refreshUser, isAuthenticated: !!currentUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const c = useContext(AuthContext);
  if (!c) throw new Error('useAuth must be used inside AuthProvider');
  return c;
}
