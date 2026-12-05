-- Apply once to an existing database before running the updated application.
-- A fresh reset already creates this column from database/schema.sql.
ALTER TABLE claim_documents
    ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;
