# Laundry Service Management System
## Development Workflow and Collaboration Guidelines

### 1. Repository Structure

The project follows an organized folder structure to separate application components and documentation.

```text
laundry-service-management-system/
├── .vscode/
├── bin/
│   ├── app/
│   ├── controller/
│   ├── model/
│   ├── service/
│   └── view/
├── docs/
├── src/
│   ├── app/
│   ├── controller/
│   ├── model/
│   ├── service/
│   └── view/
├── .gitignore
└── README.md
```

### 2. Branching Strategy

The project follows a feature-branch workflow.

| Branch | Purpose |
|---|---|
| `main` | Contains stable and finalized versions. |
| `develop` | Integrates ongoing development and tested features. |
| `feature/*` | Contains individual features or assigned tasks. |

Feature branches must be created from the latest `develop` branch.

**Branch Naming Convention:**

Use `feature/feature-name` for feature branches.

Examples:
- `feature/dashboard`
- `feature/customer-management`
- `feature/payment-management`

### 3. Commit and Push Guidelines

Team members should follow these steps when submitting changes:

1. Switch to the assigned feature branch.
2. Develop and test the assigned feature.
3. Review modified files using GitHub Desktop.
4. Write a clear and descriptive commit message.
5. Commit the changes.
6. Push the branch to GitHub.

**Commit Message Examples:**
- `Add customer model class`
- `Implement dashboard layout`
- `Update payment processing`
- `Fix order calculation`

### 4. Pull Request and Merging Workflow

All feature branches must submit Pull Requests targeting `develop`.

1. Push the completed feature branch.
2. Create a Pull Request on GitHub.
3. Set `develop` as the base branch.
4. Review the submitted changes.
5. Resolve conflicts or issues if necessary.
6. Merge the approved Pull Request.

The `main` branch should only receive tested and finalized versions from `develop`.

### 5. GitHub Issues Management

GitHub Issues are used to organize and track project tasks.

Team members should:

- Work on their assigned issues.
- Follow the established milestones.
- Apply appropriate labels.
- Update issue progress.
- Reference related issues in Pull Requests.
- Close issues after their requirements are completed and verified.

### 6. Team Collaboration Guidelines

All members must:

- Work on their assigned responsibilities.
- Avoid modifying another member's files without coordination.
- Communicate changes involving shared classes.
- Test their contributions before submitting Pull Requests.
- Keep the repository updated.
- Review and coordinate changes to avoid merge conflicts.

### 7. Development Tools

The team will use the following applications:

- **GitHub:** Repository hosting, Issues, milestones, and Pull Requests.
- **GitHub Desktop:** Branch management, commits, pushes, and synchronization.
- **Visual Studio Code:** Java development and project documentation.

---

**Project:** Laundry Service Management System  
**Development Approach:** Collaborative Feature-Branch Workflow