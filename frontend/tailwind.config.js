/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        fintech: {
          dark: '#0B0F17',
          card: '#111827',
          border: '#1F2937',
          accent: '#3B82F6',
          critical: '#EF4444',
          high: '#F97316',
          medium: '#EAB308',
          low: '#10B981'
        }
      }
    },
  },
  plugins: [],
}
