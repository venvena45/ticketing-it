import { Router } from 'express';
import { PrismaClient } from '@prisma/client';
import { authRequired } from '../middlewares/auth.js';

const router = Router();
const prisma = new PrismaClient();

// GET /api/activity
router.get('/', authRequired, async (req, res) => {
  try {
    const where = {};
    if (req.user.role === 'USER') {
      where.userId = req.user.id;
    }

    const activities = await prisma.activityLog.findMany({
      where,
      include: {
        user: { select: { id: true, name: true, role: true, division: true } }
      },
      orderBy: { createdAt: 'desc' },
      take: 50
    });

    res.json({
      success: true,
      data: activities
    });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Gagal mengambil log aktivitas: ' + err.message });
  }
});

export default router;

