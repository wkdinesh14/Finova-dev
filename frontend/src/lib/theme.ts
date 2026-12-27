import { createTheme } from "@mui/material/styles";

export const finovaTheme = createTheme({
  palette: {
    primary: {
      main: "#0F2942",
    },
    secondary: {
      main: "#0D9488",
    },
    background: {
      default: "#F4F7FA",
      paper: "#FFFFFF",
    },
  },
  shape: {
    borderRadius: 10,
  },
  typography: {
    fontFamily: "Inter, system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif",
  },
});