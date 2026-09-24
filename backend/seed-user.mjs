import { PrismaClient } from '@prisma/client';
import bcrypt from 'bcrypt';

const prisma = new PrismaClient();

async function main() {
  const passwordHash = await bcrypt.hash('user123', 10);
  const regularUser = await prisma.user.create({
    data: {
      name: 'Budi Santoso',
      email: 'budi@ticketing.com',
      password: passwordHash,
      role: 'USER',
      division: 'Instalasi Rawat Inap'
    }
  });
  console.log('User created: budi@ticketing.com / user123');
}

main().catch(console.error).finally(async () => { await prisma.$disconnect(); });
