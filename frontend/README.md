# AdmitFlow – Frontend

Minimal React + Vite starter skeleton for **AdmitFlow** (Kalinga Public School).

## Tech Stack
- React 19 (JSX)
- Vite 6
- React Router 7
- Axios
- Plain CSS

## Setup & Run
```bash
cd frontend
npm install
npm run dev
```

The development server starts at `http://localhost:5173`.

## Environment Variable
Optionally create `frontend/.env` to override the backend API URL:

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

## Build
```bash
cd frontend
npm run build
```

## Folder Overview
- `src/components/` – Reusable UI components (`Header.jsx`)
- `src/layouts/` – Page layout wrappers (`Layout.jsx`)
- `src/pages/` – Route pages (`HomePage.jsx`)
- `src/services/` – Axios API client (`api.js`)
- `src/styles/` – CSS stylesheets (`index.css`)
- `src/assets/`, `src/hooks/`, `src/context/`, `src/routes/`, `src/utils/`, `public/` – Ready for future phases
