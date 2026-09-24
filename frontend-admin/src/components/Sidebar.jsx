import { Link, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Sidebar({ unreadCount = 3, openCount = 2 }) {
  const location = useLocation();
  const { user } = useAuth();

  const getInitials = (name) => {
    if (!name) return 'U';
    const parts = name.trim().split(' ');
    if (parts.length === 1) return parts[0].substring(0, 2).toUpperCase();
    return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
  };

  const navItems = [
    { name: 'Dashboard', path: '/', icon: 'dashboard' },
    {
      name: 'Tiket & Pelaporan',
      path: '/tickets',
      icon: 'confirmation_number',
      badge: openCount > 0 ? `${openCount} Open` : null,
      badgeColor: 'bg-red-500 text-white'
    },
    { name: 'Manajemen Pengguna', path: '/users', icon: 'group' },
    { name: 'Teknisi & Roster Jaga', path: '/technicians', icon: 'engineering' },
    { name: 'Departemen & Kategori', path: '/master-data', icon: 'apartment' },
    { name: 'Laporan & SLA Analytics', path: '/reports', icon: 'analytics' },
    { name: 'Pengaturan Sistem & SLA', path: '/settings', icon: 'settings' }
  ];

  return (
    <aside className="w-64 bg-primary text-white flex flex-col flex-shrink-0 border-r border-primary-container shadow-xl">
      <div className="p-5 border-b border-white/10 flex items-center gap-3">
        <div className="w-10 h-10 rounded-xl bg-secondary-container flex items-center justify-center text-white shadow-md shadow-secondary/30">
          <span className="material-symbols-outlined text-[24px]">security</span>
        </div>
        <div className="min-w-0">
          <div className="flex items-center gap-1.5">
            <h1 className="font-bold text-base tracking-tight leading-none text-white">MedIT Admin</h1>
            <span className="px-1.5 py-0.2 rounded bg-tertiary-fixed text-tertiary text-[9px] font-bold uppercase">LIVE</span>
          </div>
          <p className="text-[11px] text-white/70 truncate mt-1">RS Condong Catur</p>
        </div>
      </div>

      <nav className="flex-1 px-3 py-2 space-y-1 overflow-y-auto">
        <p className="px-3 text-[10px] font-bold uppercase tracking-wider text-white/50 mb-2">Menu Utama</p>
        {navItems.map((item) => {
          const isActive = location.pathname === item.path;
          return (
            <Link
              key={item.path}
              to={item.path}
              className={`flex items-center justify-between px-3 py-2.5 rounded-xl text-sm font-medium transition-all duration-150 ${
                isActive ? 'bg-secondary text-white shadow-md shadow-secondary/30 font-semibold' : 'text-white/80 hover:bg-white/10 hover:text-white'
              }`}
            >
              <div className="flex items-center gap-3 min-w-0">
                <span className={`material-symbols-outlined text-[20px] ${isActive ? 'text-white' : 'text-white/70'}`}>{item.icon}</span>
                <span className="truncate">{item.name}</span>
              </div>
              {item.badge && <span className={`text-[10px] px-2 py-0.5 rounded-full font-bold shadow-sm ${item.badgeColor || 'bg-white/20 text-white'}`}>{item.badge}</span>}
            </Link>
          );
        })}
      </nav>

      <div className="p-4 border-t border-white/10 bg-black/10">
        <div className="flex items-center gap-3">
          <div className="w-8 h-8 rounded-full bg-secondary flex items-center justify-center font-bold text-xs text-white">
            {getInitials(user?.name)}
          </div>
          <div className="min-w-0 flex-1">
            <p className="text-xs font-semibold text-white truncate">{user?.name || 'Admin User'}</p>
            <p className="text-[10px] text-white/60 truncate">{user?.division || 'SIMRS IT'}</p>
          </div>
          <span className="material-symbols-outlined text-[18px] text-emerald-400" title="Admin Terverifikasi">verified</span>
        </div>
      </div>
    </aside>
  );
}
