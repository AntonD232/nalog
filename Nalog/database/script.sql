CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    middle_name VARCHAR(50),
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'INSPECTOR', 'CALCULATOR'))
);

CREATE TABLE taxpayers (
    id SERIAL PRIMARY KEY,
    inn VARCHAR(12) NOT NULL UNIQUE,
    last_name VARCHAR(50) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    middle_name VARCHAR(50),
    birth_date DATE NOT NULL
);

CREATE TABLE tax_types (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    rate NUMERIC(10, 4) NOT NULL CHECK (rate >= 0),
    description VARCHAR(250)
);

CREATE TABLE object_types (
    id SERIAL PRIMARY KEY,
    tax_type_id INTEGER NOT NULL REFERENCES tax_types(id),
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(250)
);

CREATE TABLE objects (
    id SERIAL PRIMARY KEY,
    inspector_id INTEGER NOT NULL REFERENCES users(id),
    taxpayer_id INTEGER NOT NULL REFERENCES taxpayers(id),
    type INTEGER NOT NULL REFERENCES object_types(id),
    cadastral_number VARCHAR(50),
    registration_number VARCHAR(50),
    tax_base NUMERIC(15, 2) NOT NULL CHECK (tax_base >= 0),
    registration_date DATE NOT NULL,
    CHECK (cadastral_number IS NOT NULL OR registration_number IS NOT NULL)
);

CREATE TABLE tax_rates (
    id SERIAL PRIMARY KEY,
    tax_type_id INTEGER NOT NULL REFERENCES tax_types(id),
    year INTEGER NOT NULL CHECK (year >= 1900),
    rate NUMERIC(10, 4) NOT NULL CHECK (rate >= 0),
    UNIQUE (tax_type_id, year)
);

CREATE TABLE charges (
    id SERIAL PRIMARY KEY,
    calculator_id INTEGER NOT NULL REFERENCES users(id),
    object_id INTEGER NOT NULL REFERENCES objects(id),
    tax_type_id INTEGER NOT NULL REFERENCES tax_types(id),
    year INTEGER NOT NULL CHECK (year >= 1900),
    amount NUMERIC(15, 2) NOT NULL CHECK (amount >= 0),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (object_id, tax_type_id, year)
);

CREATE TABLE benefit_types (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(250)
);

CREATE TABLE benefits (
    id SERIAL PRIMARY KEY,
    inspector_id INTEGER NOT NULL REFERENCES users(id),
    taxpayer_id INTEGER NOT NULL REFERENCES taxpayers(id),
    tax_type_id INTEGER NOT NULL REFERENCES tax_types(id),
    benefit_type_id INTEGER NOT NULL REFERENCES benefit_types(id),
    reduction_percent NUMERIC(5, 2) NOT NULL CHECK (reduction_percent BETWEEN 0 AND 100),
    start_date DATE NOT NULL,
    end_date DATE,
    CHECK (end_date IS NULL OR end_date >= start_date)
);

CREATE INDEX idx_objects_taxpayer_id ON objects(taxpayer_id);
CREATE INDEX idx_charges_year ON charges(year);
CREATE INDEX idx_benefits_taxpayer_tax_type ON benefits(taxpayer_id, tax_type_id);

INSERT INTO users (username, password, last_name, first_name, middle_name, role) VALUES ('admin', '$2a$10$hVHJX0oMT/5VXKtVaneeHucO1YmoHBnggNV0wwd0ob/qyyyneWI9W', 'Соколов', 'Андрей', 'Иванович', 'ADMIN');
INSERT INTO users (username, password, last_name, first_name, middle_name, role) VALUES ('inspector1', '$2a$10$L/O7gK/tLx51qyHmAJNVEeg8DifF38YK7xpFG0l0dnDjSlHU/DaQ2', 'Орлова', 'Анна', 'Петровна', 'INSPECTOR');
INSERT INTO users (username, password, last_name, first_name, middle_name, role) VALUES ('inspector2', '$2a$10$B5LHdzBsjOfQ8IKFrJLcBORABE9uqIrxnuQ2tVgbMF8R5jhDv4M5y', 'Морозов', 'Илья', 'Сергеевич', 'INSPECTOR');
INSERT INTO users (username, password, last_name, first_name, middle_name, role) VALUES ('calculator1', '$2a$10$bERg//uhb0sUC1hGUXWrSu9Nw1NU8.VN4aaQe.lRsYUyyBCqaGcE2', 'Лебедева', 'Ольга', 'Викторовна', 'CALCULATOR');
INSERT INTO users (username, password, last_name, first_name, middle_name, role) VALUES ('calculator2', '$2a$10$Jv01oCgSXw7p9xsHh4peKun7M95Es/uzPSM7Mx8BMVWXFCpI5Vw2O', 'Новиков', 'Максим', 'Олегович', 'CALCULATOR');

INSERT INTO taxpayers (inn, last_name, first_name, middle_name, birth_date) VALUES ('770100000001', 'Иванов', 'Александр', 'Сергеевич', '1985-04-12');
INSERT INTO taxpayers (inn, last_name, first_name, middle_name, birth_date) VALUES ('770100000002', 'Петрова', 'Елена', 'Викторовна', '1970-09-23');
INSERT INTO taxpayers (inn, last_name, first_name, middle_name, birth_date) VALUES ('770100000003', 'Смирнов', 'Дмитрий', 'Андреевич', '1992-06-15');
INSERT INTO taxpayers (inn, last_name, first_name, middle_name, birth_date) VALUES ('770100000004', 'Кузнецова', 'Мария', 'Олеговна', '1960-11-08');
INSERT INTO taxpayers (inn, last_name, first_name, middle_name, birth_date) VALUES ('770100000005', 'Волков', 'Павел', 'Игоревич', '1988-02-19');

INSERT INTO tax_types (name, rate, description) VALUES ('Налог на квартиру', 0.0010, 'Разновидность налога на имущество физических лиц');
INSERT INTO tax_types (name, rate, description) VALUES ('Налог на жилой дом', 0.0010, 'Разновидность налога на имущество физических лиц');
INSERT INTO tax_types (name, rate, description) VALUES ('Транспортный налог', 35.0000, 'Налоговая база в лошадиных силах, ставка в рублях за лошадиную силу');
INSERT INTO tax_types (name, rate, description) VALUES ('Земельный налог', 0.0030, 'Налог на земельные участки');
INSERT INTO tax_types (name, rate, description) VALUES ('Налог на гараж', 0.0010, 'Разновидность налога на имущество физических лиц');

INSERT INTO object_types (tax_type_id, name, description) VALUES (1, 'Квартира', 'Жилое помещение в многоквартирном доме');
INSERT INTO object_types (tax_type_id, name, description) VALUES (2, 'Жилой дом', 'Отдельное жилое здание');
INSERT INTO object_types (tax_type_id, name, description) VALUES (3, 'Легковой автомобиль', 'Транспортное средство для перевозки пассажиров');
INSERT INTO object_types (tax_type_id, name, description) VALUES (4, 'Земельный участок', 'Участок земли с установленными границами');
INSERT INTO object_types (tax_type_id, name, description) VALUES (5, 'Гараж', 'Помещение для хранения транспортного средства');

INSERT INTO objects (inspector_id, taxpayer_id, type, cadastral_number, registration_number, tax_base, registration_date) VALUES (2, 1, 1, '77:01:0004012:101', NULL, 5000000.00, '2020-05-10');
INSERT INTO objects (inspector_id, taxpayer_id, type, cadastral_number, registration_number, tax_base, registration_date) VALUES (3, 2, 2, '77:02:0004012:102', NULL, 8000000.00, '2018-07-14');
INSERT INTO objects (inspector_id, taxpayer_id, type, cadastral_number, registration_number, tax_base, registration_date) VALUES (2, 3, 3, NULL, 'А123ВС777', 150.00, '2022-03-20');
INSERT INTO objects (inspector_id, taxpayer_id, type, cadastral_number, registration_number, tax_base, registration_date) VALUES (3, 4, 4, '77:04:0004012:104', NULL, 1200000.00, '2015-09-01');
INSERT INTO objects (inspector_id, taxpayer_id, type, cadastral_number, registration_number, tax_base, registration_date) VALUES (2, 5, 5, '77:05:0004012:105', NULL, 600000.00, '2021-10-12');

INSERT INTO tax_rates (tax_type_id, year, rate) VALUES (1, 2025, 0.0010);
INSERT INTO tax_rates (tax_type_id, year, rate) VALUES (2, 2025, 0.0015);
INSERT INTO tax_rates (tax_type_id, year, rate) VALUES (3, 2025, 35.0000);
INSERT INTO tax_rates (tax_type_id, year, rate) VALUES (4, 2025, 0.0030);
INSERT INTO tax_rates (tax_type_id, year, rate) VALUES (5, 2025, 0.0010);

INSERT INTO benefit_types (name, description) VALUES ('Пенсионная', 'Учебная льгота для пенсионеров');
INSERT INTO benefit_types (name, description) VALUES ('Ветеранская', 'Учебная льгота для ветеранов');
INSERT INTO benefit_types (name, description) VALUES ('По инвалидности', 'Учебная льгота для лиц с инвалидностью');
INSERT INTO benefit_types (name, description) VALUES ('Для многодетных семей', 'Учебная льгота для многодетных семей');
INSERT INTO benefit_types (name, description) VALUES ('Социальная', 'Учебная льгота для отдельных категорий граждан');

INSERT INTO benefits (inspector_id, taxpayer_id, tax_type_id, benefit_type_id, reduction_percent, start_date, end_date) VALUES (2, 1, 1, 4, 50.00, '2024-01-01', NULL);
INSERT INTO benefits (inspector_id, taxpayer_id, tax_type_id, benefit_type_id, reduction_percent, start_date, end_date) VALUES (3, 2, 2, 3, 100.00, '2023-01-01', NULL);
INSERT INTO benefits (inspector_id, taxpayer_id, tax_type_id, benefit_type_id, reduction_percent, start_date, end_date) VALUES (2, 3, 3, 2, 25.00, '2025-01-01', '2025-12-31');
INSERT INTO benefits (inspector_id, taxpayer_id, tax_type_id, benefit_type_id, reduction_percent, start_date, end_date) VALUES (3, 4, 4, 1, 50.00, '2022-01-01', NULL);
INSERT INTO benefits (inspector_id, taxpayer_id, tax_type_id, benefit_type_id, reduction_percent, start_date, end_date) VALUES (2, 5, 5, 5, 20.00, '2024-01-01', '2024-12-31');

INSERT INTO charges (calculator_id, object_id, tax_type_id, year, amount, created_at) VALUES (4, 1, 1, 2025, 2500.00, '2026-01-15 10:00:00');
INSERT INTO charges (calculator_id, object_id, tax_type_id, year, amount, created_at) VALUES (5, 2, 2, 2025, 0.00, '2026-01-15 10:00:00');
INSERT INTO charges (calculator_id, object_id, tax_type_id, year, amount, created_at) VALUES (4, 3, 3, 2025, 3937.50, '2026-01-15 10:00:00');
INSERT INTO charges (calculator_id, object_id, tax_type_id, year, amount, created_at) VALUES (5, 4, 4, 2025, 1800.00, '2026-01-15 10:00:00');
INSERT INTO charges (calculator_id, object_id, tax_type_id, year, amount, created_at) VALUES (4, 5, 5, 2025, 600.00, '2026-01-15 10:00:00');
