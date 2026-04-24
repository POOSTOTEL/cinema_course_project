# Cinema Management System - Database Scripts

Эта папка содержит SQL скрипты для создания и наполнения базы данных системы управления кинотеатром.

## 📁 Файлы

### schema.sql
**Назначение:** Создание структуры базы данных
- Создает 5 таблиц: `users`, `movies`, `halls`, `sessions`, `tickets`
- Определяет связи между таблицами с каскадным удалением
- Создает индексы для оптимизации запросов
- Добавляет триггеры для автоматического обновления `updated_at`

**СУБД:** SQL Server

### data.sql
**Назначение:** Наполнение базы тестовыми данными
- 3 пользователя (admin создается автоматически приложением)
- 5 фильмов (Interstellar, Inception, Oppenheimer, Dune, Blade Runner 2049)
- 3 зала (Main Hall, Small Hall, VIP Hall)
- 6 сеансов
- 13 билетов (тестовые клиенты с английскими именами)

## 🚀 Использование

### Создание базы данных

```bash
# 1. Подключиться к SQL Server контейнеру
docker exec -it mssql-cinema /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P 'Strong!Passw0rd' -C

# 2. Создать базу данных
CREATE DATABASE cinema_db;
GO
USE cinema_db;
GO

# 3. Выполнить schema.sql
:r /путь/к/schema.sql

# 4. Выполнить data.sql
:r /путь/к/data.sql
```

### Или через файл

```bash
# Создать базу
docker exec mssql-cinema /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P 'Strong!Passw0rd' -C -Q "CREATE DATABASE cinema_db;"

# Применить схему
docker exec -i mssql-cinema /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P 'Strong!Passw0rd' -C -d cinema_db < db/schema.sql

# Загрузить данные
docker exec -i mssql-cinema /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P 'Strong!Passw0rd' -C -d cinema_db < db/data.sql
```

## 📊 Структура базы данных

```
users (Пользователи)
  ├── ADMIN (администратор)
  ├── MANAGER (менеджер)
  └── CASHIER (кассир)

movies (Фильмы)
  └── title, duration

halls (Залы)
  └── name, rows, seats_per_row, total_seats

sessions (Сеансы)
  ├── movie_id → movies (ManyToOne, CASCADE)
  ├── hall_id → halls (ManyToOne, CASCADE)
  └── start_time, end_time, ticket_price

tickets (Билеты)
  ├── session_id → sessions (ManyToOne, CASCADE)
  ├── client_name, client_phone
  ├── seat_row, seat_number
  └── status: BOOKED, PAID, CANCELLED
```

## 🔐 Тестовые учетные данные

| Логин    | Пароль        | Роль     |
|----------|---------------|----------|
| admin    | AdminPass!    | ADMIN    |
| manager  | ManagerPass!  | MANAGER  |
| cashier  | CashierPass!  | CASHIER  |

## ⚠️ Примечание

- Скрипты адаптированы для **SQL Server**
- Приложение использует **Hibernate** с `ddl-auto=update`, поэтому схема создается автоматически
- Эти скрипты полезны для **курсовой работы** и **демонстрации структуры БД**
- Администратор (`admin`) создается автоматически через `DataInitializer` в приложении

