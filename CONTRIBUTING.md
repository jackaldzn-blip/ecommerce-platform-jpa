# Contributing — Group 4

Read [docs/TASKS.md](docs/TASKS.md) for your assignment and branch. Use Java 25 and the Maven Wrapper. Collaborators work in the central repository, not a separate fork.

## Branch naming

Use `feature/jpa-part1-<task>` for Part 1 contributions, with lowercase descriptive task names and hyphens. Do not include member names. For later parts, use `feature/jpa-part<N>` as the integration branch and `feature/jpa-part<N>-<task>` as the task branch. See the assigned names in [docs/TASKS.md](docs/TASKS.md).

Example for the Customer assignment:

```powershell
git clone https://github.com/jackaldzn-blip/ecommerce-platform-jpa.git
cd ecommerce-platform-jpa
git fetch origin
git switch -c feature/jpa-part1-customer origin/feature/jpa-part1
```

If you already cloned the repository, skip the clone. Replace the example task branch with your assigned branch from the task table.

Implement your tasks, write your own automated tests and run:

```powershell
.\mvnw.cmd clean verify
git status
git add <your-files>
git commit -m "Describe your implementation"
git push -u origin feature/jpa-part1-customer
```

Open a PR with base `feature/jpa-part1`. Describe the implementation and test results, request a peer review and resolve feedback. Keep changes scoped to your assignment. Coordinate shared entity changes and update your branch from the integration branch before follow-up work. Do not push directly to main or force-push shared branches.

Use [docs/TASKS.md](docs/TASKS.md) as the sole task tracker. Update your own checklist after verification. Do not create GitHub issues for task assignments. Do not commit credentials, IDE files or generated output.
