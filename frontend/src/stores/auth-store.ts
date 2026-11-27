import { create } from "zustand";

/**
 * Client-side session state. The access token lives in memory only (never localStorage) to limit
 * exposure to XSS. Login, refresh and persistence arrive with the backend auth module.
 */
interface AuthState {
  accessToken: string | null;
  setSession: (accessToken: string) => void;
  clearSession: () => void;
}

export const useAuthStore = create<AuthState>()((set) => ({
  accessToken: null,
  setSession: (accessToken) => set({ accessToken }),
  clearSession: () => set({ accessToken: null }),
}));

export const selectIsAuthenticated = (state: AuthState): boolean => state.accessToken !== null;
