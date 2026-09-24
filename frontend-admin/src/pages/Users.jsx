import { useState, useEffect } from 'react';
import { RoleBadge } from '../components/Badges';
import * as api from '../services/api';

export default function Users({ onUserChange }) {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [roleFilter, setRoleFilter] = useState('ALL');
  const [showAddModal, setShowAddModal] = useState(false);
  const [toast, setToast] = useState('');
  const [formError, setFormError] = useState('');

  const [formData, setFormData] = useState({
    name: '',
    email: '',
    role: 'USER',
    division: ''
  });

  const fetchUsers = async () => {
    setLoading(true);
    try {
      const res = await api.getUsers();
      const data = res.data?.data || res.data || [];
      setUsers(data);
    } catch (err) {
      console.error('Error fetching users:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers();
  }, []);

  const filteredUsers = users.filter((u) => {
    const matchesSearch =
      search === '' ||
      u.name?.toLowerCase().includes(search.toLowerCase()) ||
      u.email?.toLowerCase().includes(search.toLowerCase()) ||
      (u.division && u.division.toLowerCase().includes(search.toLowerCase()));

    const matchesRole = roleFilter === 'ALL' || u.role === roleFilter;

    return matchesSearch && matchesRole;
  });

  const handleAddUser = async (e) => {
    e.preventDefault();
    setFormError('');

    if (!formData.name.trim()) {
      setFormError('Nama wajib diisi');
      return;
    }
    if (formData.name.trim().length < 3) {
      setFormError('Nama minimal 3 karakter');
      return;
    }
    if (!formData.email.trim()) {
      setFormError('Email wajib diisi');
      return;
    }
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(formData.email)) {
      setFormError('Format email tidak valid');
      return;
    }

    try {
      await api.createUser({
        name: formData.name.trim(),
        email: formData.email.trim(),
        password: 'password123',
        role: formData.role,
        division: formData.division ? formData.division.trim() : null
      });
      await fetchUsers();
      if (onUserChange) await onUserChange();
      setShowAddModal(false);
      setFormData({ name: '', email: '', role: 'USER', division: '' });
      setToast('Pengguna baru berhasil ditambahkan ke database.');
      setTimeout(() => setToast(''), 2500);
    } catch (err) {
      const msg = err.response?.data?.message || 'Gagal menambahkan pengguna.';
      setFormError(msg);
    }
  };

  const handleResetPassword = async (id, name) => {
    if (!window.confirm(`Reset password pengguna "${name}" ke password default ('password123')?`)) return;
    try {
      const res = await api.resetUserPassword(id);
      setToast(res.data?.message || 'Password berhasil direset.');
      setTimeout(() => setToast(''), 3000);
    } catch (err) {
      setToast(err.response?.data?.message || 'Gagal mereset password.');
      setTimeout(() => setToast(''), 3000);
    }
  };

  const handleDeleteUser = async (id, name) => {
    if (!window.confirm(`Hapus pengguna "${name}" dari database?`)) return;
    try {
      await api.deleteUser(id);
      await fetchUsers();
      if (onUserChange) await onUserChange();
      setToast(`Pengguna ${name} berhasil dihapus.`);
      setTimeout(() => setToast(''), 2500);
    } catch (err) {
      const msg = err.response?.data?.message || 'Gagal menghapus pengguna.';
      setToast(msg);
      setTimeout(() => setToast(''), 3000);
    }
  };

  return (
    <div className="space-y-6">
      {/* Title & Action Bar */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 text-xs text-slate-500 mb-1">
            <span>Portal Administrator</span>
            <span>/</span>
            <span className="text-secondary font-semibold">Manajemen Pengguna</span>
          </div>
          <h1 className="text-2xl font-bold text-slate-900 tracking-tight">Data Pegawai & Hak Akses Portal</h1>
          <p className="text-xs text-slate-500">Kelola kredensial pengguna, peran hak akses (RBAC), dan reset kata sandi (Database Driven)</p>
        </div>

        <button
          onClick={() => setShowAddModal(true)}
          className="px-4 py-2 bg-secondary hover:bg-primary text-white rounded-xl text-xs font-bold flex items-center gap-1.5 shadow-md shadow-secondary/25 transition-all"
        >
          <span className="material-symbols-outlined text-[16px]">person_add</span>
          <span>+ Tambah Pegawai Baru</span>
        </button>
      </div>

      {toast && (
        <div className="p-3 bg-emerald-50 border border-emerald-200 rounded-xl text-xs text-emerald-800 font-semibold flex items-center gap-2">
          <span className="material-symbols-outlined text-[16px] text-emerald-600">check_circle</span>
          <span>{toast}</span>
        </div>
      )}

      {/* Filter & Search Toolbar */}
      <div className="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm flex flex-col sm:flex-row gap-3 items-center justify-between">
        <div className="relative w-full sm:w-80">
          <span className="material-symbols-outlined absolute left-3 top-2.5 text-slate-400 text-[18px]">search</span>
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Cari nama, email, unit..."
            className="w-full pl-9 pr-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:ring-2 focus:ring-secondary focus:bg-white"
          />
        </div>

        <div className="flex items-center gap-2 w-full sm:w-auto">
          <span className="text-xs text-slate-500 font-medium">Filter Peran:</span>
          <select
            value={roleFilter}
            onChange={(e) => setRoleFilter(e.target.value)}
            className="bg-slate-50 border border-slate-200 rounded-xl px-3 py-2 text-xs font-semibold text-slate-800 focus:outline-none focus:ring-2 focus:ring-secondary"
          >
            <option value="ALL">Semua Peran (All)</option>
            <option value="ADMIN">Admin IT</option>
            <option value="TECHNICIAN">Teknisi IT</option>
            <option value="USER">Staf / User</option>
          </select>
        </div>
      </div>

      {/* User Table */}
      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-50 text-slate-600 border-b border-slate-200 uppercase font-bold text-[10px]">
              <tr>
                <th className="px-4 py-3.5">Nama Pegawai</th>
                <th className="px-4 py-3.5">Email</th>
                <th className="px-4 py-3.5">Unit / Divisi</th>
                <th className="px-4 py-3.5">Peran (Role)</th>
                <th className="px-4 py-3.5 text-right">Aksi</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {filteredUsers.length === 0 ? (
                <tr>
                  <td colSpan="5" className="px-4 py-8 text-center text-slate-400">
                    Tidak ada data pengguna yang sesuai.
                  </td>
                </tr>
              ) : (
                filteredUsers.map((u) => (
                  <tr key={u.id} className="hover:bg-slate-50/80 transition-colors">
                    <td className="px-4 py-3.5 min-w-[200px]">
                      <p className="font-bold text-slate-900">{u.name}</p>
                    </td>
                    <td className="px-4 py-3.5 whitespace-nowrap">
                      <p className="text-slate-800 font-medium">{u.email}</p>
                    </td>
                    <td className="px-4 py-3.5">
                      <span className="font-medium text-slate-700">{u.division || '-'}</span>
                    </td>
                    <td className="px-4 py-3.5 whitespace-nowrap">
                      <RoleBadge role={u.role} />
                    </td>
                    <td className="px-4 py-3.5 whitespace-nowrap text-right space-x-1.5">
                      <button
                        onClick={() => handleResetPassword(u.id, u.name)}
                        className="px-2.5 py-1 bg-amber-50 hover:bg-amber-100 text-amber-700 rounded text-[11px] font-medium border border-amber-200"
                        title="Reset password ke password123"
                      >
                        Reset Password
                      </button>
                      <button
                        onClick={() => handleDeleteUser(u.id, u.name)}
                        className="px-2.5 py-1 bg-red-50 hover:bg-red-100 text-red-700 rounded text-[11px] font-medium border border-red-200"
                      >
                        Hapus
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Add User Modal */}
      {showAddModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm animate-in fade-in duration-150">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-md overflow-hidden border border-slate-100">
            <div className="px-6 py-4 border-b border-slate-200 bg-slate-50 flex items-center justify-between">
              <h2 className="text-sm font-bold text-slate-900">Tambah Pegawai / Pengguna Baru</h2>
              <button onClick={() => { setShowAddModal(false); setFormError(''); }} className="text-slate-400 hover:text-slate-700">
                <span className="material-symbols-outlined text-[20px]">close</span>
              </button>
            </div>

            <form onSubmit={handleAddUser} className="p-6 space-y-3">
              {formError && (
                <div className="p-3 rounded-xl bg-red-50 border border-red-200 text-xs text-red-700 font-semibold">
                  {formError}
                </div>
              )}

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Nama Lengkap & Gelar *</label>
                <input
                  type="text"
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  placeholder="Contoh: dr. Anita Wijaya, Sp.PK"
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                  required
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Email Institusi Dinas *</label>
                <input
                  type="email"
                  value={formData.email}
                  onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                  placeholder="anita.wijaya@ticketing.com"
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                  required
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Peran Akses (Role) *</label>
                <select
                  value={formData.role}
                  onChange={(e) => setFormData({ ...formData, role: e.target.value })}
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs font-semibold"
                >
                  <option value="USER">USER (Staf / Pelapor)</option>
                  <option value="TECHNICIAN">TECHNICIAN (Teknisi IT)</option>
                  <option value="ADMIN">ADMIN (Administrator)</option>
                </select>
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Unit Divisi</label>
                <input
                  type="text"
                  value={formData.division}
                  onChange={(e) => setFormData({ ...formData, division: e.target.value })}
                  placeholder="Contoh: Instalasi SIMRS & IT"
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                />
              </div>

              <p className="text-[10px] text-slate-400">
                Password default akun baru: <strong>password123</strong>
              </p>

              <div className="flex justify-end gap-2 pt-3 border-t border-slate-200">
                <button
                  type="button"
                  onClick={() => { setShowAddModal(false); setFormError(''); }}
                  className="px-4 py-2 bg-white border border-slate-300 rounded-lg text-xs font-semibold"
                >
                  Batal
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-secondary text-white rounded-lg text-xs font-bold hover:bg-primary"
                >
                  Simpan Pegawai
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
