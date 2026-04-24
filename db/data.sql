-- ============================================
-- Cinema Management System Test Data
-- ============================================
-- Test data for system demonstration
-- DBMS: SQL Server
-- ============================================

-- ============================================
-- 1. USERS (System users)
-- ============================================
-- Note: passwords are hashed using BCrypt
-- Original passwords for testing:
--   admin: AdminPass!
--   client: ClientPass!
--   cashier: CashierPass!

-- Administrator (created automatically via DataInitializer)
-- Credentials: admin / AdminPass!

-- Client (can browse afisha, book/cancel tickets, view personal stats)
INSERT INTO users (id, username, password, role, full_name, email, phone, active, created_at, updated_at) VALUES
(NEWID(), 'client', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhB2', 'CLIENT', 'Client', 'client@cinema.example.com', '+375291234568', 1, GETDATE(), GETDATE());

-- Cashier (can sell tickets, manage ticket statuses, view sessions)
INSERT INTO users (id, username, password, role, full_name, email, phone, active, created_at, updated_at) VALUES
(NEWID(), 'cashier', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhB2', 'CASHIER', 'Cashier', 'cashier@cinema.example.com', '+375291234569', 1, GETDATE(), GETDATE());

-- ============================================
-- 2. MOVIES (Movie repertoire)
-- ============================================
DECLARE @movie1 UNIQUEIDENTIFIER = NEWID();
DECLARE @movie2 UNIQUEIDENTIFIER = NEWID();
DECLARE @movie3 UNIQUEIDENTIFIER = NEWID();
DECLARE @movie4 UNIQUEIDENTIFIER = NEWID();
DECLARE @movie5 UNIQUEIDENTIFIER = NEWID();

INSERT INTO movies (id, title, duration) VALUES
(@movie1, 'Interstellar', 169),
(@movie2, 'Inception', 148),
(@movie3, 'Oppenheimer', 180),
(@movie4, 'Dune', 155),
(@movie5, 'Blade Runner 2049', 164);

-- ============================================
-- 3. HALLS (Cinema halls)
-- ============================================
DECLARE @hall1 UNIQUEIDENTIFIER = NEWID();
DECLARE @hall2 UNIQUEIDENTIFIER = NEWID();
DECLARE @hall3 UNIQUEIDENTIFIER = NEWID();

INSERT INTO halls (id, name, row_count, seats_per_row) VALUES
(@hall1, 'Main Hall', 15, 20),
(@hall2, 'Small Hall', 10, 15),
(@hall3, 'VIP Hall', 5, 10);

-- ============================================
-- 4. SESSIONS (Sessions for upcoming days)
-- ============================================
-- Today
DECLARE @session1 UNIQUEIDENTIFIER = NEWID();
DECLARE @session2 UNIQUEIDENTIFIER = NEWID();
DECLARE @session3 UNIQUEIDENTIFIER = NEWID();
DECLARE @session4 UNIQUEIDENTIFIER = NEWID();
DECLARE @session5 UNIQUEIDENTIFIER = NEWID();
DECLARE @session6 UNIQUEIDENTIFIER = NEWID();

DECLARE @today DATETIME2 = CAST(CAST(GETDATE() AS DATE) AS DATETIME2);

-- Sessions for today
INSERT INTO sessions (id, movie_id, hall_id, start_time, ticket_price) VALUES
(@session1, @movie1, @hall1, DATEADD(HOUR, 10, @today), 12.50),
(@session2, @movie2, @hall2, DATEADD(HOUR, 14, @today), 10.00),
(@session3, @movie3, @hall3, DATEADD(HOUR, 18, @today), 15.00);

-- Sessions for tomorrow
INSERT INTO sessions (id, movie_id, hall_id, start_time, ticket_price) VALUES
(@session4, @movie4, @hall1, DATEADD(HOUR, 12, DATEADD(DAY, 1, @today)), 11.00),
(@session5, @movie5, @hall2, DATEADD(HOUR, 16, DATEADD(DAY, 1, @today)), 10.50),
(@session6, @movie1, @hall3, DATEADD(HOUR, 20, DATEADD(DAY, 1, @today)), 14.00);

-- ============================================
-- 5. TICKETS (Test tickets)
-- ============================================
-- Tickets for first session (Interstellar, Main Hall, today 10:00)
INSERT INTO tickets (id, session_id, client_name, client_phone, seat_row, seat_number, status, created_at) VALUES
(NEWID(), @session1, 'John Smith', '+1234567890', 5, 10, 'BOOKED', GETDATE()),
(NEWID(), @session1, 'Mary Johnson', '+1234567891', 5, 11, 'PAID', GETDATE()),
(NEWID(), @session1, 'Peter Brown', '+1234567892', 6, 8, 'BOOKED', GETDATE()),
(NEWID(), @session1, 'Anna Davis', '+1234567893', 6, 9, 'PAID', GETDATE());

-- Tickets for second session (Inception, Small Hall, today 14:00)
INSERT INTO tickets (id, session_id, client_name, client_phone, seat_row, seat_number, status, created_at) VALUES
(NEWID(), @session2, 'David Wilson', '+1234567894', 3, 7, 'PAID', GETDATE()),
(NEWID(), @session2, 'Elena Martinez', '+1234567895', 3, 8, 'BOOKED', GETDATE()),
(NEWID(), @session2, 'Michael Anderson', '+1234567896', 4, 7, 'CANCELLED', GETDATE());

-- Tickets for third session (Oppenheimer, VIP Hall, today 18:00)
INSERT INTO tickets (id, session_id, client_name, client_phone, seat_row, seat_number, status, created_at) VALUES
(NEWID(), @session3, 'Alex Taylor', '+1234567897', 2, 5, 'PAID', GETDATE()),
(NEWID(), @session3, 'Olivia Garcia', '+1234567898', 2, 6, 'PAID', GETDATE());

-- Tickets for tomorrow's sessions
INSERT INTO tickets (id, session_id, client_name, client_phone, seat_row, seat_number, status, created_at) VALUES
(NEWID(), @session4, 'Igor Thompson', '+1234567899', 7, 10, 'BOOKED', GETDATE()),
(NEWID(), @session5, 'Natalie White', '+1234567900', 5, 8, 'BOOKED', GETDATE()),
(NEWID(), @session6, 'Victoria Lee', '+1234567901', 3, 5, 'PAID', GETDATE());

-- ============================================
-- Test data statistics
-- ============================================
-- Users: 3 (admin is created automatically)
-- Movies: 5
-- Halls: 3
-- Sessions: 6
-- Tickets: 13
-- ============================================

-- Verification queries
-- SELECT COUNT(*) FROM users;
-- SELECT COUNT(*) FROM movies;
-- SELECT COUNT(*) FROM halls;
-- SELECT COUNT(*) FROM sessions;
-- SELECT COUNT(*) FROM tickets;
--
-- SELECT m.title, h.name, s.start_time, COUNT(t.id) AS tickets_sold
-- FROM sessions s
-- JOIN movies m ON s.movie_id = m.id
-- JOIN halls h ON s.hall_id = h.id
-- LEFT JOIN tickets t ON s.id = t.session_id
-- GROUP BY m.title, h.name, s.start_time
-- ORDER BY s.start_time;
