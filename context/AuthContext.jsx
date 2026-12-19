import { createContext, useCallback, useContext, useMemo, useState } from 'react';
import { session } from '../services/api.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [current, setCurrent] = useState(() => session.load());

  const signIn = useCallback((token, user) => {
    const value = { token, user };
    session.save(value);
    setCurrent(value);
  }, []);

  const signOut = useCallback(() => {
    session.clear();
    setCurrent(null);
  }, []);

  const value = useMemo(
    () => ({ user: current?.user ?? null, token: current?.token ?? null, signIn, signOut }),
    [current, signIn, signOut]
  );
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
