-- SRR-37 / NFR-1: synthetic data for the load test, test environment only.
-- Runs after the application has started (Hibernate has created the tables and SeedData
-- has inserted ids 1-5 and 1-8). All rows are synthetic; nothing here is used in tests.
--
--   rooms 1001-1050      study rooms, one per k6 virtual user
--   users 10001-10999    students who send the load requests (one request per user, SR-21)
--   users 20001-20100    students who own the existing reservations
--   100 existing active reservations: rooms 1001-1050, tomorrow 08:00-10:00 and 10:00-12:00
--
-- "Tomorrow" is computed in Europe/Istanbul, like the application's clock.

INSERT INTO resource (id, name, type)
SELECT id, 'Load Test Room ' || id, 'STUDY_ROOM'
FROM generate_series(1001, 1050) AS id
ON CONFLICT (id) DO NOTHING;

INSERT INTO app_user (id, name, role)
SELECT id, 'Load Test Student ' || id, 'STUDENT'
FROM generate_series(10001, 10999) AS id
ON CONFLICT (id) DO NOTHING;

INSERT INTO app_user (id, name, role)
SELECT id, 'Existing Reservation Owner ' || id, 'STUDENT'
FROM generate_series(20001, 20100) AS id
ON CONFLICT (id) DO NOTHING;

INSERT INTO reservation (resource_id, owner_id, start_time, end_time, status)
SELECT 1001 + (n % 50),
       20001 + n,
       (date_trunc('day', now() AT TIME ZONE 'Europe/Istanbul') + interval '1 day'
            + interval '8 hours' + (n / 50) * interval '2 hours'),
       (date_trunc('day', now() AT TIME ZONE 'Europe/Istanbul') + interval '1 day'
            + interval '10 hours' + (n / 50) * interval '2 hours'),
       'ACTIVE'
FROM generate_series(0, 99) AS n;

SELECT count(*) AS active_reservations FROM reservation WHERE status = 'ACTIVE';
