# Project Rules

## Keep `README.md` Up to Date
Whenever important project information is decided, added, or changed, proactively update `README.md` in the same turn without waiting to be asked.

Important information includes:
- New, modified, or removed features and gameplay mechanics
- Folder structure, architecture, or file-by-file design changes
- Tech stack, framework, build tool, dependency, or asset updates (e.g., Maven, JavaFX, SQLite)
- Setup, build, or run instructions
- Team task division, milestones, or submission requirements

Keep updates concise, well-structured, and consistent with the existing sections in `README.md`.

## Team Git Workflow & Clean `main` Branch Rules

### 1. Work Directly on `main`
- All 3 team members work directly on the `main` branch since each member owns separate files.
- Always run `git pull` before starting work and again before pushing.

### 2. Stick to Assigned Files
- Each member edits only their own assigned files.
- Coordinate with teammates before editing shared configs (`pom.xml`, `README.md`, `AGENTS.md`, `docs/*`, `.gitignore`) or another member's files.

### 3. Keep `main` Clean & Buildable
- **Always buildable:** Verify the project compiles cleanly before committing and pushing to `main`.
- **No generated or local junk:** Never commit `target/`, `*.class`, IDE-specific files (`.vscode/`, `.idea/`), or OS files (`.DS_Store`, `Thumbs.db`).
- **Focused commits:** Keep commits small with clear messages; avoid mixing unrelated documentation and feature changes in the same commit.
- **Protect history:** Never force-push (`git push --force`) or rewrite commit history on `main`.
