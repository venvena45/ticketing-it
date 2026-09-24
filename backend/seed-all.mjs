import { PrismaClient } from '@prisma/client';
import bcrypt from 'bcrypt';

const prisma = new PrismaClient();

async function main() {
  console.log('Seeding initial data...');

  // Reset all data first
  await prisma.attachment.deleteMany();
  await prisma.comment.deleteMany();
  await prisma.ticket.deleteMany();
  await prisma.user.deleteMany();

  // Create Super Admin User
  const passwordHash = await bcrypt.hash('admin123', 10);
  const superAdmin = await prisma.user.create({
    data: {
      name: 'Super Admin',
      email: 'superadmin@ticketing.com',
      password: passwordHash,
      role: 'ADMIN',
      division: 'System Administration'
    }
  });
  console.log('User created:', superAdmin.email);

  // Create Sample Ticket
  const ticket = await prisma.ticket.create({
    data: {
      code: 'TK-0001',
      title: 'Layanan Sistem SIMRS Tidak Dapat Diakses',
      description: 'Layanan SIMRS mengalami kendala koneksi timeout pada modul pendaftaran.',
      department: 'Instalasi SIMRS & IT',
      priority: 'HIGH',
      status: 'OPEN',
      reporterId: superAdmin.id,
      assigneeId: superAdmin.id,
      slaDue: new Date(Date.now() + 24 * 3600000)
    }
  });
  console.log('Ticket created:', ticket.code);

  // Create Sample Comment
  const comment = await prisma.comment.create({
    data: {
      body: 'Tiket berhasil ditambahkan ke sistem dan sedang ditangani oleh Super Admin.',
      ticketId: ticket.id,
      authorId: superAdmin.id
    }
  });
  console.log('Comment created ID:', comment.id);

  // Create Sample Attachment
  const attachment = await prisma.attachment.create({
    data: {
      filename: 'error-log.txt',
      path: '/uploads/error-log.txt',
      mimeType: 'text/plain',
      ticketId: ticket.id
    }
  });
  console.log('Attachment created ID:', attachment.id);

  console.log('Seeding complete!');
}

main()
  .catch((e) => {
    console.error('Seeding error:', e);
    process.exit(1);
  })
  .finally(async () => {
    await prisma.$disconnect();
  });
