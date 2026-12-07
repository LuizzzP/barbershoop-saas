CREATE TABLE IF NOT EXISTS users (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    email         TEXT NOT NULL UNIQUE COLLATE NOCASE,
    name          TEXT NOT NULL,
    password_hash TEXT NOT NULL,
    type          TEXT NOT NULL CHECK (type IN ('CLIENT', 'PROFESSIONAL'))
);

CREATE TABLE IF NOT EXISTS shops (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    owner_id INTEGER NOT NULL REFERENCES users(id),
    name     TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS services (
    id      INTEGER PRIMARY KEY AUTOINCREMENT,
    shop_id INTEGER NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
    name    TEXT NOT NULL,
    minutes INTEGER NOT NULL CHECK (minutes > 0),
    price   REAL NOT NULL CHECK (price >= 0)
);

CREATE TABLE IF NOT EXISTS work_shifts (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    shop_id      INTEGER NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
    opening_time TEXT NOT NULL,
    closing_time TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS closed_days (
    shop_id     INTEGER NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
    day_of_week INTEGER NOT NULL CHECK (day_of_week BETWEEN 1 AND 7),
    PRIMARY KEY (shop_id, day_of_week)
);

CREATE TABLE IF NOT EXISTS appointments (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    shop_id    INTEGER NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
    client_id  INTEGER NOT NULL REFERENCES users(id),
    service_id INTEGER NOT NULL REFERENCES services(id),
    start_time TEXT NOT NULL,
    end_time   TEXT NOT NULL,
    status     TEXT NOT NULL CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED'))
);

CREATE INDEX IF NOT EXISTS idx_appointments_shop_start ON appointments (shop_id, start_time);
CREATE INDEX IF NOT EXISTS idx_appointments_client ON appointments (client_id);
