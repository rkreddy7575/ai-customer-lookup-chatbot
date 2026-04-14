import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CustomerDto {
  customerId: number;
  name: string;
  email: string;
  phone: string;
  address: string;
}

export interface ChatRequest {
  message: string;
  sessionId: string | null;
}

export interface ChatResponse {
  response: string;
  sessionId: string;
  customers: CustomerDto[];
}

@Injectable({ providedIn: 'root' })
export class ChatService {
  private readonly apiUrl = '/api/chat';

  constructor(private http: HttpClient) {}

  sendMessage(message: string, sessionId: string | null): Observable<ChatResponse> {
    const request: ChatRequest = { message, sessionId };
    return this.http.post<ChatResponse>(this.apiUrl, request);
  }
}
