import { useState } from 'react'
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom'
import AdminLayout from './pages/AdminLayout'
import BrandsPage from './pages/Brands'
import CategoriesPage from './pages/Categories'
import ProductsPage from './pages/Products'

function App() {
  return (
    <Router>
      <AdminLayout>
        <Routes>
          <Route path="/brands" element={<BrandsPage />} />
          <Route path="/categories" element={<CategoriesPage />} />
          <Route path="/products" element={<ProductsPage />} />
          <Route path="*" element={<Navigate to="/brands" replace />} />
        </Routes>
      </AdminLayout>
    </Router>
  )
}

export default App
