import { PrismaClient } from '@prisma/client';
import bcrypt from 'bcrypt';
const prisma = new PrismaClient();
async function main() {
  const passwordHash = await bcrypt.hash('admin123', 10);
  await prisma.user.create({
    data: {
      name: 'Super Admin',
      email: 'superadmin@ticketing.com',
      password: passwordHash,
      role: 'ADMIN',
      division: 'System Administration'
    }
  });
  console.log('Super Admin created: superadmin@ticketing.com / admin123');
}
main().catch(console.error).finally(async () => { await prisma.$disconnect(); });
