import { createSlice, type PayloadAction } from "@reduxjs/toolkit";

interface UiState {
  activeTenantId: string | null;
  sidebarOpen: boolean;
}

const initialState: UiState = {
  activeTenantId: null,
  sidebarOpen: true,
};

const uiSlice = createSlice({
  name: "ui",
  initialState,
  reducers: {
    setTenant(state, action: PayloadAction<string | null>) {
      state.activeTenantId = action.payload;
    },
    toggleSidebar(state) {
      state.sidebarOpen = !state.sidebarOpen;
    },
  },
});

export const { setTenant, toggleSidebar } = uiSlice.actions;
export default uiSlice.reducer;