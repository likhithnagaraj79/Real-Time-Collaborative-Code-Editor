import api from './apiClient';
import { ApiResponse, RoomFile, CreateFileInput } from '../types';

export const fileService = {
  async listFiles(roomId: string): Promise<RoomFile[]> {
    const res = await api.get<ApiResponse<RoomFile[]>>(`/rooms/${roomId}/files`);
    return res.data.data;
  },

  async getFile(roomId: string, fileId: string): Promise<RoomFile> {
    const res = await api.get<ApiResponse<RoomFile>>(`/rooms/${roomId}/files/${fileId}`);
    return res.data.data;
  },

  async createFile(roomId: string, input: CreateFileInput): Promise<RoomFile> {
    const res = await api.post<ApiResponse<RoomFile>>(`/rooms/${roomId}/files`, input);
    return res.data.data;
  },

  async renameFile(roomId: string, fileId: string, input: Partial<CreateFileInput>): Promise<RoomFile> {
    const res = await api.patch<ApiResponse<RoomFile>>(`/rooms/${roomId}/files/${fileId}`, input);
    return res.data.data;
  },

  async deleteFile(roomId: string, fileId: string): Promise<void> {
    await api.delete(`/rooms/${roomId}/files/${fileId}`);
  },
};
