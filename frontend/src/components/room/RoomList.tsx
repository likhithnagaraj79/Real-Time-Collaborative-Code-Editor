import React, { useEffect, useState, useCallback } from 'react';
import { useAppDispatch, useAppSelector } from '../../store';
import { setRooms, setLoading } from '../../store/roomSlice';
import { roomService } from '../../services/roomService';
import { CreateRoomInput, Room } from '../../types';
import RoomCard from './RoomCard';
import CreateRoomModal from './CreateRoomModal';
import { useNavigate } from 'react-router-dom';

export default function RoomList() {
  const dispatch = useAppDispatch();
  const navigate = useNavigate();
  const rooms    = useAppSelector(s => s.room.rooms);
  const loading  = useAppSelector(s => s.room.loading);
  const [showModal, setShowModal] = useState(false);
  const [creating, setCreating]   = useState(false);
  const [tab, setTab]             = useState<'mine' | 'public'>('mine');

  const load = useCallback(async () => {
    dispatch(setLoading(true));
    try {
      const data = tab === 'mine'
        ? await roomService.listMine()
        : (await roomService.listPublic()).content;
      dispatch(setRooms(data));
    } finally {
      dispatch(setLoading(false));
    }
  }, [dispatch, tab]);

  useEffect(() => { load(); }, [load]);

  const handleCreate = async (input: CreateRoomInput) => {
    setCreating(true);
    try {
      const room = await roomService.createRoom(input);
      setShowModal(false);
      navigate(`/rooms/${room.id}`);
    } finally {
      setCreating(false);
    }
  };

  return (
    <div className="room-list-page">
      <div className="room-list-header">
        <div className="room-list-tabs">
          <button className={`tab ${tab === 'mine' ? 'active' : ''}`} onClick={() => setTab('mine')}>My Rooms</button>
          <button className={`tab ${tab === 'public' ? 'active' : ''}`} onClick={() => setTab('public')}>Public</button>
        </div>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>+ New Room</button>
      </div>

      {loading ? (
        <div className="centered"><div className="spinner" /></div>
      ) : rooms.length === 0 ? (
        <div className="empty-state">
          <p>{tab === 'mine' ? "You haven't joined any rooms yet." : 'No public rooms available.'}</p>
          {tab === 'mine' && (
            <button className="btn btn-primary" onClick={() => setShowModal(true)}>Create your first room</button>
          )}
        </div>
      ) : (
        <div className="room-grid">
          {rooms.map((room: Room) => <RoomCard key={room.id} room={room} />)}
        </div>
      )}

      {showModal && (
        <CreateRoomModal
          onClose={() => setShowModal(false)}
          onCreate={handleCreate}
          loading={creating}
        />
      )}
    </div>
  );
}
