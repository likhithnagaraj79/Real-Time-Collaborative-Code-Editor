import { createSlice, PayloadAction } from '@reduxjs/toolkit';
import { User, RemoteCursor } from '../types';

interface PresenceState {
  activeUsers: User[];
  cursors: Record<string, RemoteCursor>; // keyed by userId
}

const initialState: PresenceState = {
  activeUsers: [],
  cursors: {},
};

const presenceSlice = createSlice({
  name: 'presence',
  initialState,
  reducers: {
    setActiveUsers(state, action: PayloadAction<User[]>) {
      state.activeUsers = action.payload;
    },
    updateCursor(state, action: PayloadAction<RemoteCursor>) {
      state.cursors[action.payload.userId] = action.payload;
    },
    removeCursor(state, action: PayloadAction<string>) {
      delete state.cursors[action.payload];
    },
    clearPresence(state) {
      state.activeUsers = [];
      state.cursors = {};
    },
  },
});

export const { setActiveUsers, updateCursor, removeCursor, clearPresence } = presenceSlice.actions;
export default presenceSlice.reducer;
