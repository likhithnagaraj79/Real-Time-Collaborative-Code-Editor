// ─── Domain models ────────────────────────────────────────────────────────────

export interface User {
  id: string;
  username: string;
  name?: string;
  email?: string;
  avatarUrl?: string;
}

export type RoomVisibility = 'PUBLIC' | 'PRIVATE';
export type MemberRole     = 'OWNER' | 'EDITOR' | 'VIEWER';

export interface Room {
  id: string;
  name: string;
  description?: string;
  visibility: RoomVisibility;
  defaultLanguage: string;
  owner: User;
  currentUserRole?: MemberRole;
  files?: RoomFile[];
  memberCount: number;
  createdAt: string;
}

export interface RoomFile {
  id: string;
  name: string;
  language: string;
  content: string;
  revision: number;
  roomId: string;
  updatedAt: string;
}

// ─── OT types ─────────────────────────────────────────────────────────────────

export type OTOperationType = 'INSERT' | 'DELETE';

export interface OTOperation {
  fileId: string;
  type: OTOperationType;
  position: number;
  content?: string;   // INSERT only
  length?: number;    // DELETE only
  revision: number;
  clientId: string;
  noop?: boolean;
}

// ─── WebSocket messages ────────────────────────────────────────────────────────

export interface OperationMessage {
  fileId: string;
  type: OTOperationType;
  position: number;
  content?: string;
  length?: number;
  revision: number;
  clientId: string;
  userId?: string;
  username?: string;
  serverRevision?: number;
}

export interface CursorMessage {
  fileId: string;
  line: number;
  column: number;
  userId: string;
  username: string;
  avatarUrl?: string;
  color?: string;
}

export type PresenceEventType = 'JOIN' | 'LEAVE';

export interface PresenceMessage {
  type: PresenceEventType;
  userId: string;
  username: string;
  avatarUrl?: string;
  roomId: string;
  activeUsers: User[];
}

// ─── API wrapper ──────────────────────────────────────────────────────────────

export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data: T;
}

// ─── Form inputs ──────────────────────────────────────────────────────────────

export interface CreateRoomInput {
  name: string;
  description?: string;
  visibility: RoomVisibility;
  defaultLanguage: string;
}

export interface CreateFileInput {
  name: string;
  language: string;
}

// ─── Editor UI state ──────────────────────────────────────────────────────────

export interface RemoteCursor {
  userId: string;
  username: string;
  color: string;
  line: number;
  column: number;
}
