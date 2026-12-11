CREATE TABLE IF NOT EXISTS Evidence (
                                        evidence_id INTEGER PRIMARY KEY AUTOINCREMENT,
                                        file_name TEXT NOT NULL,
                                        description TEXT,
                                        file_path TEXT NOT NULL,
                                        original_hash TEXT NOT NULL,
                                        status TEXT NOT NULL,
                                        assigned_investigator TEXT
);