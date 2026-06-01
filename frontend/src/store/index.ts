import { configureStore } from '@reduxjs/toolkit';
import { TypedUseSelectorHook, useDispatch, useSelector } from 'react-redux';
import authReducer    from './authSlice';
import roomReducer    from './roomSlice';
import presenceReducer from './presenceSlice';

export const store = configureStore({
  reducer: {
    auth:     authReducer,
    room:     roomReducer,
    presence: presenceReducer,
  },
});

export type RootState   = ReturnType<typeof store.getState>;
export type AppDispatch = typeof store.dispatch;

export const useAppDispatch: () => AppDispatch       = useDispatch;
export const useAppSelector: TypedUseSelectorHook<RootState> = useSelector;
