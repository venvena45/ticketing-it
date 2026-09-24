import { useState } from 'react';
import { PriorityBadge, StatusBadge } from '../components/Badges';

export default function Tickets({
  tickets,
  departments,
  categories,
  technicians,
  onSelectTicket,
  onOpenCreateModal
}) {
  const [search, setSearch] = useState('');
  const [selectedStatus, setSelectedStatus] = useState('ALL');
  const [selectedPriority, setSelectedPriority] = useState('ALL');
  const [selectedDept, setSelectedDept] = useState('ALL');

  const filteredTickets = tickets.filter((t) => {
    const matchesSearch =
      search === '' ||
      t.code.toLowerCase().includes(search.toLowerCase()) ||
      (t.title && t.title.toLowerCase().includes(search.toLowerCase())) ||
      (t.reporter?.name && t.reporter.name.toLowerCase().includes(search.toLowerCase())) ||
      (t.department && t.department.toLowerCase().includes(search.toLowerCase())) ||
      (t.assignee?.name && t.assignee.name.toLowerCase().includes(search.toLowerCase()));

    const matchesStatus = selectedStatus === 'ALL' || t.status === selectedStatus;
    const matchesPriority = selectedPriority === 'ALL' || t.priority === selectedPriority;
    const matchesDept = selectedDept === 'ALL' || t.department === selectedDept;

    return matchesSearch && matchesStatus && matchesPriority && matchesDept;
  });

  if (!tickets) return <div>Loading...</div>;

  const exportToCSV = () => {
    const headers = 'ID,Nomor Tiket,Subjek,Departemen,Kategori,Prioritas,Status,Pelapor,Teknisi,Batas SLA\n';
    const rows = filteredTickets
      .map(
        (t) =>
          `"${t.id}","${t.code}","${t.title}","${t.department}","${t.category || '-'}","${t.priority}","${t.status}","${t.reporter?.name || '-'}","${t.assignee?.name || '-'}","${t.slaDue || '-'}"`
      )
      .join('\n');
    const blob = new Blob([headers + rows], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.setAttribute('href', url);
    link.setAttribute('download', `rekap_tiket_medit_${new Date().toISOString().slice(0, 10)}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  return (
    <div className="space-y-6">
      {/* Title & Action Bar */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 text-xs text-slate-500 mb-1">
            <span>Portal Administrator</span>
            <span>/</span>
            <span className="text-secondary font-semibold">Manajemen Tiket</span>
          </div>
          <h1 className="text-2xl font-bold text-slate-900 tracking-tight">Daftar & Pengelolaan Tiket Gangguan IT</h1>
          <p className="text-xs text-slate-500">Monitoring antrean, disposisi teknisi, serta status SLA di seluruh unit rumah sakit</p>
        </div>

        <div className="flex items-center gap-2">
          <button
            onClick={exportToCSV}
            className="px-3.5 py-2 bg-white border border-slate-200 hover:bg-slate-50 text-slate-700 rounded-xl text-xs font-bold flex items-center gap-1.5 shadow-sm transition-all"
          >
            <span className="material-symbols-outlined text-[16px]">file_download</span>
            <span>Export CSV / Excel</span>
          </button>
          <button
            onClick={onOpenCreateModal}
            className="px-4 py-2 bg-secondary hover:bg-primary text-white rounded-xl text-xs font-bold flex items-center gap-1.5 shadow-md shadow-secondary/25 transition-all"
          >
            <span className="material-symbols-outlined text-[16px]">add_circle</span>
            <span>+ Buat Tiket Baru</span>
          </button>
        </div>
      </div>

      {/* Filter & Search Toolbar */}
      <div className="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm space-y-3">
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
          {/* Search Box */}
          <div className="relative">
            <span className="material-symbols-outlined absolute left-3 top-2.5 text-slate-400 text-[18px]">search</span>
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Cari kode, nama staf, kendala..."
              className="w-full pl-9 pr-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:ring-2 focus:ring-secondary focus:bg-white"
            />
          </div>

          {/* Status Filter */}
          <div>
            <select
              value={selectedStatus}
              onChange={(e) => setSelectedStatus(e.target.value)}
              className="w-full bg-slate-50 border border-slate-200 rounded-xl px-3 py-2 text-xs font-semibold text-slate-800 focus:outline-none focus:ring-2 focus:ring-secondary"
            >
              <option value="ALL">Semua Status (All)</option>
              <option value="OPEN">Open</option>
              <option value="ASSIGNED">Assigned</option>
              <option value="IN_PROGRESS">In Progress</option>
              <option value="WAITING_USER">Waiting User</option>
              <option value="RESOLVED">Resolved</option>
              <option value="CLOSED">Closed</option>
            </select>
          </div>

          {/* Priority Filter */}
          <div>
            <select
              value={selectedPriority}
              onChange={(e) => setSelectedPriority(e.target.value)}
              className="w-full bg-slate-50 border border-slate-200 rounded-xl px-3 py-2 text-xs font-semibold text-slate-800 focus:outline-none focus:ring-2 focus:ring-secondary"
            >
              <option value="ALL">Semua Prioritas (All)</option>
              <option value="CRITICAL">🔴 Critical (4 Jam SLA)</option>
              <option value="HIGH">🟠 High (1 Hari SLA)</option>
              <option value="MEDIUM">🔵 Medium (2 Hari SLA)</option>
              <option value="LOW">🟢 Low (3 Hari SLA)</option>
            </select>
          </div>

          {/* Department Filter */}
          <div>
            <select
              value={selectedDept}
              onChange={(e) => setSelectedDept(e.target.value)}
              className="w-full bg-slate-50 border border-slate-200 rounded-xl px-3 py-2 text-xs font-semibold text-slate-800 focus:outline-none focus:ring-2 focus:ring-secondary"
            >
              <option value="ALL">Semua Departemen / Unit</option>
              {departments.map((d) => (
                <option key={d.id} value={d.name}>{d.name}</option>
              ))}
            </select>
          </div>
        </div>

        {/* Quick Filter Chips */}
        <div className="flex flex-wrap items-center gap-2 pt-1 border-t border-slate-100">
          <span className="text-[11px] font-bold text-slate-400 uppercase">Filter Cepat:</span>
          {[
            { label: 'Semua', status: 'ALL' },
            { label: '🔴 Tiket Kritis (SLA 4 Jam)', status: 'CRITICAL', isPriority: true },
            { label: 'Menunggu Teknisi (Open)', status: 'OPEN' },
            { label: 'Sedang Ditangani (In Progress)', status: 'IN_PROGRESS' },
            { label: 'Selesai (Resolved)', status: 'RESOLVED' }
          ].map((chip) => {
            const isActive = chip.isPriority ? selectedPriority === chip.status : selectedStatus === chip.status;
            return (
              <button
                key={chip.label}
                onClick={() => {
                  if (chip.isPriority) {
                    setSelectedPriority(chip.status);
                  } else {
                    setSelectedStatus(chip.status);
                    setSelectedPriority('ALL');
                  }
                }}
                className={`px-3 py-1 rounded-full text-xs font-semibold transition-all ${
                  isActive
                    ? 'bg-primary text-white shadow-sm'
                    : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
                }`}
              >
                {chip.label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Tickets Master Table */}
      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-50 text-slate-600 border-b border-slate-200 uppercase font-bold text-[10px]">
              <tr>
                <th className="px-4 py-3.5">ID Tiket</th>
                <th className="px-4 py-3.5">Subjek Kendala & Unit</th>
                <th className="px-4 py-3.5">Prioritas</th>
                <th className="px-4 py-3.5">Status</th>
                <th className="px-4 py-3.5">Pelapor</th>
                <th className="px-4 py-3.5">Teknisi Bertugas</th>
                <th className="px-4 py-3.5 text-right">Aksi</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {filteredTickets.length === 0 ? (
                <tr>
                  <td colSpan="8" className="px-4 py-8 text-center text-slate-400">
                    Tidak ada tiket yang cocok dengan kriteria pencarian / filter.
                  </td>
                </tr>
              ) : (
                filteredTickets.map((ticket) => (
                  <tr key={ticket.id} className="hover:bg-slate-50/80 transition-colors">
                    <td className="px-4 py-3.5 font-mono font-bold text-secondary whitespace-nowrap">
                      {ticket.code}
                    </td>
                    <td className="px-4 py-3.5 min-w-[240px]">
                      <p className="font-bold text-slate-900 leading-snug">{ticket.title}</p>
                      <p className="text-[11px] text-slate-500 mt-0.5">{ticket.department}</p>
                    </td>
                    <td className="px-4 py-3.5 whitespace-nowrap">
                      <PriorityBadge priority={ticket.priority} />
                    </td>
                    <td className="px-4 py-3.5 whitespace-nowrap">
                      <StatusBadge status={ticket.status} />
                    </td>
                    <td className="px-4 py-3.5 whitespace-nowrap">
                      <p className="font-semibold text-slate-800">{ticket.reporter?.name}</p>
                      <p className="text-[10px] text-slate-400">{ticket.reporter?.role}</p>
                    </td>
                    <td className="px-4 py-3.5 whitespace-nowrap">
                      {ticket.assignee ? (
                        <div className="flex items-center gap-1.5">
                          <span className="w-6 h-6 rounded-full bg-primary-container text-white text-[10px] font-bold flex items-center justify-center">
                            {ticket.assignee.name ? ticket.assignee.name.substring(0, 2).toUpperCase() : 'AF'}
                          </span>
                          <div>
                            <p className="font-bold text-slate-800">{ticket.assignee.name}</p>
                            <p className="text-[10px] text-slate-400">{ticket.assignee.role}</p>
                          </div>
                        </div>
                      ) : (
                        <span className="px-2 py-0.5 rounded bg-amber-50 text-amber-700 font-semibold text-[10px] border border-amber-200">
                          Belum Ditugaskan
                        </span>
                      )}
                    </td>
                    <td className="px-4 py-3.5 whitespace-nowrap text-right">
                      <button
                        onClick={() => onSelectTicket(ticket)}
                        className="px-3 py-1.5 bg-secondary text-white hover:bg-primary rounded-lg text-xs font-bold shadow-sm transition-all"
                      >
                        Detail & Kelola
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        <div className="p-4 border-t border-slate-200 bg-slate-50 flex items-center justify-between text-xs text-slate-500">
          <span>Menampilkan {filteredTickets.length} dari {tickets.length} total tiket</span>
          <div className="flex items-center gap-1">
            <button className="px-2.5 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-50">
              Sebelumnya
            </button>
            <span className="px-3 py-1 rounded bg-secondary text-white font-bold">1</span>
            <button className="px-2.5 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-50">
              Selanjutnya
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}

