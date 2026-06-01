import { Client, StompSubscription } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

type MessageCallback = (body: unknown) => void;

class WebSocketService {
  private client: Client | null = null;
  private connected = false;

  connect(token: string): Promise<void> {
    return new Promise((resolve, reject) => {
      this.client = new Client({
        webSocketFactory: () => new (SockJS as unknown as new (url: string) => WebSocket)('/ws'),
        connectHeaders: { Authorization: `Bearer ${token}` },
        reconnectDelay: 5000,
        onConnect: () => {
          this.connected = true;
          resolve();
        },
        onStompError: frame => {
          reject(new Error(frame.headers['message'] ?? 'STOMP error'));
        },
        onDisconnect: () => {
          this.connected = false;
        },
      });
      this.client.activate();
    });
  }

  subscribe(destination: string, callback: MessageCallback): StompSubscription {
    if (!this.client || !this.connected) {
      throw new Error('WebSocket not connected');
    }
    return this.client.subscribe(destination, msg => {
      try {
        callback(JSON.parse(msg.body));
      } catch {
        callback(msg.body);
      }
    });
  }

  send(destination: string, body: unknown): void {
    if (!this.client || !this.connected) return;
    this.client.publish({
      destination,
      body: JSON.stringify(body),
    });
  }

  joinRoom(roomId: string): void {
    this.send(`/app/room/${roomId}/join`, {});
  }

  leaveRoom(roomId: string): void {
    this.send(`/app/room/${roomId}/leave`, {});
  }

  sendOperation(roomId: string, operation: unknown): void {
    this.send(`/app/room/${roomId}/operation`, operation);
  }

  sendCursor(roomId: string, cursor: unknown): void {
    this.send(`/app/room/${roomId}/cursor`, cursor);
  }

  disconnect(): void {
    this.client?.deactivate();
    this.connected = false;
  }

  isConnected(): boolean {
    return this.connected;
  }
}

export const wsService = new WebSocketService();
