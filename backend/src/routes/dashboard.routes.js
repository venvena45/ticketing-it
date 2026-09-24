import { Router } from 'express';
import { PrismaClient } from '@prisma/client';
import { authRequired } from '../middlewares/auth.js';

const router = Router();
const prisma = new PrismaClient();

// GET /api/dashboard - Real-time statistics from database
router.get('/', authRequired, async (req, res) => {
  try {
    const role = req.user.role;
    const userId = req.user.id;

    const where = {};
    if (role === 'USER') {
      where.reporterId = userId;
    } else if (role === 'TECHNICIAN') {
      where.OR = [
        { assigneeId: userId },
        { status: 'OPEN' }
      ];
    }

    const tickets = await prisma.ticket.findMany({
      where,
      include: {
        reporter: { select: { id: true, name: true, role: true, division: true } },
        assignee: { select: { id: true, name: true, role: true, division: true } }
      },
      orderBy: { createdAt: 'desc' }
    });

    const totalTickets = tickets.length;
    const openTickets = tickets.filter((t) => t.status === 'OPEN').length;
    const assignedTickets = tickets.filter((t) => t.status === 'ASSIGNED').length;
    const inProgressTickets = tickets.filter((t) => t.status === 'IN_PROGRESS').length;
    const waitingUserTickets = tickets.filter((t) => t.status === 'WAITING_USER').length;
    const resolvedTickets = tickets.filter((t) => t.status === 'RESOLVED').length;
    const closedTickets = tickets.filter((t) => t.status === 'CLOSED').length;
    const activeTickets = openTickets + assignedTickets + inProgressTickets + waitingUserTickets;

    const criticalTickets = tickets.filter(
      (t) => t.priority === 'CRITICAL' && t.status !== 'CLOSED' && t.status !== 'RESOLVED'
    ).length;

    const priorityCounts = {
      CRITICAL: tickets.filter((t) => t.priority === 'CRITICAL').length,
      HIGH: tickets.filter((t) => t.priority === 'HIGH').length,
      MEDIUM: tickets.filter((t) => t.priority === 'MEDIUM').length,
      LOW: tickets.filter((t) => t.priority === 'LOW').length
    };

    const departmentCounts = {};
    tickets.forEach((t) => {
      const dept = t.department || 'Lainnya';
      departmentCounts[dept] = (departmentCounts[dept] || 0) + 1;
    });

    // Technicians list & counts (from database)
    const technicians = await prisma.user.findMany({
      where: { role: 'TECHNICIAN' },
      select: {
        id: true,
        name: true,
        email: true,
        role: true,
        division: true,
        _count: {
          select: { assigned: true }
        }
      }
    });

    // Real SLA Compliance calculation
    const completedTickets = tickets.filter((t) => t.status === 'RESOLVED' || t.status === 'CLOSED');
    let onTimeCount = 0;
    completedTickets.forEach((t) => {
      if (t.slaDue && new Date(t.updatedAt) <= new Date(t.slaDue)) {
        onTimeCount++;
      } else if (!t.slaDue) {
        onTimeCount++;
      }
    });
    const slaComplianceRate = completedTickets.length > 0
      ? Math.round((onTimeCount / completedTickets.length) * 100)
      : 100;

    res.json({
      success: true,
      data: {
        role,
        user: {
          id: req.user.id,
          name: req.user.name,
          email: req.user.email,
          role: req.user.role
        },
        counts: {
          total: totalTickets,
          active: activeTickets,
          open: openTickets,
          assigned: assignedTickets,
          inProgress: inProgressTickets,
          waitingUser: waitingUserTickets,
          resolved: resolvedTickets,
          closed: closedTickets,
          critical: criticalTickets,
          techniciansCount: technicians.length,
          slaCompliance: slaComplianceRate
        },
        priorities: priorityCounts,
        departments: departmentCounts,
        recentTickets: tickets.slice(0, 10),
        technicians
      }
    });
  } catch (err) {
    console.error('Dashboard error:', err);
    res.status(500).json({ success: false, message: 'Gagal mengambil statistik dashboard: ' + err.message });
  }
});

export default router;

