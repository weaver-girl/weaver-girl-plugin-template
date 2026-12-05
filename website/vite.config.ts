import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// GitHub Pages serves an org site from the domain root but a project site from
// /<repo>/. The Pages workflow derives BASE_PATH from the repository name, so
// the same config works locally ("/") and under /weaver-girl-plugin-template/.
export default defineConfig({
  base: process.env.BASE_PATH ?? "/",
  plugins: [react()],
});
