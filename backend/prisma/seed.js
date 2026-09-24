import { PrismaClient } from '@prisma/client';
import bcrypt from 'bcrypt';

const prisma = new PrismaClient();

async function main() {
  console.log('Seeding hospital ticketing database with Single Source of Truth...');
  const passwordHash = await bcrypt.hash('password123', 10);

  // 1. Seed Departments
  const departmentsData = [
    { name: 'Instalasi Rawat Inap & Bangsal', code: 'IRNA', head: 'dr. Wahyu Hidayat, Sp.PD', totalStaff: 140 },
    { name: 'Instalasi Farmasi & Depo Obat', code: 'IFAR', head: 'apt. Kusuma Wardani, S.Si', totalStaff: 45 },
    { name: 'Gedung Bedah Sentral (OK) & ICU', code: 'GBS-ICU', head: 'dr. Hendra Setiawan, Sp.B', totalStaff: 60 },
    { name: 'Instalasi Rawat Jalan / Poliklinik', code: 'IRJA', head: 'dr. Maya Kartika, Sp.A', totalStaff: 85 },
    { name: 'Laboratorium & Bank Darah', code: 'LAB', head: 'dr. Sri Utami, Sp.PK', totalStaff: 30 },
    { name: 'Administrasi, Kasir & Rekam Medis', code: 'ADM-RM', head: 'Drs. Subagyo, MM', totalStaff: 50 },
    { name: 'Instalasi SIMRS & IT', code: 'SIMRS', head: 'dr. Irwan Prasetyo, M.Kes', totalStaff: 12 }
  ];

  for (const dept of departmentsData) {
    await prisma.department.upsert({
      where: { name: dept.name },
      update: dept,
      create: dept
    });
  }

  // 2. Seed Categories
  const categoriesData = [
    { name: 'SIMRS & Bridging BPJS / SATUSEHAT', code: 'SIMRS', defaultPriority: 'HIGH', slaHours: 4 },
    { name: 'Hardware / PC, UPS & Komputer Medis', code: 'HW-PC', defaultPriority: 'MEDIUM', slaHours: 24 },
    { name: 'Printer Thermal, Barcode & Scanner', code: 'PRINTER', defaultPriority: 'HIGH', slaHours: 24 },
    { name: 'Jaringan LAN, WiFi & VPN Dinkes', code: 'NET', defaultPriority: 'HIGH', slaHours: 12 },
    { name: 'Akun, Password SSO & Email Dinas', code: 'AUTH', defaultPriority: 'MEDIUM', slaHours: 48 },
    { name: 'CCTV Bangsal, Nurse Call & Telepon PABX', code: 'SEC-TEL', defaultPriority: 'LOW', slaHours: 72 }
  ];

  for (const cat of categoriesData) {
    await prisma.category.upsert({
      where: { name: cat.name },
      update: cat,
      create: cat
    });
  }

  // 3. Seed Settings (Hospital info & SLA)
  const defaultSettings = [
    {
      key: 'hospital_info',
      value: JSON.stringify({
        name: 'RS Condong Catur',
        code: 'RS-3578014',
        address: 'Depok, Sleman, D.I. Yogyakarta',
        hotlineExt: '104',
        whatsappOnCall: '0811-9292-104',
        serverHost: 'simrs.rs-soetomo.id',
        vclaimEndpoint: 'https://vclaim.bpjs-kesehatan.go.id/vclaim-rest/',
        satusehatStatus: 'CONNECTED (Interop 2.0)'
      })
    },
    {
      key: 'sla_matrix',
      value: JSON.stringify([
        { id: 1, priority: 'CRITICAL', label: 'Critical (SIMRS / ICU / UGD)', responseHours: 0.5, resolutionHours: 4, color: '#dc2626' },
        { id: 2, priority: 'HIGH', label: 'High (Farmasi / Kasir / Bridging)', responseHours: 2, resolutionHours: 24, color: '#ea580c' },
        { id: 3, priority: 'MEDIUM', label: 'Medium (Email / Bug Ringan)', responseHours: 4, resolutionHours: 48, color: '#2563eb' },
        { id: 4, priority: 'LOW', label: 'Low (Relokasi / Kabel / Permintaan)', responseHours: 8, resolutionHours: 72, color: '#16a34a' }
      ])
    }
  ];

  for (const s of defaultSettings) {
    await prisma.setting.upsert({
      where: { key: s.key },
      update: s,
      create: s
    });
  }

  // 4. Seed Users
  const admin = await prisma.user.upsert({
    where: { email: 'admin@ticketing.com' },
    update: { name: 'dr. Irwan Prasetyo, M.Kes', role: 'ADMIN', division: 'Instalasi SIMRS & IT' },
    create: {
      name: 'dr. Irwan Prasetyo, M.Kes',
      email: 'admin@ticketing.com',
      password: passwordHash,
      role: 'ADMIN',
      division: 'Instalasi SIMRS & IT'
    }
  });

  const tech1 = await prisma.user.upsert({
    where: { email: 'tech@ticketing.com' },
    update: { name: 'Ani Wijaya, S.Kom', role: 'TECHNICIAN', division: 'Infrastruktur & Jaringan' },
    create: {
      name: 'Ani Wijaya, S.Kom',
      email: 'tech@ticketing.com',
      password: passwordHash,
      role: 'TECHNICIAN',
      division: 'Infrastruktur & Jaringan'
    }
  });

  const tech2 = await prisma.user.upsert({
    where: { email: 'bagus.tech@ticketing.com' },
    update: { name: 'Bagus Santoso, S.ST', role: 'TECHNICIAN', division: 'SIMRS & Database' },
    create: {
      name: 'Bagus Santoso, S.ST',
      email: 'bagus.tech@ticketing.com',
      password: passwordHash,
      role: 'TECHNICIAN',
      division: 'SIMRS & Database'
    }
  });

  const tech3 = await prisma.user.upsert({
    where: { email: 'dian.tech@ticketing.com' },
    update: { name: 'Dian Anggraeni, A.Md', role: 'TECHNICIAN', division: 'Hardware & Elektromedis' },
    create: {
      name: 'Dian Anggraeni, A.Md',
      email: 'dian.tech@ticketing.com',
      password: passwordHash,
      role: 'TECHNICIAN',
      division: 'Hardware & Elektromedis'
    }
  });

  const user1 = await prisma.user.upsert({
    where: { email: 'user@ticketing.com' },
    update: { name: 'Ns. Siti Nurhaliza, S.Kep', role: 'USER', division: 'Instalasi Rawat Inap & Bangsal' },
    create: {
      name: 'Ns. Siti Nurhaliza, S.Kep',
      email: 'user@ticketing.com',
      password: passwordHash,
      role: 'USER',
      division: 'Instalasi Rawat Inap & Bangsal'
    }
  });

  const user2 = await prisma.user.upsert({
    where: { email: 'dr.hendra@ticketing.com' },
    update: { name: 'dr. Hendra Pratama, Sp.A', role: 'USER', division: 'Instalasi Rawat Jalan / Poliklinik' },
    create: {
      name: 'dr. Hendra Pratama, Sp.A',
      email: 'dr.hendra@ticketing.com',
      password: passwordHash,
      role: 'USER',
      division: 'Instalasi Rawat Jalan / Poliklinik'
    }
  });

  const user3 = await prisma.user.upsert({
    where: { email: 'apt.maya@ticketing.com' },
    update: { name: 'apt. Maya Dewi, S.Farm', role: 'USER', division: 'Instalasi Farmasi & Depo Obat' },
    create: {
      name: 'apt. Maya Dewi, S.Farm',
      email: 'apt.maya@ticketing.com',
      password: passwordHash,
      role: 'USER',
      division: 'Instalasi Farmasi & Depo Obat'
    }
  });

  const user4 = await prisma.user.upsert({
    where: { email: 'dewi.kasir@ticketing.com' },
    update: { name: 'Dewi Lestari, S.E.', role: 'USER', division: 'Administrasi, Kasir & Rekam Medis' },
    create: {
      name: 'Dewi Lestari, S.E.',
      email: 'dewi.kasir@ticketing.com',
      password: passwordHash,
      role: 'USER',
      division: 'Administrasi, Kasir & Rekam Medis'
    }
  });

  // 5. Seed Tickets
  const ticketData = [
    {
      code: 'TK-0001',
      title: '[ICU Bed 04] Patient Monitor Terputus dari Gateway Sentral',
      description: 'Bedside monitor Vital Signs B40 tidak mengirim data telemetri ke server sentral ICU. Dibutuhkan kalibrasi dan cek switch Ethernet port 4.',
      department: 'Gedung Bedah Sentral (OK) & ICU',
      priority: 'CRITICAL',
      status: 'OPEN',
      reporterId: user1.id,
      assigneeId: null,
      slaDue: new Date(Date.now() + 4 * 3600000)
    },
    {
      code: 'TK-0002',
      title: 'Printer Barcode Label Resep Macet di Depo Farmasi UGD',
      description: 'Printer Zebra ZD230 thermal mengalami paper jam dan motor sensor berkedip merah. Antrean penyiapan obat pasien darurat terhambat.',
      department: 'Instalasi Farmasi & Depo Obat',
      priority: 'HIGH',
      status: 'IN_PROGRESS',
      reporterId: user3.id,
      assigneeId: tech3.id,
      slaDue: new Date(Date.now() + 18 * 3600000)
    },
    {
      code: 'TK-0003',
      title: 'Koneksi Bridging BPJS V-Claim Timeout di Loket Pendaftaran',
      description: 'Gagal generate SEP (Surat Eligibilitas Peserta) untuk pasien BPJS rawat jalan. Error timeout saat sinkronisasi API BPJS Kesehatan.',
      department: 'Administrasi, Kasir & Rekam Medis',
      priority: 'HIGH',
      status: 'ASSIGNED',
      reporterId: user4.id,
      assigneeId: tech2.id,
      slaDue: new Date(Date.now() + 12 * 3600000)
    },
    {
      code: 'TK-0004',
      title: 'Modul Billing Pasien Error Saat Finalisasi Rawat Inap',
      description: 'Modul billing SIMRS muncul popup error Code 500 saat tombol cetak kuitansi rincian biaya ditekan.',
      department: 'Administrasi, Kasir & Rekam Medis',
      priority: 'MEDIUM',
      status: 'IN_PROGRESS',
      reporterId: user4.id,
      assigneeId: tech2.id,
      slaDue: new Date(Date.now() + 24 * 3600000)
    },
    {
      code: 'TK-0005',
      title: 'Akses WiFi SSID MedIT-Guest Terputus di Selasar Poliklinik',
      description: 'Access Point Ubiquiti di lantai 2 gedung poliklinik tidak memancarkan sinyal. Indikator lampu LED mati.',
      department: 'Instalasi Rawat Jalan / Poliklinik',
      priority: 'LOW',
      status: 'RESOLVED',
      reporterId: user2.id,
      assigneeId: tech1.id,
      slaDue: new Date(Date.now() - 5 * 3600000)
    },
    {
      code: 'TK-0006',
      title: 'Permintaan Reset Password Akun SIMRS Dokter Spesialis Bedah',
      description: 'Akun SIMRS dr. Hendra terkunci karena salah memasukkan password 3 kali berturut-turut.',
      department: 'Gedung Bedah Sentral (OK) & ICU',
      priority: 'MEDIUM',
      status: 'CLOSED',
      reporterId: user2.id,
      assigneeId: tech1.id,
      slaDue: new Date(Date.now() - 48 * 3600000)
    }
  ];

  for (const t of ticketData) {
    const created = await prisma.ticket.upsert({
      where: { code: t.code },
      update: t,
      create: t
    });

    // Add initial log comments
    const existingComment = await prisma.comment.findFirst({ where: { ticketId: created.id } });
    if (!existingComment) {
      await prisma.comment.create({
        data: {
          ticketId: created.id,
          authorId: admin.id,
          body: `Sistem MedIT mencatat tiket dengan prioritas ${t.priority} untuk unit ${t.department}.`
        }
      });
    }
  }

  // 6. Seed Activity Logs
  await prisma.activityLog.createMany({
    data: [
      { userId: admin.id, action: 'SYSTEM_INIT', details: 'Inisialisasi sistem ticketing MedIT & konfigurasi SLA.' },
      { userId: user1.id, action: 'CREATE_TICKET', details: 'Membuat tiket TK-0001 (Patient Monitor ICU Terputus).' },
      { userId: tech2.id, action: 'ASSIGN_TICKET', details: 'Menerima penugasan tiket TK-0003 (Bridging BPJS).' },
      { userId: tech1.id, action: 'RESOLVE_TICKET', details: 'Menyelesaikan tiket TK-0005 (Access Point Poliklinik).' }
    ]
  });

  // 7. Seed Notifications
  await prisma.notification.createMany({
    data: [
      { userId: admin.id, title: 'Tiket Baru Diterbitkan', message: 'Tiket TK-0001 dengan prioritas CRITICAL memerlukan perhatian.', isRead: false },
      { userId: tech3.id, title: 'Penugasan Baru', message: 'Anda ditugaskan pada tiket TK-0002 (Printer Farmasi).', isRead: false },
      { userId: user1.id, title: 'Tiket Diproses', message: 'Tiket TK-0001 sedang dalam antrean tim teknisi.', isRead: true }
    ]
  });

  console.log('Seeding completed successfully with 100% database relation structure!');
}

main()
  .catch((e) => {
    console.error('Seeding error:', e);
    process.exit(1);
  })
  .finally(async () => {
    await prisma.$disconnect();
  });
