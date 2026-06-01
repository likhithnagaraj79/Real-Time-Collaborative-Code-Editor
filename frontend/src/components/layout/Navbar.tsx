import React from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';
import { useAppSelector } from '../../store';

export default function Navbar() {
  const { user, logout }   = useAuth();
  const navigate           = useNavigate();

  return (
    <nav className="navbar">
      <div className="navbar-brand" onClick={() => navigate('/rooms')}>
        <span className="navbar-logo">{'</>'}</span>
        <span className="navbar-name">CollabCode</span>
      </div>

      <div className="navbar-right">
        {user && (
          <>
            <span className="navbar-username">{user.username}</span>
            {user.avatarUrl && (
              <img className="navbar-avatar" src={user.avatarUrl} alt={user.username} />
            )}
            <button className="btn btn-ghost btn-sm" onClick={logout}>Sign out</button>
          </>
        )}
      </div>
    </nav>
  );
}
