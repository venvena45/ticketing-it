import { createContext, useContext, useState, useEffect } from 'react';
import * as api from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('medit_admin_user');
    return saved ? JSON.parse(saved) : null;
  });

  const [isAuthenticated, setIsAuthenticated] = useState(() => {
    return !!localStorage.getItem('token');
  });

  const [loading, setLoading] = useState(true);

  const fetchCurrentUser = async () => {
    try {
      const res = await api.getMe();
      const userData = res.data?.data || res.data;
      setUser(userData);
      setIsAuthenticated(true);
      localStorage.setItem('medit_admin_user', JSON.stringify(userData));
      return userData;
    } catch (err) {
      console.warn('Sesi tidak valid atau telah kedaluwarsa:', err.message);
      localStorage.removeItem('token');
      localStorage.removeItem('medit_admin_user');
      setUser(null);
      setIsAuthenticated(false);
      return null;
    }
  };

  useEffect(() => {
    const verifySession = async () => {
      const token = localStorage.getItem('token');
      if (!token) {
        setUser(null);
        setIsAuthenticated(false);
        setLoading(false);
        return;
      }
      await fetchCurrentUser();
      setLoading(false);
    };

    verifySession();
  }, []);

  const login = async (email, password) => {
    const res = await api.login(email, password);
    const authData = res.data?.data || res.data;
    localStorage.setItem('token', authData.token);
    
    // Fetch latest fresh profile from DB
    const userData = await fetchCurrentUser();
    return userData;
  };

  const updateUserProfile = async (profileData) => {
    const res = await api.updateProfile(profileData);
    const updated = res.data?.data || res.data;
    setUser((prev) => ({ ...prev, ...updated }));
    localStorage.setItem('medit_admin_user', JSON.stringify({ ...user, ...updated }));
    return updated;
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('medit_admin_user');
    setUser(null);
    setIsAuthenticated(false);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated,
        loading,
        login,
        logout,
        fetchCurrentUser,
        updateUserProfile
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
