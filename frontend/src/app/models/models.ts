export interface Document {
  id: string;
  filename: string;
  contentType: string;
  fileSize: number;
  status: 'PROCESSING' | 'READY' | 'FAILED';
  uploadedAt: string;
}

export interface ChatRequest {
  question: string;
}

export interface SourceRef {
  filename: string;
  chunkIndex: number;
  content: string;
}

export interface ChatResponse {
  answer: string;
  sources: SourceRef[];
}

export interface ChatMessage {
  role: 'user' | 'assistant';
  content: string;
  sources?: SourceRef[];
  timestamp: Date;
}
