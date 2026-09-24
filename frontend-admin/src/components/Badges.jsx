export function PriorityBadge({ priority }) {
  const configs = {
    CRITICAL: {
      bg: 'bg-red-50 text-red-700 border-red-200',
      dot: 'bg-red-600 animate-ping',
      label: 'CRITICAL • 4h SLA'
    },
    HIGH: {
      bg: 'bg-orange-50 text-orange-700 border-orange-200',
      dot: 'bg-orange-500',
      label: 'HIGH • 1 Day'
    },
    MEDIUM: {
      bg: 'bg-blue-50 text-blue-700 border-blue-200',
      dot: 'bg-blue-500',
      label: 'MEDIUM • 2 Days'
    },
    LOW: {
      bg: 'bg-green-50 text-green-700 border-green-200',
      dot: 'bg-green-500',
      label: 'LOW • 3 Days'
    }
  };

  const config = configs[priority?.toUpperCase()] || configs.MEDIUM;

  return (
    <span className={`inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-xs font-semibold border ${config.bg}`}>
      <span className="relative flex h-2 w-2">
        <span className={`absolute inline-flex h-full w-full rounded-full opacity-75 ${config.dot}`}></span>
        <span className={`relative inline-flex rounded-full h-2 w-2 ${config.dot.replace('animate-ping', '')}`}></span>
      </span>
      {config.label}
    </span>
  );
}

export function StatusBadge({ status }) {
  const configs = {
    OPEN: {
      bg: 'bg-sky-50 text-sky-700 border-sky-200',
      label: 'OPEN',
      icon: 'pending'
    },
    ASSIGNED: {
      bg: 'bg-indigo-50 text-indigo-700 border-indigo-200',
      label: 'ASSIGNED',
      icon: 'assignment_ind'
    },
    IN_PROGRESS: {
      bg: 'bg-amber-50 text-amber-800 border-amber-200',
      label: 'IN PROGRESS',
      icon: 'autorenew'
    },
    WAITING_USER: {
      bg: 'bg-purple-50 text-purple-700 border-purple-200',
      label: 'WAITING USER',
      icon: 'hourglass_top'
    },
    RESOLVED: {
      bg: 'bg-teal-50 text-teal-700 border-teal-200',
      label: 'RESOLVED',
      icon: 'check_circle'
    },
    CLOSED: {
      bg: 'bg-slate-100 text-slate-700 border-slate-200',
      label: 'CLOSED',
      icon: 'lock'
    }
  };

  const config = configs[status?.toUpperCase()] || {
    bg: 'bg-gray-100 text-gray-700 border-gray-200',
    label: status,
    icon: 'info'
  };

  return (
    <span className={`inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-medium border ${config.bg}`}>
      <span className="material-symbols-outlined text-[13px]">{config.icon}</span>
      {config.label}
    </span>
  );
}

export function RoleBadge({ role }) {
  const configs = {
    ADMIN: { bg: 'bg-primary-container text-white', label: 'Admin IT' },
    IT_SUPPORT: { bg: 'bg-blue-100 text-blue-800', label: 'Teknisi IT' },
    USER: { bg: 'bg-slate-100 text-slate-700', label: 'Staf RS' }
  };

  const config = configs[role] || configs.USER;

  return (
    <span className={`inline-flex items-center px-2 py-0.5 rounded text-[11px] font-semibold ${config.bg}`}>
      {config.label}
    </span>
  );
}

