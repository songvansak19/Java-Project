# Project Rules

## Keep `README.md` Up to Date
Whenever important project information is decided, added, or changed, proactively update `README.md` in the same turn without waiting to be asked — **on the `main` branch only** (see Git Branching rules below).

Important information includes:
- New, modified, or removed features and gameplay mechanics
- Folder structure, architecture, or file-by-file design changes
- Tech stack, framework, build tool, dependency, or asset updates (e.g., Maven, JavaFX, SQLite)
- Setup, build, or run instructions
- Team task division, milestones, or submission requirements

Keep updates concise, well-structured, and consistent with the existing sections in `README.md`.

## Git Branching & Clean `main` Branch Rules

### 1. Shared / Non-Member Files → `main` Branch Only
- Files that do **not** belong to a specific member's coding task — including `README.md`, `AGENTS.md`, `docs/*`, `.gitignore`, and shared project-wide configs — must **only** be updated on the `main` branch.
- Always check the current branch (`git branch --show-current`) before editing shared files.
- If currently on a member branch (`member1`, `member2`, or `member3`), do **not** edit shared files there; switch to `main` first (only if the working tree is clean) or ask the user to switch/stash before making the update.

### 2. Member Task Code → Assigned Member Branch Only
- Never write or commit feature/task code directly on `main`.
- Each member works exclusively on their assigned branch (`member1`, `member2`, `member3`) and merges into `main` via Pull Request.

### 3. Keep `main` Clean & Buildable
- **Always buildable:** Verify the project compiles cleanly (`mvn compile` / `mvn javafx:run`) before merging any branch into `main`.
- **No generated or local junk:** Never commit `target/`, `*.class`, IDE-specific files (`.vscode/`, `.idea/`), or OS files (`.DS_Store`, `Thumbs.db`).
- **Focused commits:** Keep commits small with clear messages; never mix shared documentation updates and feature code in the same commit or PR.
- **Protect history:** Never force-push (`git push --force`) or rewrite commit history on `main`.
- **Stay in sync:** Regularly merge `origin/main` into member branches (`git fetch origin && git merge origin/main`) to minimize conflicts.
