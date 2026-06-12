CREATE TABLE documents (
    id           UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    filename     NVARCHAR(255)  NOT NULL,
    content_type NVARCHAR(100),
    file_size    BIGINT,
    status       NVARCHAR(50)   NOT NULL DEFAULT 'PROCESSING',
    error_msg    NVARCHAR(MAX)  NULL,
    uploaded_at   DATETIMEOFFSET(6) NOT NULL DEFAULT SYSDATETIMEOFFSET()
);

CREATE TABLE chunks (
    id           UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    document_id  UNIQUEIDENTIFIER NOT NULL,
    chunk_index  INT              NOT NULL,
    content      NVARCHAR(MAX)    NOT NULL,
    chroma_id    NVARCHAR(100)    NOT NULL,
    CONSTRAINT fk_chunk_doc FOREIGN KEY (document_id)
        REFERENCES documents(id) ON DELETE CASCADE
);

CREATE INDEX idx_chunks_doc_id ON chunks(document_id);
