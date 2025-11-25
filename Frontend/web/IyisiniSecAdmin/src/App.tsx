import { useState } from 'react'
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom'
import AdminLayout from './pages/AdminLayout'
import Dashboard from './pages/Dashboard'
import BrandsPage from './pages/Brands'
import CategoriesPage from './pages/Categories'
import ProductsPage from './pages/Products'
import BulkOperationsPage from './pages/BulkOperations'

function App() {
  return (
    <Router>
      <AdminLayout>
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/brands" element={<BrandsPage />} />
          <Route path="/categories" element={<CategoriesPage />} />
          <Route path="/products" element={<ProductsPage />} />
          <Route path="/bulk-operations" element={<BulkOperationsPage />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AdminLayout>
    </Router>
  )
}

export default App
