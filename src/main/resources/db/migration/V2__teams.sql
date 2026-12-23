CREATE TABLE teams (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    team_number INTEGER NOT NULL UNIQUE,
    name TEXT NOT NULL
);

INSERT INTO teams (team_number, name) VALUES
    (1, 'Team 1'),
    (2, 'Team 2'),
    (3, 'Team 3'),
    (4, 'Team 4'),
    (5, 'Team 5'),
    (6, 'Team 6'),
    (7, 'Team 7'),
    (8, 'Team 8'),
    (9, 'Team 9'),
    (10, 'Team 10'),
    (11, 'Team 11'),
    (12, 'Team 12');

ALTER TABLE participants ADD COLUMN team_id INTEGER REFERENCES teams(id);

CREATE INDEX idx_participants_team_id ON participants (team_id);
