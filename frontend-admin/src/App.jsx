import { useState, useEffect, useCallback } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import Layout from './components/Layout';
import Dashboard from './pages/Dashboard';
import Tickets from './pages/Tickets';
import Users from './pages/Users';
import Technicians from './pages/Technicians';
import MasterData from './pages/MasterData';
import Reports from './pages/Reports';
import Settings from './pages/Settings';
import Login from './pages/Login';
import * as api from './services/api';

export default function App() {
  const { isAuthenticated, loading: authLoading } = useAuth();
  const [tickets, setTickets] = useState([]);
  const [technicians, setTechnicians] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedTicket, setSelectedTicket] = useState(null);

  const fetchAppData = useCallback(async () => {
    try {
      const [tRes, techRes, deptRes, catRes] = await Promise.all([
        api.getTickets(),
        api.getTechnicians(),
        api.getDepartments(),
        api.getCategories()
      ]);

      const ticketsData = tRes.data?.data || tRes.data || [];
      const techsData = techRes.data?.data || techRes.data || [];
      const deptsData = deptRes.data?.data || deptRes.data || [];
      const catsData = catRes.data?.data || catRes.data || [];

      setTickets(ticketsData);
      setTechnicians(techsData);
      setDepartments(deptsData);
      setCategories(catsData);
    } catch (err) {
      console.error('Error fetching application data from database:', err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (isAuthenticated) {
      setLoading(true);
      fetchAppData();
    } else {
      setLoading(false);
    }
  }, [isAuthenticated, fetchAppData]);

  const handleCreateTicket = async (newTicket) => {
    await fetchAppData();
  };

  const handleUpdateTicket = async (updatedTicket) => {
    setTickets((prev) => prev.map((t) => (t.id === updatedTicket.id ? { ...t, ...updatedTicket } : t)));
    setSelectedTicket(updatedTicket);
    await fetchAppData();
  };

  if (authLoading || (isAuthenticated && loading)) {
    return (
      <div className="min-h-screen flex flex-col items-center justify-center bg-slate-50 text-slate-700">
        <div className="w-12 h-12 border-4 border-secondary border-t-transparent rounded-full animate-spin mb-4"></div>
        <p className="font-bold text-sm tracking-wide">Memuat Sistem IT & Sinkronisasi Database MedIT...</p>
      </div>
    );
  }

  if (!isAuthenticated) {
    return (
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    );
  }

  return (
    <Layout
      tickets={tickets}
      departments={departments}
      categories={categories}
      technicians={technicians}
      onCreateTicket={handleCreateTicket}
      onUpdateTicket={handleUpdateTicket}
      selectedTicket={selectedTicket}
      onSelectTicket={setSelectedTicket}
      onCloseDetailModal={() => setSelectedTicket(null)}
    >
      <Routes>
        <Route
          path="/"
          element={
            <Dashboard
              tickets={tickets}
              technicians={technicians}
              onSelectTicket={setSelectedTicket}
            />
          }
        />
        <Route
          path="/tickets"
          element={
            <Tickets
              tickets={tickets}
              departments={departments}
              categories={categories}
              technicians={technicians}
              onSelectTicket={setSelectedTicket}
              onOpenCreateModal={() => {}}
            />
          }
        />
        <Route
          path="/users"
          element={<Users onUserChange={fetchAppData} />}
        />
        <Route
          path="/technicians"
          element={<Technicians />}
        />
        <Route
          path="/master-data"
          element={
            <MasterData
              departments={departments}
              categories={categories}
              onRefresh={fetchAppData}
            />
          }
        />
        <Route
          path="/reports"
          element={
            <Reports
              tickets={tickets}
              technicians={technicians}
              departments={departments}
            />
          }
        />
        <Route path="/settings" element={<Settings onSettingsUpdated={fetchAppData} />} />
        <Route path="/login" element={<Navigate to="/" replace />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </Layout>
  );
}
