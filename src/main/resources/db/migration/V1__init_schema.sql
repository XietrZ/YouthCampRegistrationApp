CREATE TABLE participants (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    participant_id TEXT NOT NULL UNIQUE,
    full_name TEXT NOT NULL,
    age INTEGER NOT NULL CHECK (age > 0),
    sex TEXT NOT NULL CHECK (sex IN ('MALE', 'FEMALE')),
    contact_number TEXT NOT NULL,
    basketball INTEGER CHECK (basketball IN (0, 1) OR basketball IS NULL),
    volleyball INTEGER CHECK (volleyball IN (0, 1) OR volleyball IS NULL),
    chess INTEGER NOT NULL CHECK (chess IN (0, 1)),
    registration_date TEXT NOT NULL,
    created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    updated_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))
);

CREATE INDEX idx_participants_full_name ON participants (full_name);
CREATE INDEX idx_participants_sex ON participants (sex);
CREATE INDEX idx_participants_contact_number ON participants (contact_number);
CREATE INDEX idx_participants_registration_date ON participants (registration_date);

CREATE TABLE app_settings (
    setting_key TEXT PRIMARY KEY,
    setting_value TEXT NOT NULL
);

INSERT INTO app_settings (setting_key, setting_value) VALUES
    ('camp_name', 'Youth Camp Registration'),
    ('confirm_delete', 'true'),
    ('auto_backup_on_exit', 'true');
