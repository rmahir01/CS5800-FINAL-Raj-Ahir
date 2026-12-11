
CREATE TABLE IF NOT EXISTS AuditEvent (
          event_id TEXT PRIMARY KEY,
          evidence_id INTEGER NOT NULL,
          event_type TEXT NOT NULL,
          previous_investigator TEXT,
          new_investigator TEXT,
          timestamp TEXT NOT NULL
);
