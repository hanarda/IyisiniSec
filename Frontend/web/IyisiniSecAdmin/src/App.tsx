import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider, useAuth } from './contexts/AuthContext'
import AdminLayout from './pages/AdminLayout'
import Dashboard from './pages/Dashboard'
import BrandsPage from './pages/Brands'
import CategoriesPage from './pages/Categories'
import ProductsPage from './pages/Products'
import BulkOperationsPage from './pages/BulkOperations'
import Login from './pages/Login'
import Unauthorized from './pages/Unauthorized'
import UsersPage from './pages/Users'
import DietaryPreferencesPage from './pages/DietaryPreferences'
import ProductReview from './pages/ProductReview'

// Protected Route komponenti - Auth Context kullanıyor
const ProtectedRoute: React.FC<{ children: React.ReactNode; requireAdmin?: boolean }> = ({ 
  children, 
  requireAdmin = true 
}) => {
  const { isAuthenticated, isAdmin, isLoading } = useAuth();

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-neutral">
        <div className="animate-spin w-8 h-8 border-4 border-primary border-t-transparent rounded-full"></div>
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (requireAdmin && !isAdmin) {
    return <Navigate to="/unauthorized" replace />;
  }

  return <>{children}</>;
};

// App Routes - AuthProvider içinde olmalı
const AppRoutes = () => {
  return (
    <Routes>
      {/* Public Routes */}
      <Route path="/login" element={<Login />} />
      <Route path="/unauthorized" element={<Unauthorized />} />
      
      {/* Protected Routes - AdminLayout içinde */}
      <Route
        path="/*"
        element={
          <ProtectedRoute requireAdmin={true}>
            <AdminLayout>
              <Routes>
                <Route path="/" element={<Dashboard />} />
                <Route path="/brands" element={<BrandsPage />} />
                <Route path="/categories" element={<CategoriesPage />} />
                <Route path="/products" element={<ProductsPage />} />
                <Route path="/users" element={<UsersPage />} />
                <Route path="/preferences/dietary" element={<DietaryPreferencesPage />} />
                <Route path="/products/review/:id" element={<ProductReview />} />
                <Route path="/bulk-operations" element={<BulkOperationsPage />} />
                <Route path="*" element={<Navigate to="/" replace />} />
              </Routes>
            </AdminLayout>
          </ProtectedRoute>
        }
      />
    </Routes>
  );
};

function App() {
  return (
    <Router>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </Router>
  )
}

export default App
