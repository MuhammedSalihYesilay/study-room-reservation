// SRR-37 / NFR-1: 50 simulated users send create-reservation requests at the same time.
// Pass criterion: the 95th percentile of the create-reservation response time is below
// 2 seconds (requirements table, NFR-1). Run by .github/workflows/load-test.yml against the
// test environment after load-test/seed-load-data.sql (rooms 1001-1050, users 10001-10999).
//
// Every request uses its own user (one active reservation per user, SR-21) and every
// virtual user books its own room, so requests do not reject each other and each one
// goes through the full booking flow (all checks, the booking lock and the insert).
import http from 'k6/http';
import { check } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const VUS = 50;
const ITERATIONS_PER_VU = 10; // 08:00-18:00 in 2-hour slots on two days
const SLOTS_PER_DAY = 5;

export const options = {
  scenarios: {
    nfr1: {
      executor: 'per-vu-iterations',
      vus: VUS,
      iterations: ITERATIONS_PER_VU,
      maxDuration: '5m',
    },
  },
  thresholds: {
    'http_req_duration{name:create-reservation}': ['p(95)<2000'],
    checks: ['rate==1.0'],
  },
};

// Türkiye is UTC+3 all year; the application checks times in Europe/Istanbul.
const ISTANBUL_OFFSET_MS = 3 * 3600000;

// The day after tomorrow and the day after that (Istanbul dates), so every start is inside
// the 7-day window and never overlaps the existing reservations, which are tomorrow.
function slotStart(iteration) {
  const istanbulNow = Date.now() + ISTANBUL_OFFSET_MS;
  const day = new Date(istanbulNow + (2 + Math.floor(iteration / SLOTS_PER_DAY)) * 86400000);
  const date = day.toISOString().slice(0, 10);
  const hour = 8 + 2 * (iteration % SLOTS_PER_DAY);
  return { date, hour };
}

function at(date, hour) {
  return `${date}T${String(hour).padStart(2, '0')}:00:00`;
}

export default function () {
  const vu = __VU; // 1..50
  const iteration = __ITER; // 0..9
  const { date, hour } = slotStart(iteration);
  const body = JSON.stringify({
    resourceId: 1000 + vu,
    ownerId: 10000 + (vu - 1) * ITERATIONS_PER_VU + iteration + 1,
    start: at(date, hour),
    end: at(date, hour + 2),
  });

  const response = http.post(`${BASE_URL}/api/reservations`, body, {
    headers: { 'Content-Type': 'application/json' },
    tags: { name: 'create-reservation' },
  });

  check(response, { 'reservation created (201)': (r) => r.status === 201 });
}
