import { Router } from 'express';
import bcrypt from 'bcrypt';
import jwt from 'jsonwebtoken';
import { PrismaClient } from '@prisma/client';
import { authRequired } from '../middlewares/auth.js';

const router = Router();
const prisma = new PrismaClient();

// POST /api/auth/login
router.post('/login', async (req, res) => {
  try {
    const { email, password } = req.body;
    if (!email || !password) {
      return res.status(400).json({ success: false, message: 'Email dan password wajib diisi' });
    }

    const user = await prisma.user.findUnique({ where: { email: email.toLowerCase() } });
    if (!user || !(await bcrypt.compare(password, user.password))) {
      return res.status(401).json({ success: false, message: 'Email atau password salah' });
    }

    // Update lastLogin
    await prisma.user.update({
      where: { id: user.id },
      data: { lastLogin: new Date() }
    }).catch(() => {}); // ignore if column doesn't exist yet

    const token = jwt.sign(
      { id: user.id, email: user.email, role: user.role },
      process.env.JWT_SECRET,
      { expiresIn: '7d' }
    );

    res.json({
      success: true,
      message: 'Login berhasil',
      data: {
        token,
        user: {
          id: user.id,
          name: user.name,
          email: user.email,
          role: user.role,
          division: user.division
        }
      }
    });
  } catch (err) {
    console.error('Login error:', err);
    res.status(500).json({ success: false, message: 'Internal server error' });
  }
});

// GET /api/auth/me — Ambil profil user yang sedang login dari database
router.get('/me', authRequired, async (req, res) => {
  try {
    const user = await prisma.user.findUnique({
      where: { id: req.user.id },
      select: {
        id: true,
        name: true,
        email: true,
        role: true,
        division: true,
        createdAt: true,
        _count: {
          select: {
            tickets: true,  // tiket yang dilaporkan
            assigned: true  // tiket yang ditugaskan (jika teknisi)
          }
        }
      }
    });

    if (!user) {
      return res.status(404).json({ success: false, message: 'User tidak ditemukan' });
    }

    res.json({
      success: true,
      data: user
    });
  } catch (err) {
    console.error('Error fetching /me:', err);
    res.status(500).json({ success: false, message: 'Internal server error' });
  }
});

// PUT /api/auth/profile — Update profil user yang sedang login
router.put('/profile', authRequired, async (req, res) => {
  try {
    const { name, division } = req.body;
    const updateData = {};

    if (name) {
      if (!name.trim() || name.trim().length < 3) {
        return res.status(400).json({ success: false, message: 'Nama minimal 3 karakter' });
      }
      updateData.name = name.trim();
    }

    if (division !== undefined) {
      updateData.division = division ? division.trim() : null;
    }

    const user = await prisma.user.update({
      where: { id: req.user.id },
      data: updateData,
      select: {
        id: true,
        name: true,
        email: true,
        role: true,
        division: true,
        createdAt: true
      }
    });

    res.json({
      success: true,
      message: 'Profil berhasil diperbarui',
      data: user
    });
  } catch (err) {
    console.error('Error updating profile:', err);
    res.status(500).json({ success: false, message: 'Gagal memperbarui profil' });
  }
});

// PUT /api/auth/change-password — Ganti password user yang sedang login
router.put('/change-password', authRequired, async (req, res) => {
  try {
    const { currentPassword, newPassword } = req.body;

    if (!currentPassword || !newPassword) {
      return res.status(400).json({ success: false, message: 'Password lama dan baru wajib diisi' });
    }
    if (newPassword.length < 6) {
      return res.status(400).json({ success: false, message: 'Password baru minimal 6 karakter' });
    }

    const user = await prisma.user.findUnique({ where: { id: req.user.id } });
    if (!user || !(await bcrypt.compare(currentPassword, user.password))) {
      return res.status(401).json({ success: false, message: 'Password lama tidak sesuai' });
    }

    const hashedPassword = await bcrypt.hash(newPassword, 10);
    await prisma.user.update({
      where: { id: req.user.id },
      data: { password: hashedPassword }
    });

    res.json({ success: true, message: 'Password berhasil diubah' });
  } catch (err) {
    console.error('Error changing password:', err);
    res.status(500).json({ success: false, message: 'Gagal mengubah password' });
  }
});

// POST /api/auth/register
router.post('/register', async (req, res) => {
  try {
    const { name, email, password, role = 'USER', division } = req.body;

    if (!name || !name.trim() || name.trim().length < 3) {
      return res.status(400).json({ success: false, message: 'Nama minimal 3 karakter' });
    }
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!email || !emailRegex.test(email)) {
      return res.status(400).json({ success: false, message: 'Format email tidak valid' });
    }
    if (!password || password.length < 6) {
      return res.status(400).json({ success: false, message: 'Password minimal 6 karakter' });
    }

    const hashedPassword = await bcrypt.hash(password, 10);
    const validRoles = ['USER', 'TECHNICIAN', 'ADMIN'];
    const roleUpper = (role || 'USER').toUpperCase();

    const user = await prisma.user.create({
      data: {
        name: name.trim(),
        email: email.toLowerCase(),
        password: hashedPassword,
        role: validRoles.includes(roleUpper) ? roleUpper : 'USER',
        division: division ? division.trim() : null
      },
      select: { id: true, name: true, email: true, role: true, division: true }
    });

    res.status(201).json({ success: true, data: user });
  } catch {
    res.status(409).json({ success: false, message: 'Email sudah terdaftar' });
  }
});

export default router;
