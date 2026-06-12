# Corporate Knowledge Base

A full-stack RAG (Retrieval-Augmented Generation) application for querying internal documents.
![Description](image/img.png)
## Stack

- **Frontend**: Angular 17 (standalone components)
- **Backend**: Spring Boot 3.2 (Java 17)
- **Database**: Microsoft SQL Server 2022
- **Vector Store**: ChromaDB
- **LLM / Embeddings**: Ollama (nomic-embed-text + llama3)

---

## Quick Start

### 1. Clone / extract the project

```bash
cd knowledge-base
```

### 2. Start all services

```bash
docker compose up -d
```

### 3. Create the SQL Server database

Wait ~30 seconds for MSSQL to be healthy, then run:

```bash
docker exec -it $(docker compose ps -q mssql) \
  /opt/mssql-tools/bin/sqlcmd \
  -S localhost -U sa -P "YourStrong@Passw0rd" \
  -Q "IF NOT EXISTS (SELECT name FROM sys.databases WHERE name='knowledgebase') CREATE DATABASE knowledgebase"
```

### 4. Pull Ollama models

```bash
# Pull the embedding model
docker exec $(docker compose ps -q ollama) ollama pull nomic-embed-text

# Pull the chat model (choose one)
docker exec $(docker compose ps -q ollama) ollama pull llama3
# or for a smaller/faster alternative:
docker exec $(docker compose ps -q ollama) ollama pull qwen2:7b
# for nomic embedding 
docker exec -it ollama ollama pull nomic-embed-text
docker exec -it ollama ollama list
# for chromaDB
docker run -d --name chromadb -p 8000:8000 chromadb/chroma****
```

> `llama3` is ~4.7 GB. `qwen2:7b` is ~4.4 GB.

### 5. Restart the backend (so it can connect to ChromaDB on startup)

```bash
docker compose restart backend
```

### 6. Open the app

Navigate to **http://localhost:4200**

---

## Usage

1. **Upload** — Click "Upload document" in the sidebar. Supported formats: PDF, DOCX, XLSX, TXT (max 50 MB).
2. **Chat** — Ask questions in the Chat tab. The system retrieves the top 5 relevant chunks and generates an answer using the local LLM.
3. **Documents** — View and delete indexed documents from the Documents tab.

---

## Configuration

All settings live in `backend/src/main/resources/application.yml` and can be overridden via Docker Compose environment variables:

| Variable | Default | Description |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:sqlserver://mssql:1433;...` | MSSQL connection string |
| `SPRING_DATASOURCE_USERNAME` | `sa` | DB username |
| `SPRING_DATASOURCE_PASSWORD` | `YourStrong@Passw0rd` | DB password |
| `OLLAMA_BASE_URL` | `http://ollama:11434` | Ollama endpoint |
| `CHROMA_BASE_URL` | `http://chromadb:8000` | ChromaDB endpoint |

To switch the chat model to Qwen, edit `application.yml`:

```yaml
ollama:
  chat-model: qwen2:7b
```

---

## API Reference

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/documents/upload` | Upload a file (multipart/form-data, field: `file`) |
| `GET` | `/api/documents` | List all documents |
| `DELETE` | `/api/documents/{id}` | Delete a document and its chunks |
| `POST` | `/api/chat/query` | `{ "question": "..." }` → `{ "answer": "...", "sources": [...] }` |

---

## Project Structure

```
knowledge-base/
├── backend/                  Spring Boot application
│   ├── src/main/java/com/corp/kb/
│   │   ├── controller/       REST controllers
│   │   ├── service/          Business logic + integrations
│   │   ├── model/            JPA entities
│   │   ├── repository/       Spring Data repositories
│   │   ├── dto/              Request/response DTOs
│   │   └── config/           Ollama, Chroma, CORS config
│   └── src/main/resources/
│       ├── application.yml
│       └── db/migration/     Flyway SQL migrations
├── frontend/                 Angular 17 application
│   └── src/app/
│       ├── components/       upload / chat / documents
│       ├── services/         API service
│       └── models/           TypeScript interfaces
├── docker-compose.yml
├── init-db.sql
└── README.md
```

---

## Troubleshooting

**Backend fails to start with "Cannot open database knowledgebase"**
→ Run step 3 above to create the database, then `docker compose restart backend`.

**ChromaDB collection error on startup**
→ The backend creates the collection on `@PostConstruct`. If ChromaDB wasn't ready, restart: `docker compose restart backend`.

**Ollama returns 404 for embeddings**
→ The model may not be pulled yet. Run step 4 above.

**Out of memory errors**
→ Increase Docker Desktop's memory limit to at least 8 GB in Settings → Resources.
---
## Chroma DB
**To create a collection in ChromaDB:**
```bash
curl -X POST "http://localhost:8000/api/v2/tenants/default_tenant/databases/default_database/collections" \
-H "Content-Type: application/json" \
-d '{
  "name": "knowledge_base",
  "embedding_function": {
    "model": "nomic-embed-text",
    "dimensions": 1024
  }
}'
```
**To view all collections in ChromaDB:**
```bash
curl -X GET "http://localhost:8000/api/v2/tenants/default_tenant/databases/default_database/collections"
```
**To view all documents in the `knowledgebase` collection:**
```bash
curl -X GET "http://localhost:8000/api/v2/tenants/default_tenant/databases/default_database/collections/knowledgebase/documents"
``` 
**To delete a document from the `knowledgebase` collection (replace `{document_id}`):**
```bash
curl -X DELETE "http://localhost:8000/api/v2/tenants/default_tenant/databases/default_database/collections/knowledgebase/documents/{document_id}"
``` 