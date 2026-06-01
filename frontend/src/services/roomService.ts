import api from './apiClient';
import { ApiResponse, Room, CreateRoomInput } from '../types';

export const roomService = {
  async listPublic(page = 0, size = 20): Promise<{ content: Room[]; totalElements: number }> {
    const res = await api.get<ApiResponse<{ content: Room[]; totalElements: number }>>(
      `/rooms?page=${page}&size=${size}`
    );
    return res.data.data;
  },

  async listMine(): Promise<Room[]> {
    const res = await api.get<ApiResponse<Room[]>>('/rooms/mine');
    return res.data.data;
  },

  async getRoom(roomId: string): Promise<Room> {
    const res = await api.get<ApiResponse<Room>>(`/rooms/${roomId}`);
    return res.data.data;
  },

  async createRoom(input: CreateRoomInput): Promise<Room> {
    const res = await api.post<ApiResponse<Room>>('/rooms', input);
    return res.data.data;
  },

  async updateRoom(roomId: string, input: Partial<CreateRoomInput>): Promise<Room> {
    const res = await api.put<ApiResponse<Room>>(`/rooms/${roomId}`, input);
    return res.data.data;
  },

  async deleteRoom(roomId: string): Promise<void> {
    await api.delete(`/rooms/${roomId}`);
  },

  async joinRoom(roomId: string): Promise<void> {
    await api.post(`/rooms/${roomId}/join`);
  },
};
