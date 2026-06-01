import { useCallback } from 'react';
import { useAppDispatch, useAppSelector } from '../store';
import { setCredentials, setUser, setLoading, logout as logoutAction } from '../store/authSlice';
import { authService } from '../services/authService';

export function useAuth() {
  const dispatch  = useAppDispatch();
  const user      = useAppSelector(s => s.auth.user);
  const token     = useAppSelector(s => s.auth.token);
  const loading   = useAppSelector(s => s.auth.loading);

  const fetchMe = useCallback(async () => {
    if (!token) return;
    dispatch(setLoading(true));
    try {
      const me = await authService.getMe();
      dispatch(setUser(me));
    } catch {
      dispatch(logoutAction());
    } finally {
      dispatch(setLoading(false));
    }
  }, [dispatch, token]);

  const loginWithGitHub = useCallback(() => {
    window.location.href = authService.getGitHubLoginUrl();
  }, []);

  const handleCallback = useCallback(async (tokenFromUrl: string) => {
    dispatch(setLoading(true));
    try {
      // Store token first so apiClient can use it
      dispatch(setCredentials({ user: { id: '', username: '' }, token: tokenFromUrl }));
      const me = await authService.getMe();
      dispatch(setCredentials({ user: me, token: tokenFromUrl }));
    } finally {
      dispatch(setLoading(false));
    }
  }, [dispatch]);

  const logout = useCallback(async () => {
    try { await authService.logout(); } catch { /* ignore */ }
    dispatch(logoutAction());
  }, [dispatch]);

  return { user, token, loading, fetchMe, loginWithGitHub, handleCallback, logout };
}
