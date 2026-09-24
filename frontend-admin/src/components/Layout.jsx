import { useState } from 'react';
import Sidebar from './Sidebar';
import Header from './Header';
import CreateTicketModal from './CreateTicketModal';
import TicketDetailModal from './TicketDetailModal';

export default function Layout({
  children,
  tickets = [],
  departments = [],
  categories = [],
  technicians = [],
  onCreateTicket,
  onUpdateTicket,
  selectedTicket,
  onSelectTicket,
  onCloseDetailModal
}) {
  const [showCreateModal, setShowCreateModal] = useState(false);

  const openTicketsCount = tickets.filter((t) => t.status === 'OPEN' || t.status === 'IN_PROGRESS').length;

  return (
    <div className="flex h-screen bg-[#F8FAFC] overflow-hidden text-slate-900 font-sans">
      {/* Sidebar */}
      <Sidebar openCount={openTicketsCount} />

      {/* Main Content Area */}
      <div className="flex-1 flex flex-col min-w-0 overflow-hidden">
        <Header onOpenCreateModal={() => setShowCreateModal(true)} />

        <main className="flex-1 overflow-y-auto p-6">
          <div className="max-w-7xl mx-auto space-y-6">
            {children}
          </div>
        </main>
      </div>

      {/* Modals */}
      {showCreateModal && (
        <CreateTicketModal
          departments={departments}
          categories={categories}
          onClose={() => setShowCreateModal(false)}
          onCreateTicket={(t) => {
            onCreateTicket(t);
            setShowCreateModal(false);
          }}
        />
      )}

      {selectedTicket && (
        <TicketDetailModal
          ticket={selectedTicket}
          technicians={technicians}
          onClose={onCloseDetailModal}
          onUpdateTicket={onUpdateTicket}
        />
      )}
    </div>
  );
}

