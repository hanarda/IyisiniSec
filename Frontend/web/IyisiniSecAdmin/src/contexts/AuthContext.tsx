import React, { createContext, useContext, useState, useEffect, useCallback, type ReactNode } from 'react';
import { jwtDecode } from 'jwt-decode';
import { useLogoutMutation } from '../app/authApi';

// JWT Token içindeki claims yapısı (Keycloak)
interface JwtPayload {
  exp: number;
  iat: number;
  sub: string;
  preferred_username?: string;
  email?: string;
  realm_access?: {
    roles: string[];
  };
  resource_access?: {
    [key: string]: {
      roles: string[];
    };
  };
}

interface User {
  id: string;
  username?: string;
  email?: string;
  roles: string[];
}

interface AuthContextType {
  isAuthenticated: boolean;
  isAdmin: boolean;
  user: User | null;
  token: string | null;
  isLoading: boolean;
  login: (accessToken: string, refreshToken: string) => void;
  logout: () => Promise<void>;
  checkAuth: () => boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const useAuth = (): AuthContextType => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

const ADMIN_ROLE = 'admin';

// Token'dan user bilgilerini çıkaran fonksiyon
const extractUserFromToken = (token: string): User | null => {
  try {
    const decoded = jwtDecode<JwtPayload>(token);
    
    // Keycloak realm_access içindeki rolleri al
    const realmRoles = decoded.realm_access?.roles || [];
    
    // Resource access içindeki rolleri de kontrol et
    const resourceRoles = Object.values(decoded.resource_access || {})
      .flatMap(resource => resource.roles || []);
    
    const allRoles = [...new Set([...realmRoles, ...resourceRoles])];
    
    return {
      id: decoded.sub,
      username: decoded.preferred_username,
      email: decoded.email,
      roles: allRoles,
    };
  } catch (error) {
    console.error('Token decode error:', error);
    return null;
  }
};

// Token'ın expired olup olmadığını kontrol et
const isTokenExpired = (token: string): boolean => {
  try {
    const decoded = jwtDecode<JwtPayload>(token);
    const currentTime = Date.now() / 1000;
    return decoded.exp < currentTime;
  } catch {
    return true;
  }
};

interface AuthProviderProps {
  children: ReactNode;
}

export const AuthProvider: React.FC<AuthProviderProps> = ({ children }) => {
  const [isLoading, setIsLoading] = useState(true);
  const [user, setUser] = useState<User | null>(null);
  const [token, setToken] = useState<string | null>(null);
  
  const [logoutMutation] = useLogoutMutation();

  // Auth durumunu kontrol et
  const checkAuth = useCallback((): boolean => {
    const storedToken = localStorage.getItem('adminToken');
    
    if (!storedToken || isTokenExpired(storedToken)) {
      setUser(null);
      setToken(null);
      localStorage.removeItem('adminToken');
      localStorage.removeItem('adminRefreshToken');
      return false;
    }
    
    const extractedUser = extractUserFromToken(storedToken);
    setUser(extractedUser);
    setToken(storedToken);
    return true;
  }, []);

  // İlk yüklemede auth kontrolü
  useEffect(() => {
    checkAuth();
    setIsLoading(false);
  }, [checkAuth]);

  // Login fonksiyonu
  const login = useCallback((accessToken: string, refreshToken: string) => {
    localStorage.setItem('adminToken', accessToken);
    localStorage.setItem('adminRefreshToken', refreshToken);
    
    const extractedUser = extractUserFromToken(accessToken);
    setUser(extractedUser);
    setToken(accessToken);
  }, []);

  // Logout fonksiyonu
  const logout = useCallback(async () => {
    const refreshToken = localStorage.getItem('adminRefreshToken');
    
    try {
      if (refreshToken) {
        await logoutMutation({ RefreshToken: refreshToken }).unwrap();
      }
    } catch (error) {
      console.error('Logout API error:', error);
    } finally {
      // Her durumda local storage'ı temizle
      localStorage.removeItem('adminToken');
      localStorage.removeItem('adminRefreshToken');
      setUser(null);
      setToken(null);
    }
  }, [logoutMutation]);

  const isAuthenticated = !!token && !!user;
  const isAdmin = user?.roles.includes(ADMIN_ROLE) || false;

  const value: AuthContextType = {
    isAuthenticated,
    isAdmin,
    user,
    token,
    isLoading,
    login,
    logout,
    checkAuth,
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
};

export default AuthContext;
