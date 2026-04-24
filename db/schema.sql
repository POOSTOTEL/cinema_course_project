-- ============================================
-- Cinema Management System Database Schema
-- ============================================
-- Схема БД точно соответствует JPA Entity классам
-- Система управления кинотеатром
-- СУБД: SQL Server
-- ============================================

-- Удаление существующих таблиц (если нужно пересоздать)
IF OBJECT_ID('tickets', 'U') IS NOT NULL DROP TABLE tickets;
IF OBJECT_ID('sessions', 'U') IS NOT NULL DROP TABLE sessions;
IF OBJECT_ID('movies', 'U') IS NOT NULL DROP TABLE movies;
IF OBJECT_ID('halls', 'U') IS NOT NULL DROP TABLE halls;
IF OBJECT_ID('users', 'U') IS NOT NULL DROP TABLE users;
GO

-- ============================================
-- Таблица: USERS (Пользователи системы)
-- ============================================
-- Роли: ADMIN (администратор), CASHIER (кассир), CLIENT (клиент)
CREATE TABLE users (
    id UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    username NVARCHAR(50) UNIQUE NOT NULL,
    password NVARCHAR(255) NOT NULL,
    role NVARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'CASHIER', 'CLIENT')),
    full_name NVARCHAR(100) NOT NULL,
    email NVARCHAR(100) NOT NULL,
    phone NVARCHAR(50),
    active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE()
);

CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_active ON users(active);
GO

-- ============================================
-- Таблица: MOVIES (Фильмы)
-- ============================================
CREATE TABLE movies (
    id UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    title NVARCHAR(255) NOT NULL,
    duration INT NOT NULL  -- Продолжительность в минутах
);

CREATE INDEX idx_movies_title ON movies(title);
GO

-- ============================================
-- Таблица: HALLS (Залы кинотеатра)
-- ============================================
CREATE TABLE halls (
    id UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    name NVARCHAR(100) NOT NULL,
    row_count INT NOT NULL,
    seats_per_row INT NOT NULL
);

CREATE INDEX idx_halls_name ON halls(name);
GO

-- ============================================
-- Таблица: SESSIONS (Сеансы)
-- ============================================
-- Связь: Session -> Movie (ManyToOne)
-- Связь: Session -> Hall (ManyToOne)
CREATE TABLE sessions (
    id UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    movie_id UNIQUEIDENTIFIER NOT NULL,
    hall_id UNIQUEIDENTIFIER NOT NULL,
    start_time DATETIME2 NOT NULL,
    ticket_price DECIMAL(10, 2) NOT NULL,
    
    CONSTRAINT fk_sessions_movie 
        FOREIGN KEY (movie_id) 
        REFERENCES movies(id) 
        ON DELETE CASCADE,
    
    CONSTRAINT fk_sessions_hall 
        FOREIGN KEY (hall_id) 
        REFERENCES halls(id) 
        ON DELETE CASCADE
);

CREATE INDEX idx_sessions_movie_id ON sessions(movie_id);
CREATE INDEX idx_sessions_hall_id ON sessions(hall_id);
CREATE INDEX idx_sessions_start_time ON sessions(start_time);
CREATE INDEX idx_sessions_hall_time ON sessions(hall_id, start_time);
GO

-- ============================================
-- Таблица: TICKETS (Билеты)
-- ============================================
-- Связь: Ticket -> Session (ManyToOne), Ticket -> User (ManyToOne, nullable)
-- Статусы: BOOKED (забронирован), PAID (оплачен), CANCELLED (отменен)
CREATE TABLE tickets (
    id UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    session_id UNIQUEIDENTIFIER NOT NULL,
    user_id UNIQUEIDENTIFIER NULL,
    client_name NVARCHAR(255) NOT NULL,
    client_phone NVARCHAR(50) NOT NULL,
    seat_row INT NOT NULL,
    seat_number INT NOT NULL,
    status NVARCHAR(20) NOT NULL DEFAULT 'BOOKED'
        CHECK (status IN ('BOOKED', 'PAID', 'CANCELLED')),
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),

    CONSTRAINT fk_tickets_session
        FOREIGN KEY (session_id)
        REFERENCES sessions(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_tickets_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT uq_tickets_seat
        UNIQUE (session_id, seat_row, seat_number)
);

CREATE INDEX idx_tickets_session_id ON tickets(session_id);
CREATE INDEX idx_tickets_status ON tickets(status);
CREATE INDEX idx_tickets_client_phone ON tickets(client_phone);
CREATE INDEX idx_tickets_seat ON tickets(session_id, seat_row, seat_number);
GO

-- ============================================
-- Триггеры для автоматического обновления updated_at
-- ============================================

-- Триггер для users
CREATE TRIGGER trg_users_updated_at
ON users
AFTER UPDATE
AS
BEGIN
    UPDATE users
    SET updated_at = GETDATE()
    FROM users u
    INNER JOIN inserted i ON u.id = i.id;
END;
GO

-- ============================================
-- Схема готова!
-- ============================================
-- Структура БД:
-- - 5 таблиц (users, movies, halls, sessions, tickets)
-- - Связи с каскадным удалением
-- - Индексы для оптимизации запросов
-- - Триггеры для автообновления timestamp
-- ============================================
