import { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { Link } from 'react-router-dom';

export default function Header({ onOpenCreateModal }) {
  const { user, logout } = useAuth();
  const [showProfileMenu, setShowProfileMenu] = useState(false);

  const getInitials = (name) => {
    if (!name) return 'U';
    const parts = name.trim().split(' ');
    if (parts.length === 1) return parts[0].substring(0, 2).toUpperCase();
    return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
  };

  return (
    <header className="h-16 bg-white border-b border-slate-200 px-6 flex items-center justify-between z-30 sticky top-0 shadow-sm">
      {/* Search Input */}
      <div className="flex items-center gap-3 w-96">
        <div className="relative w-full">
          <span className="material-symbols-outlined absolute left-3 top-2.5 text-slate-400 text-[18px]">
            search
          </span>
          <input
            type="text"
            placeholder="Cari nomor tiket (#TK-...), kendala, atau ruangan..."
            className="w-full pl-9 pr-4 py-1.5 bg-slate-50 border border-slate-200 rounded-lg text-xs text-slate-800 placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-secondary focus:bg-white transition-all"
          />
        </div>
      </div>

      {/* Emergency Code Blue Status */}
      <div className="hidden lg:flex items-center gap-2 px-3 py-1 rounded-full bg-emerald-50 border border-emerald-200">
        <span className="w-2 h-2 rounded-full bg-emerald-600 animate-pulse"></span>
        <span className="text-xs font-semibold text-emerald-800">Database Terhubung</span>
        <span className="text-xs text-emerald-700 font-mono font-bold">• {user?.division || 'SIMRS IT'}</span>
      </div>

      {/* Right Action Icons & Profile */}
      <div className="flex items-center gap-3">
        <button
          onClick={onOpenCreateModal}
          className="hidden sm:inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-lg bg-secondary text-white text-xs font-bold shadow-sm hover:bg-primary transition-all active:scale-95"
        >
          <span className="material-symbols-outlined text-[16px]">add_circle</span>
          <span>+ Buat Tiket Baru</span>
        </button>

        {/* User Profile Dropdown */}
        <div className="relative">
          <button
            onClick={() => setShowProfileMenu(!showProfileMenu)}
            className="flex items-center gap-2 p-1 rounded-lg hover:bg-slate-100 transition-colors"
          >
            <div className="w-8 h-8 rounded-full bg-primary-container text-white flex items-center justify-center font-bold text-xs">
              {getInitials(user?.name)}
            </div>
            <div className="hidden md:block text-left">
              <p className="text-xs font-bold text-slate-800 leading-tight">{user?.name || 'User Admin'}</p>
              <p className="text-[10px] text-slate-500">{user?.role || 'ADMIN'}</p>
            </div>
            <span className="material-symbols-outlined text-slate-400 text-[18px]">expand_more</span>
          </button>

          {showProfileMenu && (
            <div className="absolute right-0 mt-2 w-56 bg-white rounded-xl shadow-xl border border-slate-100 py-2 z-50">
              <div className="px-4 py-2 border-b border-slate-100">
                <p className="text-xs font-bold text-slate-900">{user?.name}</p>
                <p className="text-[10px] text-slate-500 truncate">{user?.email}</p>
                <span className="mt-1 inline-block text-[10px] px-2 py-0.5 rounded bg-primary-light text-primary font-bold">
                  {user?.role} • {user?.division || 'Tanpa Divisi'}
                </span>
              </div>
              <Link
                to="/settings"
                onClick={() => setShowProfileMenu(false)}
                className="flex items-center gap-2 px-4 py-2 text-xs text-slate-700 hover:bg-slate-50"
              >
                <span className="material-symbols-outlined text-[16px]">settings</span>
                <span>Pengaturan Akun</span>
              </Link>
              <button
                onClick={logout}
                className="w-full flex items-center gap-2 px-4 py-2 text-xs text-red-600 hover:bg-red-50 text-left"
              >
                <span className="material-symbols-outlined text-[16px]">logout</span>
                <span>Keluar dari Admin (Logout)</span>
              </button>
            </div>
          )}
        </div>
      </div>
    </header>
  );
}
