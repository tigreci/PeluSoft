-- V1__init_schema.sql: esquema inicial PeluSoft

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS salon (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  code TEXT NOT NULL UNIQUE,
  name TEXT,
  address TEXT,
  phone TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS roles (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL UNIQUE,
  description TEXT
);

CREATE TABLE IF NOT EXISTS users (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  username TEXT NOT NULL UNIQUE,
  password_hash TEXT,
  role_id INTEGER,
  salon_id INTEGER,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(role_id) REFERENCES roles(id),
  FOREIGN KEY(salon_id) REFERENCES salon(id)
);

CREATE TABLE IF NOT EXISTS clients (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  salon_id INTEGER NOT NULL,
  first_name TEXT,
  last_name TEXT,
  phone TEXT,
  email TEXT,
  notes TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(salon_id) REFERENCES salon(id)
);

CREATE TABLE IF NOT EXISTS employees (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  salon_id INTEGER NOT NULL,
  name TEXT,
  role TEXT,
  active INTEGER DEFAULT 1,
  FOREIGN KEY(salon_id) REFERENCES salon(id)
);

CREATE TABLE IF NOT EXISTS services (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  salon_id INTEGER NOT NULL,
  name TEXT,
  price REAL,
  duration_minutes INTEGER,
  FOREIGN KEY(salon_id) REFERENCES salon(id)
);

CREATE TABLE IF NOT EXISTS appointments (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  salon_id INTEGER NOT NULL,
  client_id INTEGER,
  employee_id INTEGER,
  service_id INTEGER,
  start_time TIMESTAMP,
  end_time TIMESTAMP,
  status TEXT,
  FOREIGN KEY(salon_id) REFERENCES salon(id),
  FOREIGN KEY(client_id) REFERENCES clients(id),
  FOREIGN KEY(employee_id) REFERENCES employees(id),
  FOREIGN KEY(service_id) REFERENCES services(id)
);

CREATE TABLE IF NOT EXISTS inventory (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  salon_id INTEGER NOT NULL,
  sku TEXT,
  name TEXT,
  quantity INTEGER DEFAULT 0,
  reorder_level INTEGER DEFAULT 0,
  cost REAL DEFAULT 0.0,
  FOREIGN KEY(salon_id) REFERENCES salon(id)
);

CREATE INDEX IF NOT EXISTS idx_clients_salon ON clients(salon_id);
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_appointments_start ON appointments(start_time);

