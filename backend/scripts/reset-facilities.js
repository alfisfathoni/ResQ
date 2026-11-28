'use strict';

function safetyGuard(argv = process.argv.slice(2), env = process.env) {
  if (env.NODE_ENV === 'production') return 'Refusing to reset facilities when NODE_ENV=production.';
  if (!argv.includes('--confirm')) return 'Refusing to reset facilities without --confirm.';
  if (argv.some((arg) => arg !== '--confirm')) return 'Only the --confirm flag is accepted.';
  return null;
}

async function resetFacilities() {
  let prisma;
  try {
    prisma = require('../src/config/prisma');
    const before = await prisma.facility.count();
    process.stdout.write(`Facility rows to delete: ${before}\n`);
    const result = await prisma.facility.deleteMany();
    process.stdout.write(`Facility rows deleted: ${result.count}\n`);
  } catch (_error) {
    process.stderr.write('Facility reset failed; database details were not printed.\n');
    process.exitCode = 1;
  } finally {
    if (prisma) {
      try { await prisma.$disconnect(); }
      catch (_error) {
        process.stderr.write('Facility reset could not close the database connection cleanly.\n');
        process.exitCode = 1;
      }
    }
  }
}

async function main() {
  // Load NODE_ENV and the connection string before checking safety; no Prisma
  // client is imported and no database is contacted unless both guards pass.
  require('dotenv').config({ quiet: true });
  const refusal = safetyGuard();
  if (refusal) {
    process.stderr.write(`${refusal}\n`);
    process.exitCode = 1;
    return;
  }
  await resetFacilities();
}

if (require.main === module) main().catch(() => {
  process.stderr.write('Facility reset failed before completing; database details were not printed.\n');
  process.exitCode = 1;
});
module.exports = { safetyGuard };
