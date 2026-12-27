import type { Config } from "tailwindcss";

const config: Config = {
  content: ["./src/**/*.{js,ts,jsx,tsx,mdx}"],
  corePlugins: {
    preflight: false,
  },
  theme: {
    extend: {
      colors: {
        finova: {
          navy: "#0F2942",
          teal: "#0D9488",
          slate: "#F4F7FA",
        },
      },
    },
  },
  plugins: [],
};

export default config;