/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary: '#84A98C',    // Avokado Yeşili
        secondary: '#A8DADC',  // Hava Mavisi
        accent: '#F28C28',     // Havuç Turuncusu
        neutral: '#F5EBE0',    // Keten Beji
        text: '#2D3A3A',       // Koyu Toprak
      },
    },
  },
  plugins: [],
}