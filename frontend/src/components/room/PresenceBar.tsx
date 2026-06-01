import React from 'react';
import { usePresence } from '../../hooks/usePresence';
import { getColorForUser } from '../../utils/cursorColors';

export default function PresenceBar() {
  const { otherUsers, activeUsers } = usePresence();
  const MAX_VISIBLE = 5;
  const visible     = otherUsers.slice(0, MAX_VISIBLE);
  const overflow    = otherUsers.length - MAX_VISIBLE;

  return (
    <div className="presence-bar" title={`${activeUsers.length} user(s) active`}>
      {visible.map(user => {
        const color = getColorForUser(user.id);
        return (
          <div
            key={user.id}
            className="presence-avatar"
            title={user.username}
            style={{ borderColor: color }}
          >
            {user.avatarUrl ? (
              <img src={user.avatarUrl} alt={user.username} />
            ) : (
              <span style={{ background: color }}>{user.username[0].toUpperCase()}</span>
            )}
          </div>
        );
      })}
      {overflow > 0 && (
        <div className="presence-avatar presence-overflow">+{overflow}</div>
      )}
      {activeUsers.length === 0 && (
        <span className="presence-solo">Only you</span>
      )}
    </div>
  );
}
