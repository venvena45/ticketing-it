import { PrismaClient } from '@prisma/client';
const prisma = new PrismaClient({
  datasources: { db: { url: 'mysql://root@localhost:3306/mysql' } }
});
async function main() {
  await prisma.$executeRawUnsafe('DROP DATABASE IF EXISTS `ticketing`;');
  await prisma.$executeRawUnsafe('CREATE DATABASE `ticketing` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;');
  console.log('OK recreated');
}
main().catch(e => { console.error(e); process.exit(1); }).finally(async () => { await prisma.$disconnect(); });
