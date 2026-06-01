import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Room } from '../../types';

interface Props {
  room: Room;
}

export default function RoomCard({ room }: Props) {
  const navigate = useNavigate();

  return (
    <div className="room-card" onClick={() => navigate(`/rooms/${room.id}`)}>
      <div className="room-card-header">
        <span className={`room-badge ${room.visibility.toLowerCase()}`}>{room.visibility}</span>
        <span className="room-lang">{room.defaultLanguage}</span>
      </div>
      <h3 className="room-card-name">{room.name}</h3>
      {room.description && <p className="room-card-desc">{room.description}</p>}
      <div className="room-card-footer">
        <span className="room-owner">
          {room.owner.avatarUrl && <img src={room.owner.avatarUrl} alt="" />}
          {room.owner.username}
        </span>
        <span className="room-members">👥 {room.memberCount}</span>
      </div>
    </div>
  );
}
