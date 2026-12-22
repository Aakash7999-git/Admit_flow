# Contributing to AdmitFlow

Thank you for contributing to **AdmitFlow** (Kalinga Public School).

## Getting Started
1. Pull the latest changes from the repository:
   ```bash
   git fetch origin
   git checkout main
   git pull origin main
   ```
2. Create or switch to your working branch (never push unfinished work directly to `main`):
   ```bash
   git checkout -b feature/<short-description>
   ```
3. Follow the setup steps in [docs/SETUP_GUIDE.md](docs/SETUP_GUIDE.md).

## Before Opening a Pull Request
- Keep changes small and focused on one task.
- Never commit `.env` files, passwords, or secrets.
- Run `mvn test` inside `backend/` if you changed backend code.
- Run `npm run build` inside `frontend/` if you changed frontend code.
- Write a clear commit message (e.g., `feat: add health check endpoint`, `docs: update setup guide`).

## Pull Request Process
1. Push your branch to GitHub: `git push -u origin <branch-name>`
2. Open a Pull Request targeting `main` (or the agreed integration branch).
3. Request at least one teammate review before merging.

See [docs/GIT_WORKFLOW.md](docs/GIT_WORKFLOW.md) and [docs/TEAM_GUIDELINES.md](docs/TEAM_GUIDELINES.md) for more details.
