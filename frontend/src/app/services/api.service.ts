import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ChatRequest, ChatResponse, Document } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly base = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  uploadDocument(file: File): Observable<Document> {
    const fd = new FormData();
    fd.append('file', file);
    return this.http.post<Document>(`${this.base}/documents/upload`, fd);
  }

  getDocuments(): Observable<Document[]> {
    return this.http.get<Document[]>(`${this.base}/documents`);
  }

  deleteDocument(id: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/documents/${id}`);
  }

  chat(request: ChatRequest): Observable<ChatResponse> {
    return this.http.post<ChatResponse>(`${this.base}/chat/query`, request);
  }
}
