import React, { useEffect } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Provider } from 'react-redux';
import { store } from './store';
import { useAuth } from './hooks/useAuth';
import Navbar from './components/layout/Navbar';
import LoginPage from './components/auth/LoginPage';
import AuthCallback from './components/auth/AuthCallback';
import ProtectedRoute from './components/auth/ProtectedRoute';
import RoomList from './components/room/RoomList';
import RoomPage from './components/room/RoomPage';

function AppInner() {
  const { token, user, fetchMe } = useAuth();

  // Restore session on page refresh
  useEffect(() => {
    if (token && !user) {
      fetchMe();
    }
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  return (
    <div className="app">
      <Navbar />
      <main className="main-content">
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/auth/callback" element={<AuthCallback />} />
          <Route
            path="/rooms"
            element={<ProtectedRoute><RoomList /></ProtectedRoute>}
          />
          <Route
            path="/rooms/:roomId"
            element={<ProtectedRoute><RoomPage /></ProtectedRoute>}
          />
          <Route path="/" element={<Navigate to="/rooms" replace />} />
          <Route path="*" element={<Navigate to="/rooms" replace />} />
        </Routes>
      </main>
    </div>
  );
}

export default function App() {
  return (
    <Provider store={store}>
      <BrowserRouter>
        <AppInner />
      </BrowserRouter>
    </Provider>
  );
}
