import { useState } from 'react'
import AdminLayout from './pages/AdminLayout'

function App() {
  const [count, setCount] = useState(0)

  return (
    <AdminLayout>
      <div className="max-w-3xl mx-auto">
        <div className="flex items-center gap-4 py-6">
          <h2 className="text-2xl font-semibold text-slate-800">Welcome to the Admin</h2>
        </div>

        <div className="card bg-white p-6 rounded-md shadow-sm">
          <p className="mb-4">This area is a placeholder — replace with your dashboard widgets or routes.</p>
          <div className="flex items-center gap-4">
            <button onClick={() => setCount((c) => c + 1)} className="px-4 py-2 bg-teal-500 text-white rounded-md">Click me</button>
            <div>count is <strong>{count}</strong></div>
          </div>
        </div>
      </div>
    </AdminLayout>
  )
}

export default App
