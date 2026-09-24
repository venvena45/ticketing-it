import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import * as api from '../services/api';

export default function Settings({ onSettingsUpdated }) {
  const { user, updateUserProfile } = useAuth();

  const [activeTab, setActiveTab] = useState('PROFILE');
  const [loading, setLoading] = useState(true);
  const [toast, setToast] = useState('');
  const [errorMsg, setErrorMsg] = useState('');

  // Profile Form
  const [profileName, setProfileName] = useState(user?.name || '');
  const [profileDivision, setProfileDivision] = useState(user?.division || '');

  // Password Form
  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');

  // Hospital & SLA Settings
  const [slaConfigs, setSlaConfigs] = useState([]);
  const [hospitalInfo, setHospitalInfo] = useState({
    name: '',
    code: '',
    address: '',
    hotlineExt: '',
    whatsappOnCall: '',
    serverHost: '',
    vclaimEndpoint: '',
    satusehatStatus: ''
  });

  useEffect(() => {
    if (user) {
      setProfileName(user.name || '');
      setProfileDivision(user.division || '');
    }
  }, [user]);

  useEffect(() => {
    const fetchSettings = async () => {
      try {
        const res = await api.getSettings();
        const data = res.data?.data || res.data || {};
        if (data.sla_matrix) setSlaConfigs(data.sla_matrix);
        if (data.hospital_info) setHospitalInfo(data.hospital_info);
      } catch (err) {
        console.error('Error fetching settings:', err);
      } finally {
        setLoading(false);
      }
    };
    fetchSettings();
  }, []);

  const handleUpdateProfile = async (e) => {
    e.preventDefault();
    setErrorMsg('');
    try {
      await updateUserProfile({
        name: profileName,
        division: profileDivision
      });
      setToast('Profil akun Anda berhasil diperbarui.');
      setTimeout(() => setToast(''), 3000);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Gagal memperbarui profil');
    }
  };

  const handleChangePassword = async (e) => {
    e.preventDefault();
    setErrorMsg('');

    if (newPassword !== confirmPassword) {
      setErrorMsg('Konfirmasi password baru tidak cocok');
      return;
    }

    try {
      await api.changePassword({
        currentPassword,
        newPassword
      });
      setCurrentPassword('');
      setNewPassword('');
      setConfirmPassword('');
      setToast('Kata sandi berhasil diubah.');
      setTimeout(() => setToast(''), 3000);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Gagal mengubah kata sandi');
    }
  };

  const handleSlaChange = (id, field, value) => {
    setSlaConfigs(
      slaConfigs.map((s) => (s.id === id ? { ...s, [field]: parseFloat(value) || 0 } : s))
    );
  };

  const handleSaveSystemSettings = async (e) => {
    e.preventDefault();
    setErrorMsg('');
    try {
      await api.updateSettings({
        sla_matrix: slaConfigs,
        hospital_info: hospitalInfo
      });
      if (onSettingsUpdated) await onSettingsUpdated();
      setToast('Konfigurasi SLA & Master Pengaturan Rumah Sakit berhasil disimpan ke database.');
      setTimeout(() => setToast(''), 3000);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Gagal menyimpan pengaturan');
    }
  };

  return (
    <div className="space-y-6">
      {/* Title */}
      <div>
        <div className="flex items-center gap-2 text-xs text-slate-500 mb-1">
          <span>Portal Administrator</span>
          <span>/</span>
          <span className="text-secondary font-semibold">Pengaturan Sistem</span>
        </div>
        <h1 className="text-2xl font-bold text-slate-900 tracking-tight">Pengaturan Akun & Konfigurasi Sistem</h1>
        <p className="text-xs text-slate-500">Kelola profil pengguna, standar respon layanan (SLA), serta master data rumah sakit</p>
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

      {/* Tabs */}
      <div className="flex items-center gap-2 border-b border-slate-200">
        <button
          onClick={() => setActiveTab('PROFILE')}
          className={`px-4 py-2.5 text-xs font-bold border-b-2 flex items-center gap-2 transition-all ${
            activeTab === 'PROFILE' ? 'border-secondary text-secondary' : 'border-transparent text-slate-500 hover:text-slate-800'
          }`}
        >
          <span className="material-symbols-outlined text-[18px]">person</span>
          <span>Profil Pengguna Saya</span>
        </button>
        <button
          onClick={() => setActiveTab('SECURITY')}
          className={`px-4 py-2.5 text-xs font-bold border-b-2 flex items-center gap-2 transition-all ${
            activeTab === 'SECURITY' ? 'border-secondary text-secondary' : 'border-transparent text-slate-500 hover:text-slate-800'
          }`}
        >
          <span className="material-symbols-outlined text-[18px]">lock</span>
          <span>Keamanan & Password</span>
        </button>
        {user?.role === 'ADMIN' && (
          <button
            onClick={() => setActiveTab('SYSTEM')}
            className={`px-4 py-2.5 text-xs font-bold border-b-2 flex items-center gap-2 transition-all ${
              activeTab === 'SYSTEM' ? 'border-secondary text-secondary' : 'border-transparent text-slate-500 hover:text-slate-800'
            }`}
          >
            <span className="material-symbols-outlined text-[18px]">tune</span>
            <span>Matriks SLA & Master Faskes</span>
          </button>
        )}
      </div>

      {/* Tab 1: Profile */}
      {activeTab === 'PROFILE' && (
        <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 max-w-2xl space-y-4">
          <div>
            <h2 className="text-base font-bold text-slate-900">Informasi Profil Pegawai</h2>
            <p className="text-xs text-slate-500">Perubahan akan langsung tercermin pada navbar dan sidebar</p>
          </div>

          <form onSubmit={handleUpdateProfile} className="space-y-4">
            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">Nama Lengkap & Gelar</label>
              <input
                type="text"
                value={profileName}
                onChange={(e) => setProfileName(e.target.value)}
                className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                required
              />
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">Alamat Email Dinas (Read-Only)</label>
              <input
                type="email"
                value={user?.email || ''}
                disabled
                className="w-full bg-slate-100 border border-slate-200 rounded-lg px-3 py-2 text-xs text-slate-500 cursor-not-allowed"
              />
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">Unit Divisi / Instalasi</label>
              <input
                type="text"
                value={profileDivision}
                onChange={(e) => setProfileDivision(e.target.value)}
                className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
              />
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">Peran Akses Sistem</label>
              <span className="px-3 py-1 bg-primary-light text-primary font-bold text-xs rounded-lg inline-block">
                {user?.role}
              </span>
            </div>

            <div className="flex justify-end pt-3 border-t border-slate-100">
              <button
                type="submit"
                className="px-5 py-2 bg-secondary hover:bg-primary text-white text-xs font-bold rounded-xl shadow-md transition-all"
              >
                Simpan Perubahan Profil
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Tab 2: Security */}
      {activeTab === 'SECURITY' && (
        <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 max-w-2xl space-y-4">
          <div>
            <h2 className="text-base font-bold text-slate-900">Ubah Kata Sandi (Password)</h2>
            <p className="text-xs text-slate-500">Pastikan menggunakan kombinasi kata sandi yang aman</p>
          </div>

          <form onSubmit={handleChangePassword} className="space-y-4">
            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">Kata Sandi Saat Ini *</label>
              <input
                type="password"
                value={currentPassword}
                onChange={(e) => setCurrentPassword(e.target.value)}
                className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                required
              />
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">Kata Sandi Baru *</label>
              <input
                type="password"
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                required
              />
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">Konfirmasi Kata Sandi Baru *</label>
              <input
                type="password"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                required
              />
            </div>

            <div className="flex justify-end pt-3 border-t border-slate-100">
              <button
                type="submit"
                className="px-5 py-2 bg-secondary hover:bg-primary text-white text-xs font-bold rounded-xl shadow-md transition-all"
              >
                Perbarui Kata Sandi
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Tab 3: System SLA & Hospital Config (Admin only) */}
      {activeTab === 'SYSTEM' && user?.role === 'ADMIN' && (
        <form onSubmit={handleSaveSystemSettings} className="space-y-6">
          {/* SLA Configuration Matrix Card */}
          <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 space-y-4">
            <div className="flex items-center justify-between">
              <div>
                <h2 className="text-base font-bold text-slate-900">Matriks Standar Layanan Respon (SLA Target)</h2>
                <p className="text-xs text-slate-500">Batas toleransi penanganan teknisi (Tersimpan di Database)</p>
              </div>
            </div>

            <div className="space-y-3">
              {slaConfigs.map((cfg) => (
                <div key={cfg.id} className="p-4 rounded-xl bg-slate-50 border border-slate-200 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                  <div className="flex items-center gap-3 min-w-0">
                    <div
                      className="w-4 h-10 rounded-full flex-shrink-0"
                      style={{ backgroundColor: cfg.color }}
                    ></div>
                    <div>
                      <h3 className="text-xs font-bold text-slate-900">{cfg.label}</h3>
                      <p className="text-[11px] text-slate-500 font-mono">PRIORITAS: {cfg.priority}</p>
                    </div>
                  </div>

                  <div className="flex items-center gap-4">
                    <div>
                      <label className="block text-[10px] font-bold text-slate-500 uppercase">Target Respon (Jam)</label>
                      <input
                        type="number"
                        step="0.5"
                        value={cfg.responseHours}
                        onChange={(e) => handleSlaChange(cfg.id, 'responseHours', e.target.value)}
                        className="w-24 bg-white border border-slate-300 rounded-lg px-2.5 py-1 text-xs font-bold text-slate-800 text-center"
                      />
                    </div>

                    <div>
                      <label className="block text-[10px] font-bold text-slate-500 uppercase">Batas Resolusi (Jam)</label>
                      <input
                        type="number"
                        step="1"
                        value={cfg.resolutionHours}
                        onChange={(e) => handleSlaChange(cfg.id, 'resolutionHours', e.target.value)}
                        className="w-24 bg-white border border-slate-300 rounded-lg px-2.5 py-1 text-xs font-bold text-slate-800 text-center"
                      />
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Hospital Institutional Settings Card */}
          <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 space-y-4">
            <div>
              <h2 className="text-base font-bold text-slate-900">Profil & Integrasi Institusi Rumah Sakit</h2>
              <p className="text-xs text-slate-500">Kredensial host SIMRS dan hotline darurat Code Blue IT</p>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Nama Rumah Sakit</label>
                <input
                  type="text"
                  value={hospitalInfo.name || ''}
                  onChange={(e) => setHospitalInfo({ ...hospitalInfo, name: e.target.value })}
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Kode Faskes RS</label>
                <input
                  type="text"
                  value={hospitalInfo.code || ''}
                  onChange={(e) => setHospitalInfo({ ...hospitalInfo, code: e.target.value })}
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Alamat Faskes</label>
                <input
                  type="text"
                  value={hospitalInfo.address || ''}
                  onChange={(e) => setHospitalInfo({ ...hospitalInfo, address: e.target.value })}
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs"
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Hotline Extension IT (Helpdesk)</label>
                <input
                  type="text"
                  value={hospitalInfo.hotlineExt || ''}
                  onChange={(e) => setHospitalInfo({ ...hospitalInfo, hotlineExt: e.target.value })}
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs font-mono font-bold"
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Nomor WhatsApp Jaga 24/7</label>
                <input
                  type="text"
                  value={hospitalInfo.whatsappOnCall || ''}
                  onChange={(e) => setHospitalInfo({ ...hospitalInfo, whatsappOnCall: e.target.value })}
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs font-mono font-bold"
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Domain Host Database SIMRS</label>
                <input
                  type="text"
                  value={hospitalInfo.serverHost || ''}
                  onChange={(e) => setHospitalInfo({ ...hospitalInfo, serverHost: e.target.value })}
                  className="w-full bg-slate-50 border border-slate-300 rounded-lg px-3 py-2 text-xs font-mono"
                />
              </div>
            </div>
          </div>

          <div className="flex justify-end">
            <button
              type="submit"
              className="px-6 py-2.5 bg-primary text-white hover:bg-secondary rounded-xl text-xs font-bold shadow-md shadow-primary/25 transition-all"
            >
              Simpan Seluruh Pengaturan ke Database
            </button>
          </div>
        </form>
      )}
    </div>
  );
}
