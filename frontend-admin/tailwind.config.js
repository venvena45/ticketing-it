/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx,ts,tsx}'],
  theme: {
    extend: {
      colors: {
        primary: {
          DEFAULT: '#00236f',
          dark: '#00164e',
          container: '#1e3a8a',
          light: '#dce1ff'
        },
        secondary: {
          DEFAULT: '#0051d5',
          container: '#316bf3',
          light: '#dbe1ff'
        },
        tertiary: {
          DEFAULT: '#00312c',
          container: '#004942',
          fixed: '#89f5e7'
        },
        surface: {
          DEFAULT: '#f8f9ff',
          lowest: '#ffffff',
          low: '#eff4ff',
          container: '#e5eeff',
          high: '#dce9ff',
          highest: '#d3e4fe'
        },
        priority: {
          critical: '#dc2626',
          'critical-bg': '#fef2f2',
          high: '#ea580c',
          'high-bg': '#fff7ed',
          medium: '#2563eb',
          'medium-bg': '#eff6ff',
          low: '#16a34a',
          'low-bg': '#f0fdf4'
        }
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', 'sans-serif']
      }
    }
  },
  plugins: []
};
