import { Router } from 'express';
import { PrismaClient } from '@prisma/client';
import { authRequired, roleRequired } from '../middlewares/auth.js';

const router = Router();
const prisma = new PrismaClient();

// GET /api/settings
router.get('/', authRequired, async (req, res) => {
  try {
    const settings = await prisma.setting.findMany();
    const settingsMap = {};
    settings.forEach((s) => {
      try {
        settingsMap[s.key] = JSON.parse(s.value);
      } catch {
        settingsMap[s.key] = s.value;
      }
    });

    res.json({
      success: true,
      data: settingsMap
    });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Gagal mengambil pengaturan: ' + err.message });
  }
});

// PUT /api/settings (Admin only)
router.put('/', authRequired, roleRequired('ADMIN'), async (req, res) => {
  try {
    const body = req.body;
    for (const [key, val] of Object.entries(body)) {
      const stringValue = typeof val === 'object' ? JSON.stringify(val) : String(val);
      await prisma.setting.upsert({
        where: { key },
        update: { value: stringValue },
        create: { key, value: stringValue }
      });
    }

    res.json({
      success: true,
      message: 'Pengaturan berhasil diperbarui'
    });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Gagal menyimpan pengaturan: ' + err.message });
  }
});

export default router;

