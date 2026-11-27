import { fileURLToPath } from "node:url";

import react from "@vitejs/plugin-react";
import { defineConfig } from "vitest/config";

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      "@": fileURLToPath(new URL("./src", import.meta.url)),
    },
  },
  test: {
    environment: "jsdom",
    setupFiles: ["./vitest.setup.ts"],
    include: ["src/**/*.test.{ts,tsx}"],
    css: false,
    restoreMocks: true,
    env: {
      NEXT_PUBLIC_API_BASE_URL: "http://localhost:8080/api/v1",
      NEXT_PUBLIC_APP_NAME: "RelayForge",
      NEXT_PUBLIC_AUTH_REQUIRED: "false",
    },
  },
});
