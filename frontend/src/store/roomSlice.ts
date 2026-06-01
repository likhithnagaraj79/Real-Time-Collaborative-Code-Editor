import { createSlice, PayloadAction } from '@reduxjs/toolkit';
import { Room, RoomFile } from '../types';

interface RoomState {
  rooms: Room[];
  currentRoom: Room | null;
  activeFile: RoomFile | null;
  loading: boolean;
  error: string | null;
}

const initialState: RoomState = {
  rooms: [],
  currentRoom: null,
  activeFile: null,
  loading: false,
  error: null,
};

const roomSlice = createSlice({
  name: 'room',
  initialState,
  reducers: {
    setRooms(state, action: PayloadAction<Room[]>) {
      state.rooms = action.payload;
    },
    setCurrentRoom(state, action: PayloadAction<Room | null>) {
      state.currentRoom = action.payload;
      if (action.payload?.files?.length) {
        state.activeFile = action.payload.files[0];
      }
    },
    setActiveFile(state, action: PayloadAction<RoomFile>) {
      state.activeFile = action.payload;
    },
    addFile(state, action: PayloadAction<RoomFile>) {
      state.currentRoom?.files?.push(action.payload);
    },
    removeFile(state, action: PayloadAction<string>) {
      if (state.currentRoom?.files) {
        state.currentRoom.files = state.currentRoom.files.filter(f => f.id !== action.payload);
      }
      if (state.activeFile?.id === action.payload) {
        state.activeFile = state.currentRoom?.files?.[0] ?? null;
      }
    },
    updateFileRevision(state, action: PayloadAction<{ fileId: string; revision: number }>) {
      const file = state.currentRoom?.files?.find(f => f.id === action.payload.fileId);
      if (file) file.revision = action.payload.revision;
      if (state.activeFile?.id === action.payload.fileId) {
        state.activeFile.revision = action.payload.revision;
      }
    },
    setLoading(state, action: PayloadAction<boolean>) {
      state.loading = action.payload;
    },
    setError(state, action: PayloadAction<string | null>) {
      state.error = action.payload;
    },
  },
});

export const {
  setRooms, setCurrentRoom, setActiveFile, addFile,
  removeFile, updateFileRevision, setLoading, setError,
} = roomSlice.actions;
export default roomSlice.reducer;
