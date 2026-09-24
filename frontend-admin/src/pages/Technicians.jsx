import { useState, useEffect } from 'react';
import { getTechnicians } from '../services/api';

export default function Technicians() {
  const [technicians, setTechnicians] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');

  useEffect(() => {
    const fetchTechs = async () => {
      try {
        const { data } = await getTechnicians();
        setTechnicians(data || []);
      } catch (err) {
        console.error('Error fetching technicians:', err);
      } finally {
        setLoading(false);
      }
    };
    fetchTechs();
  }, []);

  const filteredTechs = technicians.filter((t) => {
    return (
      search === '' ||
      t.name.toLowerCase().includes(search.toLowerCase()) ||
      t.division?.toLowerCase().includes(search.toLowerCase())
    );
  });

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 text-xs text-slate-500 mb-1">
            <span>Portal Administrator</span>
            <span>/</span>
            <span className="text-secondary font-semibold">Teknisi IT</span>
          </div>
          <h1 className="text-2xl font-bold text-slate-900 tracking-tight">Manajemen Tim Teknisi IT</h1>
          <p className="text-xs text-slate-500">Daftar teknisi terdaftar dalam sistem dari database</p>
        </div>

        <div className="flex items-center gap-2">
          <span className="px-3 py-1.5 rounded-xl bg-emerald-50 text-emerald-800 text-xs font-bold border border-emerald-200">
            {technicians.length} Teknisi Terdaftar
          </span>
        </div>
      </div>

      <div className="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm flex items-center justify-between">
        <div className="relative w-full sm:w-80">
          <span className="material-symbols-outlined absolute left-3 top-2.5 text-slate-400 text-[18px]">search</span>
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Cari nama teknisi, divisi..."
            className="w-full pl-9 pr-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:ring-2 focus:ring-secondary focus:bg-white"
          />
        </div>
      </div>

      {loading ? (
        <div className="p-8 text-center text-xs text-slate-500 font-semibold">Memuat data teknisi...</div>
      ) : filteredTechs.length === 0 ? (
        <div className="p-8 text-center text-xs text-slate-400">Tidak ada data teknisi.</div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          {filteredTechs.map((tech) => (
            <div key={tech.id} className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm space-y-4 flex flex-col justify-between">
              <div className="space-y-3">
                <div className="flex items-start justify-between">
                  <div className="flex items-center gap-3">
                    <div className="w-12 h-12 rounded-2xl bg-primary-container text-white flex items-center justify-center font-bold text-base shadow-sm">
                      {tech.name ? tech.name.substring(0, 2).toUpperCase() : 'T'}
                    </div>
                    <div>
                      <div className="flex items-center gap-2">
                        <h2 className="text-sm font-bold text-slate-900">{tech.name}</h2>
                        <span className="text-[9px] px-2 py-0.5 rounded-full font-bold border border-emerald-200 bg-emerald-50 text-emerald-700">
                          {tech.role}
                        </span>
                      </div>
                      <p className="text-xs text-secondary font-medium mt-0.5">{tech.email}</p>
                      <p className="text-[11px] text-slate-400 truncate">{tech.division || 'Divisi IT'}</p>
                    </div>
                  </div>
                </div>

                <div className="p-3 rounded-xl bg-slate-50 space-y-1.5 text-xs text-slate-600">
                  <div className="flex items-center gap-2">
                    <span className="material-symbols-outlined text-[15px] text-secondary">mail</span>
                    <span>{tech.email}</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <span className="material-symbols-outlined text-[15px] text-emerald-600">badge</span>
                    <span>Role: {tech.role}</span>
                  </div>
                </div>
              </div>

              <div className="pt-3 border-t border-slate-100 flex items-center justify-between text-xs">
                <span className="text-[10px] text-slate-400 font-bold uppercase">ID Pegawai: #{tech.id}</span>
                <span className="px-2.5 py-1 rounded-lg bg-emerald-50 text-emerald-700 font-bold text-[11px]">Terdaftar DB</span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
