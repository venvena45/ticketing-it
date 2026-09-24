import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { PriorityBadge, StatusBadge } from '../components/Badges';
import * as api from '../services/api';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  ArcElement,
  Title,
  Tooltip,
  Legend,
  Filler
} from 'chart.js';
import { Line, Doughnut } from 'react-chartjs-2';

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  ArcElement,
  Title,
  Tooltip,
  Legend,
  Filler
);

export default function Dashboard({ tickets = [], technicians = [], onSelectTicket }) {
  const { user } = useAuth();
  const [dashboardData, setDashboardData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchStats = async () => {
      try {
        const res = await api.getDashboard();
        setDashboardData(res.data?.data || res.data);
      } catch (err) {
        console.error('Error fetching dashboard stats:', err);
      } finally {
        setLoading(false);
      }
    };
    fetchStats();
  }, [tickets]);

  const counts = dashboardData?.counts || {
    total: tickets.length,
    active: tickets.filter((t) => ['OPEN', 'ASSIGNED', 'IN_PROGRESS', 'WAITING_USER'].includes(t.status)).length,
    resolved: tickets.filter((t) => ['RESOLVED', 'CLOSED'].includes(t.status)).length,
    critical: tickets.filter((t) => t.priority === 'CRITICAL' && !['RESOLVED', 'CLOSED'].includes(t.status)).length,
    techniciansCount: technicians.length,
    slaCompliance: 100
  };

  const priorityCounts = dashboardData?.priorities || {
    CRITICAL: tickets.filter((t) => t.priority === 'CRITICAL').length,
    HIGH: tickets.filter((t) => t.priority === 'HIGH').length,
    MEDIUM: tickets.filter((t) => t.priority === 'MEDIUM').length,
    LOW: tickets.filter((t) => t.priority === 'LOW').length
  };

  const categoryData = {
    labels: ['CRITICAL', 'HIGH', 'MEDIUM', 'LOW'],
    datasets: [
      {
        data: [
          priorityCounts.CRITICAL || 0,
          priorityCounts.HIGH || 0,
          priorityCounts.MEDIUM || 0,
          priorityCounts.LOW || 0
        ],
        backgroundColor: ['#dc2626', '#ea580c', '#2563eb', '#16a34a'],
        borderWidth: 2,
        borderColor: '#ffffff'
      }
    ]
  };

  // Group tickets into 4 time buckets from database timestamps
  const now = Date.now();
  const weekMs = 7 * 24 * 3600 * 1000;
  const w1 = tickets.filter((t) => now - new Date(t.createdAt).getTime() <= weekMs).length;
  const w2 = tickets.filter((t) => now - new Date(t.createdAt).getTime() > weekMs && now - new Date(t.createdAt).getTime() <= 2 * weekMs).length;
  const w3 = tickets.filter((t) => now - new Date(t.createdAt).getTime() > 2 * weekMs && now - new Date(t.createdAt).getTime() <= 3 * weekMs).length;
  const w4 = tickets.filter((t) => now - new Date(t.createdAt).getTime() > 3 * weekMs).length;

  const lineChartData = {
    labels: ['Minggu 4 Lalu', 'Minggu 3 Lalu', 'Minggu 2 Lalu', 'Minggu Ini'],
    datasets: [
      {
        label: 'Volume Tiket Masuk',
        data: [w4, w3, w2, w1],
        borderColor: '#0051d5',
        backgroundColor: 'rgba(0, 81, 213, 0.1)',
        tension: 0.3,
        fill: true
      }
    ]
  };

  return (
    <div className="space-y-6">
      {/* Personalized Greeting Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 text-xs text-slate-500 mb-1">
            <span>Portal Administrator</span>
            <span>/</span>
            <span className="text-secondary font-semibold">Dashboard Live</span>
          </div>
          <h1 className="text-2xl font-bold text-slate-900 tracking-tight">
            Selamat Datang, {user?.name || 'Administrator'}
          </h1>
          <p className="text-xs text-slate-500">
            Peran: <strong className="text-slate-800 font-semibold">{user?.role}</strong> • Unit:{' '}
            <strong className="text-secondary font-semibold">{user?.division || 'Instalasi SIMRS & IT'}</strong> • Data Single Source of Truth
          </p>
        </div>

        <div className="flex items-center gap-2">
          <span className="px-3 py-1 rounded-full bg-emerald-50 border border-emerald-200 text-xs font-bold text-emerald-800 flex items-center gap-1.5">
            <span className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></span>
            <span>Database Terhubung Real-Time</span>
          </span>
        </div>
      </div>

      {/* Critical Alert Banner */}
      {counts.critical > 0 && (
        <div className="p-4 rounded-xl bg-gradient-to-r from-red-600 to-red-700 text-white shadow-md flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-lg bg-white/20 backdrop-blur-md flex items-center justify-center flex-shrink-0">
              <span className="material-symbols-outlined text-[24px] text-white animate-bounce">e911_emergency</span>
            </div>
            <div>
              <div className="flex items-center gap-2">
                <span className="text-xs font-bold uppercase tracking-wider bg-white/20 px-2 py-0.5 rounded">Triage Darurat</span>
                <span className="text-xs font-semibold text-red-100">Code Blue IT Terdeteksi</span>
              </div>
              <p className="text-sm font-bold mt-0.5">{counts.critical} Tiket Kritis Memerlukan Tindakan Cepat (SLA 4 Jam)</p>
            </div>
          </div>
          <button
            onClick={() => onSelectTicket(tickets.find((t) => t.priority === 'CRITICAL'))}
            className="px-4 py-2 rounded-lg bg-white text-red-700 text-xs font-bold hover:bg-red-50 shadow-sm active:scale-95 transition-all flex-shrink-0"
          >
            Inspeksi Tiket Kritis →
          </button>
        </div>
      )}

      {/* Summary KPI Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <span className="text-xs font-bold text-slate-500 uppercase tracking-wide">Total Laporan Tiket</span>
            <div className="w-9 h-9 rounded-xl bg-blue-50 text-secondary flex items-center justify-center">
              <span className="material-symbols-outlined text-[20px]">receipt_long</span>
            </div>
          </div>
          <div className="mt-3">
            <div className="text-3xl font-bold text-slate-900">{counts.total}</div>
            <p className="text-xs text-slate-400 mt-1">Berdasarkan hak akses ({user?.role})</p>
          </div>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <span className="text-xs font-bold text-slate-500 uppercase tracking-wide">Tiket Sedang Aktif</span>
            <div className="w-9 h-9 rounded-xl bg-amber-50 text-amber-600 flex items-center justify-center">
              <span className="material-symbols-outlined text-[20px]">pending_actions</span>
            </div>
          </div>
          <div className="mt-3">
            <div className="text-3xl font-bold text-amber-600">{counts.active}</div>
            <p className="text-xs text-slate-400 mt-1">Dalam proses penanganan teknisi</p>
          </div>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <span className="text-xs font-bold text-slate-500 uppercase tracking-wide">Tiket Selesai (Resolved)</span>
            <div className="w-9 h-9 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center">
              <span className="material-symbols-outlined text-[20px]">task_alt</span>
            </div>
          </div>
          <div className="mt-3">
            <div className="text-3xl font-bold text-emerald-600">{counts.resolved}</div>
            <p className="text-xs text-emerald-700 font-semibold mt-1">SLA Compliance: {counts.slaCompliance}%</p>
          </div>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <span className="text-xs font-bold text-slate-500 uppercase tracking-wide">Teknisi Aktif</span>
            <div className="w-9 h-9 rounded-xl bg-primary-light text-primary flex items-center justify-center">
              <span className="material-symbols-outlined text-[20px]">engineering</span>
            </div>
          </div>
          <div className="mt-3">
            <div className="text-3xl font-bold text-primary">{counts.techniciansCount}</div>
            <p className="text-xs text-slate-500 mt-1">Terdaftar aktif di database</p>
          </div>
        </div>
      </div>

      {/* Analytics Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 bg-white p-5 rounded-2xl border border-slate-200 shadow-sm space-y-4">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-sm font-bold text-slate-900">Tren Volume Tiket Mingguan</h2>
              <p className="text-xs text-slate-500">Dihitung otomatis dari riwayat database</p>
            </div>
          </div>
          <div className="h-64">
            <Line
              data={lineChartData}
              options={{
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                  legend: { position: 'top', labels: { boxWidth: 12, font: { size: 11 } } }
                },
                scales: {
                  y: { beginAtZero: true, grid: { color: '#f1f5f9' }, ticks: { stepSize: 1 } },
                  x: { grid: { display: false } }
                }
              }}
            />
          </div>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm space-y-4">
          <div>
            <h2 className="text-sm font-bold text-slate-900">Distribusi Prioritas Tiket</h2>
            <p className="text-xs text-slate-500">Data live dari database</p>
          </div>
          <div className="h-56 relative flex items-center justify-center">
            <Doughnut
              data={categoryData}
              options={{
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                  legend: { position: 'bottom', labels: { boxWidth: 10, font: { size: 10 } } }
                }
              }}
            />
          </div>
        </div>
      </div>

      {/* Recent Tickets & Registered Technicians */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden flex flex-col">
          <div className="p-4 border-b border-slate-200 flex items-center justify-between">
            <div className="flex items-center gap-2">
              <span className="material-symbols-outlined text-secondary text-[20px]">dynamic_feed</span>
              <h2 className="text-sm font-bold text-slate-900">Daftar Tiket Gangguan Terkini</h2>
            </div>
          </div>

          <div className="overflow-x-auto flex-1">
            <table className="w-full text-left text-xs">
              <thead className="bg-slate-50 text-slate-500 border-b border-slate-200 uppercase font-bold text-[10px]">
                <tr>
                  <th className="px-4 py-3">ID & Waktu</th>
                  <th className="px-4 py-3">Subjek & Lokasi</th>
                  <th className="px-4 py-3">Prioritas</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Teknisi</th>
                  <th className="px-4 py-3 text-right">Aksi</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {tickets.slice(0, 5).map((t) => (
                  <tr key={t.id} className="hover:bg-slate-50/80 transition-colors">
                    <td className="px-4 py-3 whitespace-nowrap font-mono font-bold text-slate-700">
                      {t.code}
                    </td>
                    <td className="px-4 py-3 min-w-[220px]">
                      <p className="font-semibold text-slate-900 line-clamp-1">{t.title}</p>
                      <p className="text-[11px] text-slate-500 line-clamp-1">{t.department}</p>
                    </td>
                    <td className="px-4 py-3 whitespace-nowrap">
                      <PriorityBadge priority={t.priority} />
                    </td>
                    <td className="px-4 py-3 whitespace-nowrap">
                      <StatusBadge status={t.status} />
                    </td>
                    <td className="px-4 py-3 whitespace-nowrap">
                      {t.assignee ? (
                        <span className="font-medium text-slate-700">{t.assignee.name}</span>
                      ) : (
                        <span className="text-slate-400 italic">Belum ditugaskan</span>
                      )}
                    </td>
                    <td className="px-4 py-3 whitespace-nowrap text-right">
                      <button
                        onClick={() => onSelectTicket(t)}
                        className="px-2.5 py-1 bg-slate-100 hover:bg-secondary hover:text-white rounded text-[11px] font-bold text-slate-700 transition-colors"
                      >
                        Kelola
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-4 space-y-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <span className="material-symbols-outlined text-secondary text-[20px]">engineering</span>
              <h2 className="text-sm font-bold text-slate-900">Teknisi Terdaftar</h2>
            </div>
            <span className="text-[10px] px-2 py-0.5 rounded-full bg-emerald-50 text-emerald-700 font-bold border border-emerald-200">
              {technicians.length} Aktif
            </span>
          </div>

          <div className="space-y-3">
            {technicians.slice(0, 5).map((tech) => (
              <div key={tech.id} className="p-3 rounded-xl bg-slate-50 border border-slate-200 space-y-2">
                <div className="flex items-start justify-between">
                  <div className="flex items-center gap-2.5">
                    <div className="w-8 h-8 rounded-full bg-primary-container text-white flex items-center justify-center font-bold text-xs">
                      {tech.name ? tech.name.substring(0, 2).toUpperCase() : 'T'}
                    </div>
                    <div>
                      <p className="text-xs font-bold text-slate-900">{tech.name}</p>
                      <p className="text-[10px] text-slate-500">{tech.role}</p>
                    </div>
                  </div>
                </div>
                <p className="text-[10px] text-slate-500 truncate">{tech.division || 'Divisi IT'}</p>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
