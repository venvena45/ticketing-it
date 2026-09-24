import { Router } from 'express';
import { PrismaClient } from '@prisma/client';
import { authRequired, roleRequired } from '../middlewares/auth.js';

const router = Router();
const prisma = new PrismaClient();

// GET /api/master/departments
router.get('/departments', authRequired, async (req, res) => {
  try {
    const departments = await prisma.department.findMany({
      orderBy: { name: 'asc' }
    });

    // Count active tickets for each department
    const tickets = await prisma.ticket.findMany({
      where: {
        status: { in: ['OPEN', 'ASSIGNED', 'IN_PROGRESS', 'WAITING_USER'] }
      },
      select: { department: true }
    });

    const counts = {};
    tickets.forEach((t) => {
      counts[t.department] = (counts[t.department] || 0) + 1;
    });

    const enriched = departments.map((d) => ({
      ...d,
      activeTickets: counts[d.name] || 0
    }));

    res.json({ success: true, data: enriched });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Gagal mengambil data departemen: ' + err.message });
  }
});

// POST /api/master/departments (Admin only)
router.post('/departments', authRequired, roleRequired('ADMIN'), async (req, res) => {
  try {
    const { name, code, head, totalStaff } = req.body;
    if (!name || !name.trim()) {
      return res.status(400).json({ success: false, message: 'Nama departemen wajib diisi' });
    }

    const dept = await prisma.department.create({
      data: {
        name: name.trim(),
        code: code ? code.trim() : null,
        head: head ? head.trim() : null,
        totalStaff: totalStaff ? parseInt(totalStaff) : 0
      }
    });

    res.status(201).json({ success: true, message: 'Departemen berhasil ditambahkan', data: dept });
  } catch (err) {
    res.status(400).json({ success: false, message: 'Gagal menambahkan departemen: ' + err.message });
  }
});

// DELETE /api/master/departments/:id (Admin only)
router.delete('/departments/:id', authRequired, roleRequired('ADMIN'), async (req, res) => {
  try {
    const id = parseInt(req.params.id);
    await prisma.department.delete({ where: { id } });
    res.json({ success: true, message: 'Departemen berhasil dihapus' });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Gagal menghapus departemen: ' + err.message });
  }
});

// GET /api/master/categories
router.get('/categories', authRequired, async (req, res) => {
  try {
    const categories = await prisma.category.findMany({
      orderBy: { name: 'asc' }
    });
    res.json({ success: true, data: categories });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Gagal mengambil data kategori: ' + err.message });
  }
});

// POST /api/master/categories (Admin only)
router.post('/categories', authRequired, roleRequired('ADMIN'), async (req, res) => {
  try {
    const { name, code, defaultPriority, slaHours } = req.body;
    if (!name || !name.trim()) {
      return res.status(400).json({ success: false, message: 'Nama kategori wajib diisi' });
    }

    const cat = await prisma.category.create({
      data: {
        name: name.trim(),
        code: code ? code.trim() : null,
        defaultPriority: defaultPriority || 'MEDIUM',
        slaHours: slaHours ? parseInt(slaHours) : 24
      }
    });

    res.status(201).json({ success: true, message: 'Kategori berhasil dibuat', data: cat });
  } catch (err) {
    res.status(400).json({ success: false, message: 'Gagal membuat kategori: ' + err.message });
  }
});

// DELETE /api/master/categories/:id (Admin only)
router.delete('/categories/:id', authRequired, roleRequired('ADMIN'), async (req, res) => {
  try {
    const id = parseInt(req.params.id);
    await prisma.category.delete({ where: { id } });
    res.json({ success: true, message: 'Kategori berhasil dihapus' });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Gagal menghapus kategori: ' + err.message });
  }
});

export default router;

