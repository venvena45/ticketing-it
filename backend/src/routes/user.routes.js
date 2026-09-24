import { Router } from 'express';
import bcrypt from 'bcrypt';
import { PrismaClient } from '@prisma/client';
import { authRequired, roleRequired } from '../middlewares/auth.js';

const router = Router();
const prisma = new PrismaClient();

// GET all users (Admin & Technician)
router.get('/', authRequired, roleRequired('ADMIN', 'TECHNICIAN'), async (req, res) => {
  try {
    const { role } = req.query;
    const where = {};
    if (role && role !== 'ALL') {
      where.role = role.toUpperCase();
    }

    const users = await prisma.user.findMany({
      where,
      select: {
        id: true,
        name: true,
        email: true,
        role: true,
        division: true,
        createdAt: true,
        lastLogin: true,
        _count: {
          select: {
            tickets: true,
            assigned: true
          }
        }
      },
      orderBy: { createdAt: 'desc' }
    });

    res.json({
      success: true,
      data: users
    });
  } catch (err) {
    console.error('Error fetching users:', err);
    res.status(500).json({ success: false, message: 'Internal server error: ' + err.message });
  }
});

// CREATE user (Admin only)
router.post('/', authRequired, roleRequired('ADMIN'), async (req, res) => {
  try {
    const { name, email, password = 'password123', role = 'USER', division } = req.body;
    
    if (!name || !name.trim()) {
      return res.status(400).json({ success: false, message: 'Nama wajib diisi' });
    }
    if (name.trim().length < 3) {
      return res.status(400).json({ success: false, message: 'Nama minimal 3 karakter' });
    }

    if (!email || !email.trim()) {
      return res.status(400).json({ success: false, message: 'Email wajib diisi' });
    }
    
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
      return res.status(400).json({ success: false, message: 'Format email tidak valid' });
    }

    const validRoles = ['USER', 'TECHNICIAN', 'ADMIN'];
    const roleUpper = (role || 'USER').toUpperCase();
    if (!validRoles.includes(roleUpper)) {
      return res.status(400).json({ success: false, message: 'Role tidak valid' });
    }

    const existing = await prisma.user.findUnique({ where: { email: email.toLowerCase() } });
    if (existing) {
      return res.status(409).json({ success: false, message: 'Email sudah terdaftar dalam sistem' });
    }

    const hashedPassword = await bcrypt.hash(password, 10);
    const user = await prisma.user.create({
      data: {
        name: name.trim(),
        email: email.toLowerCase(),
        password: hashedPassword,
        role: roleUpper,
        division: division ? division.trim() : null
      },
      select: {
        id: true,
        name: true,
        email: true,
        role: true,
        division: true,
        createdAt: true
      }
    });

    await prisma.activityLog.create({
      data: {
        userId: req.user.id,
        action: 'CREATE_USER',
        details: `Menambahkan user baru: ${user.name} (${user.role})`
      }
    }).catch(() => {});

    res.status(201).json({
      success: true,
      message: 'Pengguna berhasil ditambahkan',
      data: user
    });
  } catch (err) {
    console.error('Error creating user:', err);
    res.status(500).json({ success: false, message: 'Gagal membuat pengguna: ' + err.message });
  }
});

// UPDATE user (Admin only)
router.patch('/:id', authRequired, roleRequired('ADMIN'), async (req, res) => {
  try {
    const id = parseInt(req.params.id);
    const { name, email, role, division, password } = req.body;
    const updateData = {};

    const validRoles = ['USER', 'TECHNICIAN', 'ADMIN'];

    if (name) {
      if (!name.trim() || name.trim().length < 3) {
        return res.status(400).json({ success: false, message: 'Nama minimal 3 karakter' });
      }
      updateData.name = name.trim();
    }

    if (email) {
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      if (!emailRegex.test(email)) {
        return res.status(400).json({ success: false, message: 'Format email tidak valid' });
      }
      const existing = await prisma.user.findFirst({ where: { email: email.toLowerCase(), NOT: { id } } });
      if (existing) {
        return res.status(409).json({ success: false, message: 'Email sudah digunakan pengguna lain' });
      }
      updateData.email = email.toLowerCase();
    }

    if (role) {
      const roleUpper = role.toUpperCase();
      if (!validRoles.includes(roleUpper)) {
        return res.status(400).json({ success: false, message: 'Role tidak valid' });
      }
      updateData.role = roleUpper;
    }

    if (division !== undefined) {
      updateData.division = division ? division.trim() : null;
    }

    if (password) {
      if (password.length < 6) {
        return res.status(400).json({ success: false, message: 'Password minimal 6 karakter' });
      }
      updateData.password = await bcrypt.hash(password, 10);
    }

    const user = await prisma.user.update({
      where: { id },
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

    await prisma.activityLog.create({
      data: {
        userId: req.user.id,
        action: 'UPDATE_USER',
        details: `Memperbarui profil user: ${user.name}`
      }
    }).catch(() => {});

    res.json({
      success: true,
      message: 'Pengguna berhasil diperbarui',
      data: user
    });
  } catch (err) {
    console.error('Error updating user:', err);
    res.status(500).json({ success: false, message: 'Gagal memperbarui pengguna: ' + err.message });
  }
});

// RESET password (Admin only)
router.post('/:id/reset-password', authRequired, roleRequired('ADMIN'), async (req, res) => {
  try {
    const id = parseInt(req.params.id);
    const defaultPassword = 'password123';
    const hashedPassword = await bcrypt.hash(defaultPassword, 10);

    const user = await prisma.user.update({
      where: { id },
      data: { password: hashedPassword }
    });

    await prisma.activityLog.create({
      data: {
        userId: req.user.id,
        action: 'RESET_PASSWORD',
        details: `Mereset password user: ${user.name}`
      }
    }).catch(() => {});

    res.json({
      success: true,
      message: `Password berhasil direset ke '${defaultPassword}'`
    });
  } catch (err) {
    console.error('Error resetting password:', err);
    res.status(500).json({ success: false, message: 'Gagal mereset password: ' + err.message });
  }
});

// DELETE user (Admin only)
router.delete('/:id', authRequired, roleRequired('ADMIN'), async (req, res) => {
  try {
    const id = parseInt(req.params.id);
    if (id === req.user.id) {
      return res.status(400).json({ success: false, message: 'Tidak dapat menghapus akun Anda sendiri' });
    }

    const user = await prisma.user.delete({
      where: { id }
    });

    await prisma.activityLog.create({
      data: {
        userId: req.user.id,
        action: 'DELETE_USER',
        details: `Menghapus akun user: ${user.name}`
      }
    }).catch(() => {});

    res.json({
      success: true,
      message: 'Pengguna berhasil dihapus',
      data: { id }
    });
  } catch (err) {
    console.error('Error deleting user:', err);
    res.status(500).json({ success: false, message: 'Gagal menghapus pengguna: ' + err.message });
  }
});

export default router;
