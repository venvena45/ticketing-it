import { useState, useEffect } from 'react';
import * as api from '../services/api';

export default function MasterData({ departments = [], categories = [], onRefresh }) {
  const [activeTab, setActiveTab] = useState('DEPARTMENTS');
  const [deptList, setDeptList] = useState(departments);
  const [catList, setCatList] = useState(categories);
  const [toast, setToast] = useState('');
  const [errorMsg, setErrorMsg] = useState('');

  const [showDeptModal, setShowDeptModal] = useState(false);
  const [showCatModal, setShowCatModal] = useState(false);

  const [newDept, setNewDept] = useState({ name: '', code: '', head: '', totalStaff: 20 });
  const [newCat, setNewCat] = useState({ name: '', code: '', defaultPriority: 'HIGH', slaHours: 24 });

  useEffect(() => {
    setDeptList(departments);
  }, [departments]);

  useEffect(() => {
    setCatList(categories);
  }, [categories]);

  const handleAddDept = async (e) => {
    e.preventDefault();
    if (!newDept.name.trim()) return;
    try {
      await api.createDepartment(newDept);
      if (onRefresh) await onRefresh();
      setShowDeptModal(false);
      setNewDept({ name: '', code: '', head: '', totalStaff: 20 });
      setToast('Departemen medis baru berhasil disimpan ke database.');
      setTimeout(() => setToast(''), 2500);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Gagal menyimpan departemen');
      setTimeout(() => setErrorMsg(''), 3000);
    }
  };

  const handleDeleteDept = async (id, name) => {
    if (!window.confirm(`Hapus departemen "${name}"?`)) return;
    try {
      await api.deleteDepartment(id);
      if (onRefresh) await onRefresh();
      setToast(`Departemen ${name} berhasil dihapus.`);
      setTimeout(() => setToast(''), 2500);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Gagal menghapus departemen');
      setTimeout(() => setErrorMsg(''), 3000);
    }
  };

  const handleAddCat = async (e) => {
    e.preventDefault();
    if (!newCat.name.trim()) return;
    try {
      await api.createCategory(newCat);
      if (onRefresh) await onRefresh();
      setShowCatModal(false);
      setNewCat({ name: '', code: '', defaultPriority: 'HIGH', slaHours: 24 });
      setToast('Kategori insiden baru berhasil disimpan ke database.');
      setTimeout(() => setToast(''), 2500);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Gagal menyimpan kategori');
      setTimeout(() => setErrorMsg(''), 3000);
    }
  };

  const handleDeleteCat = async (id, name) => {
    if (!window.confirm(`Hapus kategori "${name}"?`)) return;
    try {
      await api.deleteCategory(id);
      if (onRefresh) await onRefresh();
      setToast(`Kategori ${name} berhasil dihapus.`);
      setTimeout(() => setToast(''), 2500);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Gagal menghapus kategori');
      setTimeout(() => setErrorMsg(''), 3000);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 text-xs text-slate-500 mb-1">
            <span>Portal Administrator</span>
            <span>/</span>
            <span className="text-secondary font-semibold">Master Data RS</span>
          </div>
          <h1 className="text-2xl font-bold text-slate-900 tracking-tight">Departemen, Instalasi & Kategori Gangguan</h1>
          <p className="text-xs text-slate-500">Strukturisasi unit pelayanan rumah sakit dan standar taksonomi insiden IT (Database Driven)</p>
        </div>

        <button
          onClick={() => (activeTab === 'DEPARTMENTS' ? setShowDeptModal(true) : setShowCatModal(true))}
          className="px-4 py-2 bg-secondary hover:bg-primary text-white rounded-xl text-xs font-bold flex items-center gap-1.5 shadow-md shadow-secondary/25"
        >
          <span className="material-symbols-outlined text-[16px]">add_circle</span>
          <span>{activeTab === 'DEPARTMENTS' ? '+ Tambah Departemen' : '+ Tambah Kategori'}</span>
        </button>
      </div>

      {toast && (
        <div className="p-3 bg-emerald-50 border border-emerald-200 rounded-xl text-xs text-emerald-800 font-semibold flex items-center gap-2">
          <span className="material-symbols-outlined text-[16px] text-emerald-600">check_circle</span>
          <span>{toast}</span>
        </div>
      )}

      {errorMsg && (
        <div className="p-3 bg-red-50 border border-red-200 rounded-xl text-xs text-red-800 font-semibold">
          {errorMsg}
        </div>
      )}

      <div className="flex items-center gap-2 border-b border-slate-200">
        <button
          onClick={() => setActiveTab('DEPARTMENTS')}
          className={`px-4 py-2.5 text-xs font-bold border-b-2 flex items-center gap-2 transition-all ${
            activeTab === 'DEPARTMENTS' ? 'border-secondary text-secondary' : 'border-transparent text-slate-500 hover:text-slate-800'
          }`}
        >
          <span className="material-symbols-outlined text-[18px]">apartment</span>
          <span>Departemen & Instalasi Medis ({deptList.length})</span>
        </button>
        <button
          onClick={() => setActiveTab('CATEGORIES')}
          className={`px-4 py-2.5 text-xs font-bold border-b-2 flex items-center gap-2 transition-all ${
            activeTab === 'CATEGORIES' ? 'border-secondary text-secondary' : 'border-transparent text-slate-500 hover:text-slate-800'
          }`}
        >
          <span className="material-symbols-outlined text-[18px]">category</span>
          <span>Kategori & Taksonomi Gangguan IT ({catList.length})</span>
        </button>
      </div>

      {activeTab === 'DEPARTMENTS' && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {deptList.map((dept) => (
            <div key={dept.id} className="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm space-y-3 flex flex-col justify-between">
              <div>
                <div className="flex items-start justify-between">
                  <div className="flex items-center gap-2.5">
                    <div className="w-10 h-10 rounded-xl bg-blue-50 text-secondary flex items-center justify-center">
                      <span className="material-symbols-outlined text-[20px]">local_hospital</span>
                    </div>
                    <div>
                      <h3 className="text-xs font-bold text-slate-900">{dept.name}</h3>
                      <span className="text-[10px] font-mono px-1.5 py-0.5 rounded bg-slate-100 text-slate-600 font-bold">
                        KODE: {dept.code || 'UNIT'}
                      </span>
                    </div>
                  </div>
                </div>

                <div className="p-2.5 rounded-lg bg-slate-50 space-y-1 text-xs text-slate-600 mt-3">
                  <p>Kepala Instalasi: <strong className="text-slate-800">{dept.head || 'Belum diisi'}</strong></p>
                  <p>Estimasi Staf Medis: <strong className="text-slate-800">{dept.totalStaff || 0} Pegawai</strong></p>
                  <p>Tiket Aktif: <strong className="text-secondary">{dept.activeTickets || 0}</strong></p>
                </div>
              </div>

              <div className="flex items-center justify-between text-xs pt-2 border-t border-slate-100">
                <span className="text-slate-400 font-mono text-[10px]">ID: #{dept.id}</span>
                <button
                  onClick={() => handleDeleteDept(dept.id, dept.name)}
                  className="text-red-600 hover:text-red-800 font-bold hover:underline"
                >
                  Hapus
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {activeTab === 'CATEGORIES' && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {catList.map((cat) => (
            <div key={cat.id} className="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm space-y-3 flex flex-col justify-between">
              <div>
                <div className="flex items-start justify-between">
                  <div className="flex items-center gap-2.5">
                    <div className="w-10 h-10 rounded-xl bg-primary-light text-primary flex items-center justify-center">
                      <span className="material-symbols-outlined text-[20px]">devices</span>
                    </div>
                    <div>
                      <h3 className="text-xs font-bold text-slate-900">{cat.name}</h3>
                      <span className="text-[10px] font-mono px-1.5 py-0.5 rounded bg-slate-100 text-slate-600 font-bold">
                        {cat.code || 'CAT'}
                      </span>
                    </div>
                  </div>
                </div>

                <div className="p-2.5 rounded-lg bg-slate-50 space-y-1 text-xs text-slate-600 mt-3">
                  <p>Default Prioritas: <strong className="text-secondary">{cat.defaultPriority}</strong></p>
                  <p>Standar Resolusi SLA: <strong className="text-slate-800">{cat.slaHours} Jam</strong></p>
                </div>
              </div>

              <div className="flex items-center justify-between text-xs pt-2 border-t border-slate-100">
                <span className="text-slate-400 font-mono text-[10px]">ID: #{cat.id}</span>
                <button
                  onClick={() => handleDeleteCat(cat.id, cat.name)}
                  className="text-red-600 hover:text-red-800 font-bold hover:underline"
                >
                  Hapus
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Add Department Modal */}
      {showDeptModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm">
          <div className="bg-white rounded-2xl p-6 shadow-xl w-full max-w-md space-y-4">
            <h2 className="text-sm font-bold text-slate-900">Tambah Departemen Medis Baru</h2>
            <form onSubmit={handleAddDept} className="space-y-3">
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Nama Departemen / Instalasi *</label>
                <input
                  type="text"
                  value={newDept.name}
                  onChange={(e) => setNewDept({ ...newDept, name: e.target.value })}
                  placeholder="Contoh: Instalasi Radiologi & MRI"
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                  required
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Kode Unit</label>
                <input
                  type="text"
                  value={newDept.code}
                  onChange={(e) => setNewDept({ ...newDept, code: e.target.value })}
                  placeholder="RAD"
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Kepala Unit / Penanggung Jawab</label>
                <input
                  type="text"
                  value={newDept.head}
                  onChange={(e) => setNewDept({ ...newDept, head: e.target.value })}
                  placeholder="dr. Contoh, Sp.Rad"
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Estimasi Jumlah Staf</label>
                <input
                  type="number"
                  value={newDept.totalStaff}
                  onChange={(e) => setNewDept({ ...newDept, totalStaff: e.target.value })}
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                />
              </div>
              <div className="flex justify-end gap-2 pt-2">
                <button type="button" onClick={() => setShowDeptModal(false)} className="px-4 py-2 bg-white border border-slate-300 rounded-lg text-xs">
                  Batal
                </button>
                <button type="submit" className="px-4 py-2 bg-secondary text-white rounded-lg text-xs font-bold">
                  Simpan ke DB
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Add Category Modal */}
      {showCatModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm">
          <div className="bg-white rounded-2xl p-6 shadow-xl w-full max-w-md space-y-4">
            <h2 className="text-sm font-bold text-slate-900">Tambah Kategori Gangguan Baru</h2>
            <form onSubmit={handleAddCat} className="space-y-3">
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Nama Kategori *</label>
                <input
                  type="text"
                  value={newCat.name}
                  onChange={(e) => setNewCat({ ...newCat, name: e.target.value })}
                  placeholder="Contoh: Server PACS & Dicom Imaging"
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                  required
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Kode Kategori</label>
                <input
                  type="text"
                  value={newCat.code}
                  onChange={(e) => setNewCat({ ...newCat, code: e.target.value })}
                  placeholder="PACS"
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Default Prioritas</label>
                <select
                  value={newCat.defaultPriority}
                  onChange={(e) => setNewCat({ ...newCat, defaultPriority: e.target.value })}
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                >
                  <option value="LOW">LOW</option>
                  <option value="MEDIUM">MEDIUM</option>
                  <option value="HIGH">HIGH</option>
                  <option value="CRITICAL">CRITICAL</option>
                </select>
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Default SLA (Jam)</label>
                <input
                  type="number"
                  value={newCat.slaHours}
                  onChange={(e) => setNewCat({ ...newCat, slaHours: parseInt(e.target.value) || 24 })}
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                />
              </div>
              <div className="flex justify-end gap-2 pt-2">
                <button type="button" onClick={() => setShowCatModal(false)} className="px-4 py-2 bg-white border border-slate-300 rounded-lg text-xs">
                  Batal
                </button>
                <button type="submit" className="px-4 py-2 bg-secondary text-white rounded-lg text-xs font-bold">
                  Simpan ke DB
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}