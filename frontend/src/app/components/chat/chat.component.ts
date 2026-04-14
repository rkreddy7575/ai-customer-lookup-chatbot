import {
  Component,
  ElementRef,
  ViewChild,
  AfterViewChecked,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ChatService, ChatResponse, CustomerDto } from '../../services/chat.service';

export interface ChatMessage {
  role: 'user' | 'bot';
  content: string;
  customers?: CustomerDto[];
}

@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './chat.component.html',
  styleUrls: ['./chat.component.scss'],
})
export class ChatComponent implements AfterViewChecked {
  @ViewChild('scrollContainer') private scrollContainer!: ElementRef;

  messages: ChatMessage[] = [];
  userInput = '';
  loading = false;
  displayedColumns = ['customerId', 'name', 'email'];

  private sessionId: string | null = null;
  private shouldScroll = false;

  constructor(private chatService: ChatService) {
    this.sessionId = sessionStorage.getItem('chatSessionId');
  }

  ngAfterViewChecked(): void {
    if (this.shouldScroll) {
      this.scrollToBottom();
      this.shouldScroll = false;
    }
  }

  send(): void {
    const text = this.userInput.trim();
    if (!text || this.loading) return;

    this.messages.push({ role: 'user', content: text });
    this.userInput = '';
    this.loading = true;
    this.shouldScroll = true;

    this.chatService.sendMessage(text, this.sessionId).subscribe({
      next: (res: ChatResponse) => {
        this.sessionId = res.sessionId;
        sessionStorage.setItem('chatSessionId', res.sessionId);

        const botMsg: ChatMessage = { role: 'bot', content: res.response };
        if (res.customers && res.customers.length > 1) {
          botMsg.customers = res.customers;
        }
        this.messages.push(botMsg);
        this.loading = false;
        this.shouldScroll = true;
      },
      error: () => {
        this.messages.push({
          role: 'bot',
          content: 'Something went wrong. Please try again.',
        });
        this.loading = false;
        this.shouldScroll = true;
      },
    });
  }

  selectCustomer(customer: CustomerDto): void {
    this.userInput = `Show details for customer ${customer.customerId}`;
    this.send();
  }

  quickAction(text: string): void {
    this.userInput = text;
    this.send();
  }

  onKeydown(event: KeyboardEvent): void {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.send();
    }
  }

  private scrollToBottom(): void {
    try {
      this.scrollContainer.nativeElement.scrollTop =
        this.scrollContainer.nativeElement.scrollHeight;
    } catch (_) {}
  }
}
