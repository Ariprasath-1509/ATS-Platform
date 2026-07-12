import { Route, Routes } from 'react-router-dom'
import { RequireAuth } from './auth/RequireAuth'
import { AppShell } from './layout/AppShell'
import { Dashboard } from './pages/Dashboard'
import { CandidateSearch } from './pages/CandidateSearch'
import { Candidates } from './pages/Candidates'
import { Pipeline } from './pages/Pipeline'
import { Offers } from './pages/Offers'
import { Htd } from './pages/Htd'
import { Demand } from './pages/Demand'
import { Admin } from './pages/Admin'
import { Dpa } from './pages/Dpa'
import { Pkg } from './pages/Pkg'
import { Reports } from './pages/Reports'

function App() {
  return (
    <RequireAuth>
      <AppShell>
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/candidates/search" element={<CandidateSearch />} />
          <Route path="/candidates" element={<Candidates />} />
          <Route path="/pipeline" element={<Pipeline />} />
          <Route path="/offers" element={<Offers />} />
          <Route path="/htd" element={<Htd />} />
          <Route path="/clients" element={<Demand />} />
          <Route path="/admin" element={<Admin />} />
          <Route path="/dpa" element={<Dpa />} />
          <Route path="/pkg" element={<Pkg />} />
          <Route path="/reports" element={<Reports />} />
        </Routes>
      </AppShell>
    </RequireAuth>
  )
}

export default App
