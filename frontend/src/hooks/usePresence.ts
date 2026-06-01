import { useAppSelector } from '../store';

export function usePresence() {
  const activeUsers = useAppSelector(s => s.presence.activeUsers);
  const cursors     = useAppSelector(s => s.presence.cursors);
  const currentUser = useAppSelector(s => s.auth.user);

  const otherUsers = activeUsers.filter(u => u.id !== currentUser?.id);

  return { activeUsers, otherUsers, cursors };
}
