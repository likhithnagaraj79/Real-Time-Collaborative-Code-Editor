import api from './apiClient';
import { ApiResponse, User } from '../types';

export const authService = {
  async getMe(): Promise<User> {
    const res = await api.get<ApiResponse<User>>('/auth/me');
    return res.data.data;
  },

  async refresh(): Promise<{ accessToken: string; user: User }> {
    const res = await api.post<ApiResponse<{ accessToken: string; user: User }>>('/auth/refresh');
    return res.data.data;
  },

  async logout(): Promise<void> {
    await api.post('/auth/logout');
  },

  getGitHubLoginUrl(): string {
    return '/api/oauth2/authorization/github';
  },
};
