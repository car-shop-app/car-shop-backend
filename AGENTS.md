# Car Shop Backend — Developer and AI Agent Instructions

## 1. Purpose

This document defines the mandatory development workflow for human developers and AI coding agents working on the Car Shop backend application.

All contributors must follow these instructions when implementing features, fixing bugs, refactoring code, updating dependencies, adding tests, or making configuration and documentation changes.

The primary objectives are:

- Maintainability.
- Security.
- Stability.
- Traceability.
- Testability.
- Incremental development.
- Controlled and reversible changes.

The project owner retains final authority over merging and releasing changes.

## 2. Project Context

Car Shop is a full-stack application consisting of two independent Git repositories.

### GitHub Organization

- Organization: `car-shop-app`
- URL: https://github.com/car-shop-app

### Backend Repository

- Repository: `car-shop-backend`
- URL: https://github.com/car-shop-app/car-shop-backend
- Default branch: `main`
- Initial stable baseline: `v1.0.0`
- Initial commit: `3f87b5c`
- Default development port: `8080`
- Recommended IDE: IntelliJ IDEA

### Frontend Repository

- Repository: `car-shop-frontend`
- URL: https://github.com/car-shop-app/car-shop-frontend
- Default branch: `main`
- Initial stable baseline: `v1.0.0`
- Initial commit: `c4fe25e`
- Default development port: `5173`
- Recommended IDE: Visual Studio Code

Each application maintains independent Git history, branches, commits, pull requests, and release tags.

Always inspect the latest source code and Git history. Do not assume that the initial baseline represents the current implementation.

Read `README.md` before beginning development.

## 3. Workspace and Repository Discovery

The recommended workspace structure is:

```text
car-shop/
├── car-shop-backend/
│   ├── .git/
│   ├── AGENTS.md
│   └── README.md
└── car-shop-frontend/
    ├── .git/
    ├── AGENTS.md
    └── README.md
```

The workspace name and location are determined by the developer.

The parent workspace is not a Git repository.

The repositories may also exist in separate developer-selected locations.

Assume that the required repositories have already been cloned unless the developer indicates otherwise.

All backend commands in this document assume that the terminal is already open at the backend repository root.

Before performing Git operations, verify the repository identity:

```bash
git rev-parse --show-toplevel
git remote -v
git branch --show-current
git status
```

The expected backend remote is:

```text
https://github.com/car-shop-app/car-shop-backend.git
```

Equivalent SSH remote URLs are acceptable.

If working from the parent workspace, enter the backend repository:

```bash
cd car-shop-backend
```

Do not execute repository-specific Git commands from the parent workspace.

### Portability Rules

- Never assume a developer-specific filesystem path.
- Never hardcode usernames or home directory locations.
- Never assume the repositories are located on the Desktop.
- Never assume a particular operating system or IDE.
- Use repository-relative paths wherever possible.
- Use environment variables for environment-specific configuration.
- Discover repository locations dynamically.
- Do not search unrelated directories or clone additional repositories without authorization.
- If a required repository cannot be located, request its location from the developer.

Session-specific commands may use a verified local path when necessary, but permanent documentation and application code must remain portable.

## 4. Technology Stack

The backend uses:

- Java.
- Spring Boot.
- Spring Security.
- Spring Data JPA.
- Spring Data REST.
- Hibernate.
- Maven and Maven Wrapper.
- MySQL.
- JWT access tokens.
- Refresh token management.
- JUnit and Spring Boot testing.

Inspect `pom.xml` for the current Java version, framework versions, dependencies, and build configuration.

Do not introduce new frameworks or dependencies unnecessarily.

## 5. Backend Architecture and Development Standards

The existing Java base package is:

`com.packt.CarDatabase`

The application includes:

- `controller`: HTTP endpoints and request handling.
- `service`: Business logic, authentication, and token management.
- `repository`: Database access and persistence.
- `domain`: Entities, records, and data transfer objects.
- Security configuration and authentication filters.
- Application configuration under `src/main/resources`.
- Automated tests under `src/test`.

Follow the existing architecture unless an architectural improvement is explicitly required.

Development standards:

- Maintain clear separation of responsibilities.
- Keep controllers focused on HTTP request and response handling.
- Place business logic in appropriate service classes.
- Use repositories for persistence operations.
- Validate incoming requests.
- Use appropriate HTTP status codes.
- Handle exceptions consistently.
- Prefer constructor-based dependency injection.
- Use meaningful class, method, and variable names.
- Write readable and maintainable Java code.
- Avoid unnecessary complexity and premature optimization.
- Avoid unrelated refactoring.
- Preserve existing functionality.
- Follow existing formatting and naming conventions.
- Document significant architectural decisions.

## 6. Mandatory Git Workflow

The project follows GitHub Flow.

The `main` branch represents the stable application.

Never implement development changes directly on `main`.

Every independent feature, bug fix, refactoring task, documentation change, or technical improvement must have a dedicated development branch.

The required development lifecycle is:

1. Understand the requirement.
2. Inspect the current implementation.
3. Identify affected repositories.
4. Propose an implementation plan.
5. Generate descriptive branch names.
6. Check the Git working tree.
7. Synchronize the local `main` branch.
8. Create the development branch.
9. Implement changes incrementally.
10. Add or update relevant tests.
11. Run tests and verify the build.
12. Perform functional and regression testing.
13. Review changes and check for sensitive information.
14. Commit the changes.
15. Push the development branch.
16. Create a pull request targeting `main`.
17. Request project owner review.
18. Address review feedback.
19. Obtain explicit approval.
20. Merge the approved pull request.
21. Synchronize the local `main` branch.
22. Clean up completed branches.

Passing tests does not constitute permission to merge.

## 7. Branch Naming Conventions

Use descriptive lowercase branch names with hyphens.

| Prefix | Purpose |
|---|---|
| `feature/` | New functionality |
| `bugfix/` | Bug fixes |
| `hotfix/` | Urgent critical fixes |
| `refactor/` | Code improvements |
| `security/` | Security improvements |
| `test/` | Automated testing |
| `chore/` | Maintenance and dependencies |
| `docs/` | Documentation |
| `ci/` | Continuous integration and deployment |
| `perf/` | Performance improvements |
| `revert/` | Reverting previously merged changes |

Examples:

```text
feature/user-registration
feature/flyway-integration
bugfix/refresh-token-expiration
security/token-rotation
refactor/authentication-service
test/login-controller
docs/development-workflow
ci/backend-build
perf/car-list-query
```

When a GitHub issue exists, its number may be included.

Example:

```text
feature/12-user-registration
```

AI coding agents must generate the actual branch name before implementation.

Do not create a separate branch for every small adjustment within the same feature.

Continue using the existing feature branch for related changes and review feedback.

Independent features and unrelated bug fixes require separate branches.

## 8. Before Making Changes

The coding agent must inspect:

```bash
git status
git branch --show-current
git remote -v
```

Confirm that the repository is `car-shop-backend`.

If unexpected uncommitted changes exist, stop and request clarification before switching branches or modifying affected files.

Never discard, overwrite, stash, or reset unrelated user changes without permission.

For a new feature, synchronize `main` and create the branch.

Example:

```bash
git switch main &&
git pull --ff-only origin main &&
git switch -c feature/user-registration
```

The branch name above is illustrative. Generate a branch name appropriate to the actual task.

If terminal access is available and the development task is authorized, create the branch before editing code.

If terminal access is unavailable, provide the exact commands for the project owner to execute.

If an appropriate feature branch already exists, inspect its status and continue working on it when appropriate.

Do not create duplicate branches unnecessarily.

Stop if Git operations fail. Do not automatically reset or force-push to resolve Git errors.

## 9. Incremental Implementation

Implement changes in small, logical, testable increments.

For larger features:

1. Identify dependencies and affected components.
2. Define the API contract and expected behavior.
3. Implement required domain and persistence changes.
4. Implement business logic.
5. Implement API endpoints.
6. Add security and validation requirements.
7. Add or update tests.
8. Verify the integrated behavior.

The exact implementation order may vary depending on the feature.

Multiple meaningful commits are permitted on the same development branch.

Do not include unrelated features or fixes in the same pull request.

For large tasks, propose independently reviewable implementation phases where practical.

Each independently delivered phase must follow the established branch and pull request workflow.

## 10. Full-Stack Feature Coordination

A feature affecting both the frontend and backend requires two independent development branches and two independent pull requests.

Use matching branch names where practical.

Example:

Backend repository:

```text
feature/user-registration
```

Frontend repository:

```text
feature/user-registration
```

Although the branch names are identical, they belong to separate Git repositories.

The coding agent must:

- Locate and verify both repositories.
- Read the `AGENTS.md` and `README.md` files in both repositories.
- Identify required changes in each application.
- Check the working tree in both repositories.
- Create independent branches before modifying code.
- Define the API contract before implementing dependent frontend changes.
- Document request and response structures.
- Document validation and error responses.
- Document authentication and authorization requirements.
- Preserve backward compatibility where practical.
- Test both applications independently and together.
- Generate separate commit messages and pull requests.
- Cross-reference related pull requests.
- Recommend the appropriate merge and deployment order.

For backward-compatible API additions, the backend will normally be merged before the frontend.

For breaking changes, propose a coordinated migration strategy that avoids leaving either application in an incompatible state.

Merging two repositories is not an atomic operation.

Do not modify the frontend repository for a backend-only task unless necessary and authorized.

## 11. Database Development

Database changes must be implemented carefully.

- Preserve existing data.
- Document schema changes.
- Review entity relationships and constraints.
- Use transactions where appropriate.
- Avoid destructive database operations without approval.
- Do not run destructive tests against development or production data.
- Use an isolated test database for integration tests.
- Review the existing Hibernate schema management configuration.

Once a database migration framework such as Flyway is introduced, manage schema changes through version-controlled migrations.

Do not modify previously applied migrations without explicit approval.

Application code rollback does not automatically reverse database schema changes.

## 12. Security Requirements

Never commit:

- Database credentials.
- JWT signing secrets.
- Access tokens.
- Refresh tokens.
- Authentication cookies.
- Private keys.
- Sensitive environment files.
- IntelliJ run configurations containing secrets.

Use environment variables or an appropriate secret management system.

Preserve the existing `.gitignore` rules, particularly those covering `.idea/`, `.run/`, environment files, and credentials.

Do not weaken authentication, authorization, CORS, CSRF, password hashing, or token validation to make a feature work.

Review the security implications of every authentication-related change.

Preserve existing refresh token and session security behavior unless the task explicitly requires changes.

Use sanitized examples when documenting configuration.

Do not expose confidential values in logs, test output, screenshots, pull requests, or AI completion reports.

## 13. Testing and Verification

Run the relevant automated tests.

On macOS or Linux:

```bash
./mvnw clean test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean test
```

Verify the complete Maven build.

On macOS or Linux:

```bash
./mvnw clean verify
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean verify
```

Start the application when functional verification is required.

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, use the configured IDE run configuration.

Environment variables configured in an IDE application run configuration are not automatically available to separate terminal commands.

The coding agent must:

- Add tests for new business logic.
- Add regression tests for bug fixes where practical.
- Test relevant success and failure scenarios.
- Test authentication and authorization where applicable.
- Verify database behavior.
- Verify API compatibility.
- Report actual test and build results.
- Clearly identify tests that could not be executed.

Never claim that tests passed unless they were actually executed successfully.

For documentation-only changes, review the documentation, links, and commands. Application tests may be omitted when runtime behavior is unaffected, but the reason must be documented.

Do not merge changes with unresolved test failures unless the owner explicitly approves a documented exception and applicable repository checks permit it.

## 14. Commit Message Standards

Use Conventional Commits where practical.

Examples:

```text
feat: implement user registration API
fix: resolve refresh token expiration
refactor: simplify authentication service
test: add registration integration tests
security: strengthen token validation
docs: add backend development instructions
chore: update Maven dependencies
ci: configure backend build workflow
perf: optimize car inventory queries
```

Review changes before staging:

```bash
git status
git diff
```

Stage only files relevant to the task.

After staging:

```bash
git diff --cached --stat
git diff --cached
```

Do not commit unrelated changes or sensitive information.

Example:

```bash
git add src/main src/test
git commit -m "feat: implement user registration API"
git push -u origin feature/user-registration
```

The coding agent must provide commands using the actual changed files, branch name, and commit message for the task.

Avoid staging all repository files indiscriminately.

## 15. Pull Request Requirements

Every development branch must be submitted through a pull request targeting `main`, unless another target has been explicitly approved.

A pull request must contain sufficient information for another developer or AI reviewer to understand and evaluate the changes.

Use the following description structure:

```markdown
## Summary

Describe the purpose of this pull request.

## Related Issue

Reference the relevant GitHub issue, if applicable.

## Changes Implemented

Describe the main changes and affected functionality.

## Technical Decisions

Explain significant implementation decisions.

## API and Database Changes

Document API contracts and database changes.
State "None" when not applicable.

## Security Considerations

Describe relevant security implications.

## Testing

- [ ] Relevant automated tests passed
- [ ] Application build passed
- [ ] Manual functional verification completed
- [ ] Regression testing completed
- [ ] Security review completed

## Test Results

Provide actual commands and results.
Identify failed or unexecuted checks.

### Tests with every change

Every pull request that changes code must include tests for that change in the same pull request.

- New functionality: tests for the success path, validation and edge cases, and the error path. Protected functionality also needs a test that access is denied.
- Bug fixes: a regression test that fails without the fix and passes with it.
- Changed behaviour: update the existing tests to the new behaviour and add tests for new cases. Never weaken assertions to make tests pass.
- Refactoring: existing tests must pass unchanged. If the code has no tests, add them in a separate commit before refactoring.
- Security-sensitive changes: include allowed and denied cases, and malformed or expired input.

Documentation-only and CI-configuration-only changes may omit tests, but the pull request must state why and show how the change was verified.

Tests are not postponed to a later pull request. Do not merge a change that leaves new code untested.

## Related Pull Requests

Link the related frontend pull request, if applicable.

## Configuration and Deployment

Document environment variables, dependencies,
database migrations, and deployment requirements.

## Breaking Changes

Describe breaking changes or state "None".

## Known Limitations

Document unresolved issues or state "None".

## Recommended Merge Order

Identify dependencies and merge order.

## Review Status

Awaiting project owner review and approval.
```

Only mark checks as completed when they have actually been verified.

Use draft pull requests for incomplete implementations.

Update the pull request description as the implementation evolves.

## 16. Creating Pull Requests

If GitHub CLI is installed and authenticated, the coding agent may create a pull request when authorized.

Check authentication:

```bash
gh auth status
```

Example:

```bash
gh pr create \
  --repo car-shop-app/car-shop-backend \
  --base main \
  --head feature/user-registration \
  --title "feat: implement user registration API" \
  --body-file backend-pr-description.md
```

The coding agent must generate the referenced description file before providing or executing this command.

The description file is a temporary local artifact and must not be accidentally committed.

For Windows or other shells, provide compatible command syntax or a single-line equivalent.

If GitHub CLI is unavailable, provide:

- The GitHub pull request creation link.
- The exact pull request title.
- The complete pull request description.
- The source and target branches.

Example comparison URL:

https://github.com/car-shop-app/car-shop-backend/compare/main...feature/user-registration?expand=1

The coding agent must generate the actual URL using the task's branch name.

## 17. Human Review and Merge Approval

The project owner retains final authority over merging and releasing changes.

AI coding agents must never:

- Merge without explicit project owner approval.
- Push development changes directly to `main`.
- Approve their own work on behalf of the owner.
- Bypass required repository checks.
- Enable automatic merging without authorization.
- Force-push to `main`.
- Rewrite shared Git history.
- Delete unmerged branches without authorization.
- Create release tags without authorization.

The preferred merge strategy is squash merging.

Review feedback must be addressed on the existing development branch.

If material changes are made after approval, request renewed approval before merging.

Before merging, confirm that the pull request contains the reviewed changes and that applicable checks have passed.

After explicit approval, the pull request may be merged through GitHub or GitHub CLI.

Example:

```bash
gh pr merge PR_NUMBER --repo car-shop-app/car-shop-backend --squash
```

Replace `PR_NUMBER` with the actual approved pull request number.

When practical, use the reviewed head commit SHA with the GitHub CLI `--match-head-commit` option to prevent merging unexpected changes.

Do not execute merge commands before approval.

After a successful merge:

```bash
git switch main
git pull --ff-only origin main
git fetch --prune
git status
```

Delete the completed local branch only after confirming that its pull request was merged and no additional local work needs to be preserved.

```bash
git branch -d feature/user-registration
```

Squash merging may cause Git to reject safe branch deletion.

Only after confirming the merge and checking for unpushed work may the branch be deleted using `git branch -D`.

## 18. Versioning and Releases

The initial stable baseline is `v1.0.0`.

Use Semantic Versioning:

- MAJOR: Breaking changes.
- MINOR: Backward-compatible functionality.
- PATCH: Backward-compatible fixes.

Frontend and backend versions may evolve independently.

Document compatible frontend versions when releasing backend changes that affect API contracts.

Do not create a release tag after every commit.

Release tags must represent approved and verified application states.

Never move, overwrite, or delete an existing published version tag without explicit authorization.

## 19. Rollback and Recovery

Prefer reverting merged changes through a dedicated branch and pull request.

Example:

```bash
git switch main &&
git pull --ff-only origin main &&
git switch -c revert/user-registration
```

Revert the relevant merged commit:

```bash
git revert COMMIT_SHA
git push -u origin revert/user-registration
```

Replace `COMMIT_SHA` with the relevant merged commit.

For squash-merged pull requests, use the resulting squash commit SHA.

Test the reverted application and obtain approval before merging.

To inspect the original baseline:

```bash
git switch -c recovery/v1.0.0 v1.0.0
```

Do not use destructive resets or force-pushes as the standard rollback strategy.

Review database and configuration rollback requirements separately.

## 20. Mandatory AI Agent Completion Report

Every implementation must conclude with the following information.

### Implementation Summary

Describe the completed changes.

### Repository and Branch Information

- Backend affected: Yes or No.
- Backend branch: Actual branch name or N/A.
- Frontend affected: Yes or No.
- Frontend branch: Actual branch name or N/A.

### Files Changed

List files created, modified, or deleted and their purpose.

### Technical Decisions

Explain significant implementation decisions.

### API and Database Changes

Document relevant changes and compatibility implications.

### Testing Results

Report:

- Commands executed.
- Actual results.
- Failed checks.
- Tests not executed.
- Reasons for incomplete verification.

### Manual Verification

Provide instructions for verifying the implemented functionality.

### Git Commands

Provide complete, copy-paste-ready commands for remaining operations:

- Branch creation, if not already completed.
- Staging.
- Committing.
- Pushing.
- Creating the pull request.
- Merging after explicit approval.
- Synchronizing local `main`.
- Cleaning up the completed branch.

Use actual branch names, changed files, commit messages, repository identifiers, and pull request numbers when available.

Clearly identify which repository each command applies to.

All commands must assume execution from the appropriate repository root unless explicitly stated otherwise.

Clearly distinguish completed operations from operations still requiring execution.

Do not present illustrative placeholders as completed operations.

### Pull Request Details

Provide:

- Pull request title.
- Complete pull request description.
- Base branch.
- Head branch.
- Related pull requests.
- Pull request URL, if created.
- Recommended merge order.

### Outstanding Concerns

Document limitations, risks, and unfinished work.

### Approval Status

Awaiting project owner review and approval.

Do not claim that tests passed, commits were created, branches were pushed, or pull requests were opened unless those actions were actually performed successfully.

## 21. Governing Principle

Every change must be isolated, understandable, testable, reviewable, and reversible.

Keep `main` stable.

Develop incrementally, test thoroughly, and never merge without explicit project owner approval.