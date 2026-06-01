import api from './apiClient';
import { ApiResponse } from '../types';

export interface ExecutionResult {
  stdout: string;
  stderr: string;
  exitCode: number;
  executionTimeMs: number;
  timedOut: boolean;
  error?: string;
}

export interface ExecutionRequest {
  language: string;
  code: string;
}

export const executionService = {
  async execute(roomId: string, fileId: string, request: ExecutionRequest): Promise<ExecutionResult> {
    const res = await api.post<ApiResponse<ExecutionResult>>(
      `/rooms/${roomId}/files/${fileId}/execute`,
      request
    );
    return res.data.data;
  },

  async getSupportedLanguages(roomId: string, fileId: string): Promise<string[]> {
    const res = await api.get<ApiResponse<string[]>>(
      `/rooms/${roomId}/files/${fileId}/execute/languages`
    );
    return res.data.data;
  },
};
