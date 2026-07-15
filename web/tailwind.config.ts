import type { Config } from "tailwindcss";

const config: Config = {
  content: ["./app/**/*.{ts,tsx}", "./components/**/*.{ts,tsx}", "./lib/**/*.{ts,tsx}"],
  theme: {
    extend: {
      colors: {
        salon: {
          ink: "#26211f",
          muted: "#756c66",
          blush: "#f7ece8",
          rose: "#b76e79",
          sage: "#6f8372",
          line: "#e8ddd8"
        }
      },
      boxShadow: {
        soft: "0 18px 50px rgba(52, 43, 38, 0.08)"
      }
    }
  },
  plugins: []
};

export default config;
