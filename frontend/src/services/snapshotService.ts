import api from './apiClient';
import { ApiResponse } from '../types';

export interface Snapshot {
  key: string;
  filename: string;
  sizeBytes: number;
  createdAt: string;
}

export const snapshotService = {
  async list(roomId: string, fileId: string): Promise<Snapshot[]> {
    const res = await api.get<ApiResponse<Snapshot[]>>(
      `/rooms/${roomId}/files/${fileId}/snapshots`
    );
    return res.data.data;
  },

  async take(roomId: string, fileId: string): Promise<Snapshot> {
    const res = await api.post<ApiResponse<Snapshot>>(
      `/rooms/${roomId}/files/${fileId}/snapshots`
    );
    return res.data.data;
  },

  async restore(roomId: string, fileId: string, objectKey: string): Promise<void> {
    await api.post(`/rooms/${roomId}/files/${fileId}/snapshots/${encodeURIComponent(objectKey)}/restore`);
  },

  async remove(roomId: string, fileId: string, objectKey: string): Promise<void> {
    await api.delete(`/rooms/${roomId}/files/${fileId}/snapshots/${encodeURIComponent(objectKey)}`);
  },
};
