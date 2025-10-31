import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite' // IMPORT BU

export default defineConfig({
  plugins: [
    react(),
    tailwindcss(), // EKLEME BU
  ],
})