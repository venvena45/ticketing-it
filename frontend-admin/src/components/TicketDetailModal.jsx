import { useState, useRef, useEffect } from 'react';
import { PriorityBadge, StatusBadge } from './Badges';
import * as api from '../services/api';

export default function TicketDetailModal({ ticket, technicians = [], onClose, onUpdateTicket }) {
  if (!ticket) return null;

  const fileInputRef = useRef(null);
  const commentsEndRef = useRef(null);
  const [currentStatus, setCurrentStatus] = useState(ticket.status);
  const [assignedTechId, setAssignedTechId] = useState(ticket.assigneeId || '');
  const [commentText, setCommentText] = useState('');
  const [comments, setComments] = useState(ticket.comments || []);
  const [isSendingComment, setIsSendingComment] = useState(false);

  useEffect(() => {
    setCurrentStatus(ticket.status);
    setAssignedTechId(ticket.assigneeId || '');
    if (ticket.id) {
      const fetchComments = async () => {
        try {
          const res = await api.getComments(ticket.id);
          const data = res.data?.data || res.data || [];
          setComments(data);
        } catch (err) {
          console.error('Error fetching comments:', err);
        }
      };
      fetchComments();
    }
  }, [ticket.id, ticket.status, ticket.assigneeId]);

  useEffect(() => {
    commentsEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [comments]);

  const [toast, setToast] = useState('');
  const [errorMsg, setErrorMsg] = useState('');
  const [isUploading, setIsUploading] = useState(false);

  const handleFileChange = async (e) => {
    const file = e.target.files[0];
    if (!file) return;

    setIsUploading(true);
    try {
      const res = await api.uploadAttachment(ticket.id, file);
      const data = res.data?.data || res.data;
      const updatedAttachments = [...(ticket.attachments || []), data];
      const updatedTicket = { ...ticket, attachments: updatedAttachments };
      if (onUpdateTicket) onUpdateTicket(updatedTicket);
      setToast('File lampiran berhasil diunggah ke database.');
      setTimeout(() => setToast(''), 2500);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Gagal mengunggah file');
      setTimeout(() => setErrorMsg(''), 3000);
    } finally {
      setIsUploading(false);
      if (fileInputRef.current) fileInputRef.current.value = '';
    }
  };

  const handleStatusChange = async (newStatus) => {
    try {
      const res = await api.updateTicket(ticket.id, { status: newStatus });
      const data = res.data?.data || res.data;
      setCurrentStatus(data.status);
      if (onUpdateTicket) onUpdateTicket(data);
      setToast(`Status tiket berhasil diubah ke ${newStatus}`);
      setTimeout(() => setToast(''), 2500);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Gagal mengubah status');
      setTimeout(() => setErrorMsg(''), 3000);
    }
  };

  const handleAssignTechnician = async (techId) => {
    try {
      const parsedTechId = techId ? parseInt(techId) : null;
      const res = await api.updateTicket(ticket.id, { assigneeId: parsedTechId });
      const data = res.data?.data || res.data;
      setAssignedTechId(parsedTechId || '');
      setCurrentStatus(data.status);
      if (onUpdateTicket) onUpdateTicket(data);
      setToast('Penugasan teknisi berhasil diperbarui');
      setTimeout(() => setToast(''), 2500);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Gagal menugaskan teknisi');
      setTimeout(() => setErrorMsg(''), 3000);
    }
  };

  const handleAddComment = async (e) => {
    e.preventDefault();
    if (!commentText.trim()) {
      setErrorMsg('Komentar tidak boleh kosong');
      setTimeout(() => setErrorMsg(''), 3000);
      return;
    }

    setIsSendingComment(true);
    try {
      const res = await api.addComment(ticket.id, commentText.trim());
      const newComment = res.data?.data || res.data;
      const updatedComments = [...comments, newComment];
      setComments(updatedComments);
      setCommentText('');
      const updatedTicket = { ...ticket, comments: updatedComments };
      if (onUpdateTicket) onUpdateTicket(updatedTicket);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Gagal mengirim komentar');
      setTimeout(() => setErrorMsg(''), 3000);
    } finally {
      setIsSendingComment(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm animate-in fade-in duration-150">
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-4xl max-h-[90vh] flex flex-col overflow-hidden border border-slate-100">
        {/* Modal Header */}
        <div className="px-6 py-4 border-b border-slate-200 bg-slate-50 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <span className="font-mono text-sm font-bold text-secondary bg-blue-50 px-2.5 py-1 rounded-lg border border-blue-200">
              {ticket.code}
            </span>
            <PriorityBadge priority={ticket.priority} />
            <StatusBadge status={currentStatus} />
          </div>
          <button onClick={onClose} className="w-8 h-8 rounded-full flex items-center justify-center text-slate-400 hover:text-slate-700 hover:bg-slate-200 transition-colors">
            <span className="material-symbols-outlined text-[20px]">close</span>
          </button>
        </div>

        {/* Modal Body */}
        <div className="flex-1 overflow-y-auto p-6 space-y-6">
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

          {/* Title & Reporter Banner */}
          <div className="space-y-2">
            <h2 className="text-xl font-bold text-slate-900 leading-snug">{ticket.title}</h2>
            <div className="flex flex-wrap items-center gap-y-1 gap-x-4 text-xs text-slate-500">
              <span className="flex items-center gap-1 font-medium text-slate-700">
                <span className="material-symbols-outlined text-[15px] text-secondary">apartment</span>
                {ticket.department}
              </span>
              <span className="flex items-center gap-1">
                <span className="material-symbols-outlined text-[15px] text-slate-400">person</span>
                Pelapor: <strong className="text-slate-800 font-semibold">{ticket.reporter?.name || 'User'}</strong> ({ticket.reporter?.division || 'Divisi'})
              </span>
              <span className="text-slate-400">
                Dibuat: {new Date(ticket.createdAt).toLocaleString('id-ID')}
              </span>
            </div>
          </div>

          {/* Quick Management Toolbar */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4 p-4 rounded-xl bg-slate-50 border border-slate-200">
            {/* Technician Assignment */}
            <div className="space-y-1.5">
              <label className="block text-xs font-bold text-slate-700 uppercase tracking-wide">
                Tugaskan Teknisi Bertugas:
              </label>
              <select
                value={assignedTechId}
                onChange={(e) => handleAssignTechnician(e.target.value)}
                className="w-full bg-white border border-slate-300 rounded-lg px-3 py-2 text-xs font-medium text-slate-800 focus:outline-none focus:ring-2 focus:ring-secondary"
              >
                <option value="">-- Belum Ditugaskan --</option>
                {technicians.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.name} ({t.division || 'Teknisi IT'})
                  </option>
                ))}
              </select>
            </div>

            {/* Status Selector */}
            <div className="space-y-1.5">
              <label className="block text-xs font-bold text-slate-700 uppercase tracking-wide">
                Ubah Status Tiket:
              </label>
              <div className="flex flex-wrap gap-1.5">
                {['OPEN', 'ASSIGNED', 'IN_PROGRESS', 'WAITING_USER', 'RESOLVED', 'CLOSED'].map((st) => (
                  <button
                    key={st}
                    onClick={() => handleStatusChange(st)}
                    className={`px-2.5 py-1 rounded-lg text-xs font-semibold transition-all ${
                      currentStatus === st
                        ? 'bg-primary text-white shadow-sm'
                        : 'bg-white text-slate-600 border border-slate-200 hover:bg-slate-100'
                    }`}
                  >
                    {st.replace('_', ' ')}
                  </button>
                ))}
              </div>
            </div>
          </div>

          {/* Description & Comments */}
          <div className="space-y-4">
            <div>
              <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500 mb-1.5">Rincian Keluhan & Kronologi</h3>
              <p className="text-sm text-slate-700 leading-relaxed bg-white p-4 rounded-xl border border-slate-200 whitespace-pre-line">
                {ticket.description || 'Tidak ada deskripsi rinci.'}
              </p>
            </div>

            {/* Attachments Section */}
            <div>
              <div className="flex items-center justify-between mb-1.5">
                <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500">Lampiran Bukti Gambar / Berkas</h3>
                <div>
                  <input
                    type="file"
                    ref={fileInputRef}
                    onChange={handleFileChange}
                    accept="image/*,application/pdf"
                    className="hidden"
                  />
                  <button
                    type="button"
                    disabled={isUploading}
                    onClick={() => fileInputRef.current?.click()}
                    className="px-2.5 py-1 bg-secondary text-white rounded-lg text-xs font-bold hover:bg-primary shadow-sm flex items-center gap-1 disabled:opacity-50"
                  >
                    <span className="material-symbols-outlined text-[14px]">upload_file</span>
                    <span>{isUploading ? 'Mengunggah...' : '+ Unggah Bukti'}</span>
                  </button>
                </div>
              </div>

              {ticket.attachments && ticket.attachments.length > 0 ? (
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                  {ticket.attachments.map((att) => {
                    const isImage = att.mimeType?.startsWith('image/') || /\.(jpg|jpeg|png|gif|webp)$/i.test(att.filename);
                    const baseUrl = import.meta.env.VITE_API_URL ? import.meta.env.VITE_API_URL.replace('/api', '') : 'http://localhost:3000';
                    const fileUrl = `${baseUrl}${att.path}`;

                    return (
                      <div key={att.id} className="p-3 bg-white rounded-xl border border-slate-200 space-y-2">
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-2 min-w-0">
                            <span className="material-symbols-outlined text-[20px] text-secondary">
                              {isImage ? 'image' : 'description'}
                            </span>
                            <span className="text-xs font-semibold text-slate-800 truncate">{att.filename}</span>
                          </div>
                          <a
                            href={fileUrl}
                            target="_blank"
                            rel="noopener noreferrer"
                            className="px-2 py-1 bg-slate-100 hover:bg-slate-200 rounded text-[11px] font-bold text-slate-700"
                          >
                            Buka ↗
                          </a>
                        </div>
                        {isImage && (
                          <a href={fileUrl} target="_blank" rel="noopener noreferrer" className="block overflow-hidden rounded-lg border border-slate-100">
                            <img src={fileUrl} alt={att.filename} className="w-full h-32 object-cover hover:scale-105 transition-transform" />
                          </a>
                        )}
                      </div>
                    );
                  })}
                </div>
              ) : (
                <p className="text-xs text-slate-400 bg-slate-50 p-3 rounded-xl border border-slate-200 text-center">
                  Belum ada bukti lampiran yang diunggah.
                </p>
              )}
            </div>

            {/* Comment Thread (Chat Log Database) */}
            <div>
              <div className="flex items-center justify-between mb-1.5">
                <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500">
                  Riwayat Komunikasi Lapangan ({comments.length})
                </h3>
                <span className="text-[10px] text-emerald-600 font-bold bg-emerald-50 px-2 py-0.5 rounded border border-emerald-200">
                  Tersimpan di Database
                </span>
              </div>

              <div className="space-y-3 bg-slate-50 p-4 rounded-xl border border-slate-200 max-h-64 overflow-y-auto">
                {comments.length === 0 ? (
                  <p className="text-xs text-slate-400 text-center py-4">Belum ada komentar pada tiket ini.</p>
                ) : (
                  comments.map((c) => {
                    const isTechnicianOrAdmin = c.author?.role === 'TECHNICIAN' || c.author?.role === 'ADMIN';
                    return (
                      <div
                        key={c.id}
                        className={`flex flex-col ${isTechnicianOrAdmin ? 'items-start' : 'items-end'}`}
                      >
                        <div
                          className={`p-3 rounded-xl max-w-lg border text-xs ${
                            isTechnicianOrAdmin
                              ? 'bg-white border-slate-200 text-slate-800'
                              : 'bg-secondary text-white border-secondary'
                          }`}
                        >
                          <div className="flex items-center justify-between gap-4 mb-1">
                            <span className="font-bold">
                              {c.author?.name || 'Pengguna'} ({c.author?.role || 'USER'})
                            </span>
                            <span className={`text-[10px] ${isTechnicianOrAdmin ? 'text-slate-400' : 'text-blue-100'}`}>
                              {new Date(c.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                            </span>
                          </div>
                          <p className="leading-relaxed whitespace-pre-line">{c.body}</p>
                        </div>
                      </div>
                    );
                  })
                )}
                <div ref={commentsEndRef} />
              </div>

              {/* Send comment input */}
              <form onSubmit={handleAddComment} className="flex gap-2 mt-2">
                <input
                  type="text"
                  value={commentText}
                  onChange={(e) => setCommentText(e.target.value)}
                  placeholder="Ketik catatan teknis atau pesan koordinasi..."
                  className="flex-1 bg-white border border-slate-300 rounded-lg px-3 py-2 text-xs focus:outline-none focus:ring-2 focus:ring-secondary"
                />
                <button
                  type="submit"
                  disabled={isSendingComment}
                  className="px-4 py-2 bg-secondary text-white rounded-lg text-xs font-bold hover:bg-primary disabled:opacity-50 flex items-center gap-1"
                >
                  <span className="material-symbols-outlined text-[15px]">send</span>
                  <span>{isSendingComment ? 'Mengirim...' : 'Kirim'}</span>
                </button>
              </form>
            </div>
          </div>
        </div>

        {/* Modal Footer */}
        <div className="px-6 py-4 border-t border-slate-200 bg-slate-50 flex items-center justify-between">
          <span className="text-xs text-slate-500 font-mono">ID Tiket: #{ticket.id} • SLA: {ticket.priority}</span>
          <div className="flex items-center gap-3">
            <button onClick={onClose} className="px-4 py-2 bg-white border border-slate-300 rounded-lg text-xs font-semibold text-slate-700 hover:bg-slate-100">
              Tutup Modal
            </button>
            <button
              onClick={() => handleStatusChange('RESOLVED')}
              className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg text-xs font-bold shadow-sm"
            >
              Tandai Selesai (Resolved)
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
