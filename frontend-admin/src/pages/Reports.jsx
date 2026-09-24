import { useState } from 'react';

export default function Reports({ tickets = [], departments = [] }) {
  const [toast, setToast] = useState('');

  const deptStats = {};
  departments.forEach((d) => {
    const deptTickets = tickets.filter((t) => t.department === d.name);
    const criticalCount = deptTickets.filter((t) => t.priority === 'CRITICAL').length;
    const resolvedCount = deptTickets.filter((t) => t.status === 'RESOLVED' || t.status === 'CLOSED').length;
    
    // SLA compliance calculation
    let onTime = 0;
    deptTickets.filter((t) => ['RESOLVED', 'CLOSED'].includes(t.status)).forEach((t) => {
      if (t.slaDue && new Date(t.updatedAt) <= new Date(t.slaDue)) {
        onTime++;
      } else if (!t.slaDue) {
        onTime++;
      }
    });

    const compliance = resolvedCount > 0 ? Math.round((onTime / resolvedCount) * 100) : 100;

    deptStats[d.name] = {
      total: deptTickets.length,
      critical: criticalCount,
      resolved: resolvedCount,
      slaCompliance: compliance
    };
  });

  const totalTickets = tickets.length;
  const totalResolved = tickets.filter((t) => t.status === 'RESOLVED' || t.status === 'CLOSED').length;
  const overallSlaCompliance = totalTickets > 0 ? Math.round((totalResolved / totalTickets) * 100) : 100;

  const handleExportPDF = () => {
    window.print();
  };

  const handleExportExcel = () => {
    const headers = 'Departemen,Total Tiket,Tiket Kritis,Tiket Selesai,Kepatuhan SLA\n';
    const rows = departments.map((d) => {
      const s = deptStats[d.name] || { total: 0, critical: 0, resolved: 0, slaCompliance: 100 };
      return `"${d.name}",${s.total},${s.critical},${s.resolved},"${s.slaCompliance}%"`;
    }).join('\n');

    const blob = new Blob([headers + rows], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.setAttribute('href', url);
    link.setAttribute('download', `laporan_kinerja_sla_${new Date().toISOString().slice(0, 10)}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);

    setToast('Berkas Rekapitulasi Laporan SLA berhasil diunduh.');
    setTimeout(() => setToast(''), 3000);
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 text-xs text-slate-500 mb-1">
            <span>Portal Administrator</span>
            <span>/</span>
            <span className="text-secondary font-semibold">Laporan & Rekapitulasi</span>
          </div>
          <h1 className="text-2xl font-bold text-slate-900 tracking-tight">Laporan Kinerja IT & Analitik Kepatuhan SLA</h1>
          <p className="text-xs text-slate-500">Kalkulasi real-time seluruh tiket dan departemen medis dari database</p>
        </div>

        <div className="flex items-center gap-2">
          <button
            onClick={handleExportExcel}
            className="px-3.5 py-2 bg-white border border-slate-200 hover:bg-slate-50 text-slate-700 rounded-xl text-xs font-bold flex items-center gap-1.5 shadow-sm"
          >
            <span className="material-symbols-outlined text-[16px] text-emerald-600">table_view</span>
            <span>Export CSV</span>
          </button>
          <button
            onClick={handleExportPDF}
            className="px-4 py-2 bg-secondary hover:bg-primary text-white rounded-xl text-xs font-bold flex items-center gap-1.5 shadow-md shadow-secondary/25"
          >
            <span className="material-symbols-outlined text-[16px]">picture_as_pdf</span>
            <span>Cetak Laporan Resmi</span>
          </button>
        </div>
      </div>

      {toast && (
        <div className="p-3 bg-emerald-50 border border-emerald-200 rounded-xl text-xs text-emerald-800 font-semibold flex items-center gap-2">
          <span className="material-symbols-outlined text-[16px] text-emerald-600">check_circle</span>
          <span>{toast}</span>
        </div>
      )}

      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
          <span className="text-xs font-bold text-slate-400 uppercase">Total Tiket Masuk</span>
          <div className="text-2xl font-bold text-slate-900 mt-2">{totalTickets}</div>
          <span className="text-xs text-emerald-600 font-semibold mt-1 inline-block">Real-Time Database</span>
        </div>
        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
          <span className="text-xs font-bold text-slate-400 uppercase">Tingkat Resolusi Tiket</span>
          <div className="text-2xl font-bold text-emerald-600 mt-2">{overallSlaCompliance}%</div>
          <span className="text-xs text-slate-500 mt-1 inline-block">{totalResolved} dari {totalTickets} Selesai</span>
        </div>
        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
          <span className="text-xs font-bold text-slate-400 uppercase">Departemen Terdaftar</span>
          <div className="text-2xl font-bold text-primary mt-2">{departments.length}</div>
          <span className="text-xs text-slate-500 mt-1 inline-block">Unit layanan aktif</span>
        </div>
      </div>

      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-5 space-y-4">
        <div>
          <h2 className="text-sm font-bold text-slate-900">Rekapitulasi Insiden Per Departemen</h2>
          <p className="text-xs text-slate-500">Statistik berbasis data real-time database</p>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-50 text-slate-600 border-b border-slate-200 uppercase font-bold text-[10px]">
              <tr>
                <th className="px-4 py-3">Nama Departemen</th>
                <th className="px-4 py-3">Total Laporan</th>
                <th className="px-4 py-3">Insiden Kritis</th>
                <th className="px-4 py-3">Tiket Selesai</th>
                <th className="px-4 py-3">Kepatuhan SLA</th>
                <th className="px-4 py-3 text-right">Status Evaluasi</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {departments.map((d) => {
                const stats = deptStats[d.name] || { total: 0, critical: 0, resolved: 0, slaCompliance: 100 };
                const meetsStandard = stats.slaCompliance >= 90;
                return (
                  <tr key={d.id} className="hover:bg-slate-50">
                    <td className="px-4 py-3 font-bold text-slate-900">{d.name}</td>
                    <td className="px-4 py-3">{stats.total} Tiket</td>
                    <td className="px-4 py-3">
                      <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${stats.critical > 0 ? 'bg-red-50 text-red-700' : 'bg-slate-100 text-slate-600'}`}>
                        {stats.critical > 0 ? `${stats.critical} Kasus` : '0 Kasus'}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-slate-700">{stats.resolved} Selesai</td>
                    <td className="px-4 py-3 font-bold text-emerald-600">{stats.slaCompliance}%</td>
                    <td className="px-4 py-3 text-right">
                      <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold ${meetsStandard ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800'}`}>
                        {meetsStandard ? 'Memenuhi Standar' : 'Perlu Pemantauan'}
                      </span>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
