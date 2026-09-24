import { Router } from 'express';
import { PrismaClient } from '@prisma/client';
import { authRequired } from '../middlewares/auth.js';

const router = Router();
const prisma = new PrismaClient();

// GET /api/notifications
router.get('/', authRequired, async (req, res) => {
  try {
    const notifications = await prisma.notification.findMany({
      where: { userId: req.user.id },
      orderBy: { createdAt: 'desc' },
      take: 20
    });

    const unreadCount = await prisma.notification.count({
      where: { userId: req.user.id, isRead: false }
    });

    res.json({
      success: true,
      data: {
        notifications,
        unreadCount
      }
    });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Gagal mengambil notifikasi: ' + err.message });
  }
});

// PATCH /api/notifications/:id/read
router.patch('/:id/read', authRequired, async (req, res) => {
  try {
    const id = parseInt(req.params.id);
    await prisma.notification.updateMany({
      where: { id, userId: req.user.id },
      data: { isRead: true }
    });
    res.json({ success: true, message: 'Notifikasi ditandai sudah dibaca' });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Gagal memperbarui notifikasi: ' + err.message });
  }
});

// PATCH /api/notifications/read-all
router.patch('/read-all', authRequired, async (req, res) => {
  try {
    await prisma.notification.updateMany({
      where: { userId: req.user.id, isRead: false },
      data: { isRead: true }
    });
    res.json({ success: true, message: 'Semua notifikasi ditandai sudah dibaca' });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Gagal memperbarui notifikasi: ' + err.message });
  }
});

export default router;

