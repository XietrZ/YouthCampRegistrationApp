ALTER TABLE participants
    ADD COLUMN brought_rice INTEGER NOT NULL DEFAULT 0 CHECK (brought_rice IN (0, 1));
