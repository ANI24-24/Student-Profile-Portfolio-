import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// The React app always runs on port 5173 - the port every microservice allows in its CORS settings.
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, strictPort: true },
});
