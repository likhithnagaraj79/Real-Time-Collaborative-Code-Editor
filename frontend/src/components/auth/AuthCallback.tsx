import React, { useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';

export default function AuthCallback() {
  const [searchParams]       = useSearchParams();
  const { handleCallback }   = useAuth();
  const navigate             = useNavigate();

  useEffect(() => {
    const token = searchParams.get('token');
    if (!token) {
      navigate('/login', { replace: true });
      return;
    }
    handleCallback(token)
      .then(() => navigate('/rooms', { replace: true }))
      .catch(() => navigate('/login', { replace: true }));
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="spinner" />
        <p style={{ color: 'var(--text-secondary)', marginTop: 16 }}>Signing you in…</p>
      </div>
    </div>
  );
}
