import { Router } from 'express';
import { PrismaClient } from '@prisma/client';
import multer from 'multer';
import path from 'path';
import { fileURLToPath } from 'url';
import { authRequired } from '../middlewares/auth.js';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const router = Router();
const prisma = new PrismaClient();

const storage = multer.diskStorage({
  destination: (req, file, cb) => {
    cb(null, path.join(__dirname, '../../uploads'));
  },
  filename: (req, file, cb) => {
    const uniqueSuffix = Date.now() + '-' + Math.round(Math.random() * 1e9);
    const ext = path.extname(file.originalname);
    cb(null, 'ticket-' + uniqueSuffix + ext);
  }
});

const upload = multer({
  storage,
  limits: { fileSize: 10 * 1024 * 1024 },
  fileFilter: (req, file, cb) => {
    const allowedTypes = /jpeg|jpg|png|gif|webp|pdf/;
    const extname = allowedTypes.test(path.extname(file.originalname).toLowerCase());
    const mimetype = allowedTypes.test(file.mimetype);
    if (extname && mimetype) {
      return cb(null, true);
    }
    cb(new Error('Hanya file gambar (jpg, png, gif, webp) dan PDF yang diizinkan'));
  }
});

// GET /api/tickets - Role-Based Filtering
router.get('/', authRequired, async (req, res) => {
  try {
    const { status, priority, department, search } = req.query;
    const where = {};

    // Role-based Access Control
    if (req.user.role === 'USER') {
      where.reporterId = req.user.id;
    } else if (req.user.role === 'TECHNICIAN') {
      // Show assigned tickets or all open tickets
      where.OR = [
        { assigneeId: req.user.id },
        { status: 'OPEN' }
      ];
    }
    // ADMIN sees all

    if (status && status !== 'ALL') {
      where.status = status;
    }
    if (priority && priority !== 'ALL') {
      where.priority = priority;
    }
    if (department && department !== 'ALL') {
      where.department = department;
    }
    if (search) {
      const searchCondition = [
        { code: { contains: search } },
        { title: { contains: search } },
        { description: { contains: search } },
        { department: { contains: search } }
      ];
      if (where.OR) {
        where.AND = [{ OR: where.OR }, { OR: searchCondition }];
        delete where.OR;
      } else {
        where.OR = searchCondition;
      }
    }

    const tickets = await prisma.ticket.findMany({
      where,
      include: {
        reporter: { select: { id: true, name: true, email: true, role: true, division: true } },
        assignee: { select: { id: true, name: true, email: true, role: true, division: true } },
        comments: {
          include: {
            author: { select: { id: true, name: true, role: true, email: true } }
          },
          orderBy: { createdAt: 'asc' }
        },
        attachments: true
      },
      orderBy: { createdAt: 'desc' }
    });

    res.json({
      success: true,
      data: tickets
    });
  } catch (err) {
    console.error('Error fetching tickets:', err);
    res.status(500).json({ success: false, message: 'Gagal mengambil data tiket: ' + err.message });
  }
});

// GET /api/tickets/:id - Single ticket
router.get('/:id', authRequired, async (req, res) => {
  try {
    const id = parseInt(req.params.id);
    const ticket = await prisma.ticket.findUnique({
      where: { id },
      include: {
        reporter: { select: { id: true, name: true, email: true, role: true, division: true } },
        assignee: { select: { id: true, name: true, email: true, role: true, division: true } },
        comments: {
          include: {
            author: { select: { id: true, name: true, role: true, email: true } }
          },
          orderBy: { createdAt: 'asc' }
        },
        attachments: true
      }
    });

    if (!ticket) {
      return res.status(404).json({ success: false, message: 'Tiket tidak ditemukan' });
    }

    // Role-based Ownership check
    if (req.user.role === 'USER' && ticket.reporterId !== req.user.id) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Anda bukan pemilik tiket ini' });
    }

    res.json({
      success: true,
      data: ticket
    });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Error server: ' + err.message });
  }
});

// POST /api/tickets - Create ticket
router.post('/', authRequired, upload.any(), async (req, res) => {
  try {
    const { title, description, department, priority = 'MEDIUM', assigneeId } = req.body;

    if (!title || !title.trim()) {
      return res.status(400).json({ success: false, message: 'Judul tiket wajib diisi' });
    }
    if (!department || !department.trim()) {
      return res.status(400).json({ success: false, message: 'Departemen wajib diisi' });
    }
    if (title.trim().length < 5) {
      return res.status(400).json({ success: false, message: 'Judul tiket minimal 5 karakter' });
    }

    const validPriorities = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];
    const pUpper = priority.toUpperCase();
    if (!validPriorities.includes(pUpper)) {
      return res.status(400).json({ success: false, message: 'Prioritas tidak valid' });
    }

    const count = await prisma.ticket.count();
    const code = `TK-${String(count + 1).padStart(4, '0')}`;
    const slaHours = { LOW: 72, MEDIUM: 48, HIGH: 24, CRITICAL: 4 };
    const slaDue = new Date(Date.now() + (slaHours[pUpper] || 48) * 3600000);

    const attachmentData = req.files && req.files.length > 0
      ? req.files.map((file) => ({
          filename: file.originalname,
          path: `/uploads/${file.filename}`,
          mimeType: file.mimetype
        }))
      : [];

    const ticket = await prisma.ticket.create({
      data: {
        code,
        title: title.trim(),
        description: description ? description.trim() : '',
        department: department.trim(),
        priority: pUpper,
        status: assigneeId ? 'ASSIGNED' : 'OPEN',
        reporterId: req.user.id,
        assigneeId: assigneeId ? parseInt(assigneeId) : null,
        slaDue,
        attachments: attachmentData.length > 0 ? { create: attachmentData } : undefined
      },
      include: {
        reporter: { select: { id: true, name: true, email: true, role: true, division: true } },
        assignee: { select: { id: true, name: true, email: true, role: true, division: true } },
        attachments: true,
        comments: true
      }
    });

    // Record Activity Log
    await prisma.activityLog.create({
      data: {
        userId: req.user.id,
        action: 'CREATE_TICKET',
        details: `Membuat tiket ${code}: "${title.trim()}" (${pUpper})`
      }
    }).catch(() => {});

    // Notify Admins and Assignee
    if (assigneeId) {
      await prisma.notification.create({
        data: {
          userId: parseInt(assigneeId),
          title: 'Penugasan Tiket Baru',
          message: `Anda ditugaskan pada tiket ${code}: ${title.trim()}`
        }
      }).catch(() => {});
    }

    res.status(201).json({
      success: true,
      message: 'Tiket berhasil dibuat',
      data: ticket
    });
  } catch (err) {
    console.error('Error creating ticket:', err);
    res.status(500).json({ success: false, message: 'Gagal membuat tiket: ' + err.message });
  }
});

// PATCH /api/tickets/:id - Update ticket
router.patch('/:id', authRequired, async (req, res) => {
  try {
    const id = parseInt(req.params.id);
    const { status, assigneeId, priority, title, description, department } = req.body;
    const updateData = {};

    const existingTicket = await prisma.ticket.findUnique({ where: { id } });
    if (!existingTicket) {
      return res.status(404).json({ success: false, message: 'Tiket tidak ditemukan' });
    }

    if (status) {
      const statusUpper = status.toUpperCase();
      updateData.status = statusUpper;
    }

    if (priority) {
      const priorityUpper = priority.toUpperCase();
      updateData.priority = priorityUpper;
    }

    if (title) updateData.title = title.trim();
    if (description !== undefined) updateData.description = description.trim();
    if (department) updateData.department = department.trim();

    if (assigneeId !== undefined) {
      if (assigneeId) {
        updateData.assigneeId = parseInt(assigneeId);
        if (!status || status === 'OPEN') {
          updateData.status = 'ASSIGNED';
        }
      } else {
        updateData.assigneeId = null;
      }
    }

    const ticket = await prisma.ticket.update({
      where: { id },
      data: updateData,
      include: {
        reporter: { select: { id: true, name: true, email: true, role: true, division: true } },
        assignee: { select: { id: true, name: true, email: true, role: true, division: true } },
        comments: {
          include: {
            author: { select: { id: true, name: true, role: true, email: true } }
          },
          orderBy: { createdAt: 'asc' }
        },
        attachments: true
      }
    });

    // Record activity
    await prisma.activityLog.create({
      data: {
        userId: req.user.id,
        action: 'UPDATE_TICKET',
        details: `Memperbarui tiket ${ticket.code} (Status: ${ticket.status})`
      }
    }).catch(() => {});

    // Notify reporter on status change
    if (status && ticket.reporterId !== req.user.id) {
      await prisma.notification.create({
        data: {
          userId: ticket.reporterId,
          title: `Status Tiket ${ticket.code} Berubah`,
          message: `Tiket "${ticket.title}" kini berstatus ${ticket.status}`
        }
      }).catch(() => {});
    }

    res.json({
      success: true,
      message: 'Tiket berhasil diperbarui',
      data: ticket
    });
  } catch (err) {
    console.error('Error updating ticket:', err);
    res.status(500).json({ success: false, message: 'Gagal memperbarui tiket: ' + err.message });
  }
});

// POST /api/tickets/:id/comments - Add comment (Chat / Komunikasi)
router.post('/:id/comments', authRequired, async (req, res) => {
  try {
    const ticketId = parseInt(req.params.id);
    const { body } = req.body;

    if (!body || !body.trim()) {
      return res.status(400).json({ success: false, message: 'Komentar tidak boleh kosong' });
    }

    const ticket = await prisma.ticket.findUnique({ where: { id: ticketId } });
    if (!ticket) {
      return res.status(404).json({ success: false, message: 'Tiket tidak ditemukan' });
    }

    const comment = await prisma.comment.create({
      data: {
        body: body.trim(),
        ticketId,
        authorId: req.user.id
      },
      include: {
        author: { select: { id: true, name: true, role: true, email: true } }
      }
    });

    // Record activity
    await prisma.activityLog.create({
      data: {
        userId: req.user.id,
        action: 'ADD_COMMENT',
        details: `Menambahkan pesan pada tiket ${ticket.code}`
      }
    }).catch(() => {});

    // Notify ticket owner / assignee if someone else replied
    const recipientId = req.user.id === ticket.reporterId ? ticket.assigneeId : ticket.reporterId;
    if (recipientId) {
      await prisma.notification.create({
        data: {
          userId: recipientId,
          title: `Pesan Baru pada Tiket ${ticket.code}`,
          message: `${comment.author.name}: ${body.trim().substring(0, 80)}`
        }
      }).catch(() => {});
    }

    res.status(201).json({
      success: true,
      message: 'Komentar berhasil dikirim',
      data: comment
    });
  } catch (err) {
    console.error('Error adding comment:', err);
    res.status(500).json({ success: false, message: 'Gagal menambahkan komentar: ' + err.message });
  }
});

// GET /api/tickets/:id/comments
router.get('/:id/comments', authRequired, async (req, res) => {
  try {
    const ticketId = parseInt(req.params.id);
    const comments = await prisma.comment.findMany({
      where: { ticketId },
      include: {
        author: { select: { id: true, name: true, role: true, email: true } }
      },
      orderBy: { createdAt: 'asc' }
    });

    res.json({
      success: true,
      data: comments
    });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Gagal mengambil komentar: ' + err.message });
  }
});

// POST /api/tickets/:id/attachments
router.post('/:id/attachments', authRequired, upload.single('file'), async (req, res) => {
  try {
    const ticketId = parseInt(req.params.id);
    if (!req.file) {
      return res.status(400).json({ success: false, message: 'File wajib diunggah' });
    }

    const ticket = await prisma.ticket.findUnique({ where: { id: ticketId } });
    if (!ticket) {
      return res.status(404).json({ success: false, message: 'Tiket tidak ditemukan' });
    }

    const attachment = await prisma.attachment.create({
      data: {
        filename: req.file.originalname,
        path: `/uploads/${req.file.filename}`,
        mimeType: req.file.mimetype,
        ticketId
      }
    });

    res.status(201).json({
      success: true,
      message: 'File berhasil diunggah',
      data: attachment
    });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Gagal mengunggah file: ' + err.message });
  }
});

// DELETE /api/tickets/:id (Admin only)
router.delete('/:id', authRequired, async (req, res) => {
  try {
    if (req.user.role !== 'ADMIN') {
      return res.status(403).json({ success: false, message: 'Hanya Administrator yang dapat menghapus tiket' });
    }

    const id = parseInt(req.params.id);
    const ticket = await prisma.ticket.findUnique({ where: { id } });
    if (!ticket) {
      return res.status(404).json({ success: false, message: 'Tiket tidak ditemukan' });
    }

    await prisma.ticket.delete({ where: { id } });

    await prisma.activityLog.create({
      data: {
        userId: req.user.id,
        action: 'DELETE_TICKET',
        details: `Menghapus tiket ${ticket.code}`
      }
    }).catch(() => {});

    res.json({
      success: true,
      message: 'Tiket berhasil dihapus',
      data: { id }
    });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Gagal menghapus tiket: ' + err.message });
  }
});

export default router;
