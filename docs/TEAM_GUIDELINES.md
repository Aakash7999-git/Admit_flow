# Team Guidelines

Guidelines for collaborative development on **AdmitFlow** (Kalinga Public School).

## Coding Standards
- **Backend (Java / Spring Boot):**
  - Follow standard Java naming conventions (`PascalCase` classes, `camelCase` methods/variables).
  - Keep layers separate: controllers handle HTTP, services handle logic, repositories handle persistence.
  - Read all secrets and environment-specific settings from environment variables in `application.yml`.
- **Frontend (React / Vite):**
  - Keep components small, reusable, and focused on a single responsibility.
  - Put API calls inside `src/services/` rather than calling Axios directly inside UI components.
  - Use `VITE_*` environment variables for configurable URLs.

## Collaboration Rules
- Inspect existing files before modifying them; do not overwrite teammates' work without discussion.
- Keep the agreed repository folder structure intact.
- Never commit passwords, API keys, or local `.env` files.
- Always run local builds/tests before opening a Pull Request.
