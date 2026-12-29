# Git Workflow

Repository: `https://github.com/Aakash7999-git/Admit_flow.git`

## Branching Guidelines
- **`main`**: Stable, reviewed code. Do not push directly to `main`.
- **Developer / feature branches**: Work on your assigned branch (e.g., `aakash`, `karan`, `sipho`, or `feature/<task-name>`).

## Daily Workflow
```bash
# 1. Fetch latest remote updates
git fetch origin

# 2. Switch to your branch
git checkout <your-branch>

# 3. Check modified files
git status

# 4. Stage and commit changes
git add <files>
git commit -m "chore: describe your change"

# 5. Push your branch
git push origin <your-branch>
```

## Pull Requests
1. Open a Pull Request on GitHub comparing your branch into `main`.
2. Summarize what changed and how you tested it.
3. Wait for at least one teammate review before merging.
4. Keep commits clean and never commit `.env`, `target/`, or `node_modules/`.
