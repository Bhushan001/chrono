# Contributing to Chrono Application

Thank you for your interest in contributing to the Chrono application! This document provides guidelines and information for contributors to help ensure a smooth and productive development process.

## 🚀 Quick Start

### Prerequisites
- Java 21 (OpenJDK or Oracle JDK)
- Node.js 18+ and npm
- PostgreSQL
- Git
- IntelliJ IDEA (for backend development)
- VS Code (for frontend development)

### Getting Started
1. **Fork the repository** on GitHub
2. **Clone your fork** locally
3. **Set up the development environment** (see [Development Setup](./development/setup.md))
4. **Create a feature branch** from `develop`
5. **Make your changes** following the coding standards
6. **Test your changes** thoroughly
7. **Submit a pull request**

## 📋 Development Setup

### Backend Setup
```bash
# Clone the repository
git clone https://github.com/your-username/chrono.git
cd chrono

# Set up backend services
cd backend
mvn clean install

# Start services in order:
# 1. Service Registry (Eureka)
# 2. API Gateway
# 3. Other microservices
```

### Frontend Setup
```bash
# Navigate to frontend directory
cd frontend/web

# Install dependencies
npm install

# Start development server
ng serve
```

### Database Setup
```bash
# Install PostgreSQL
# Create database
createdb chrono_db

# Run migrations (when available)
# This will be handled by Flyway migrations
```

For detailed setup instructions, see [Development Setup Guide](./development/setup.md).

## 🏗️ Project Structure

```
chrono/
├── backend/
│   ├── commons/              # Shared utilities and common classes
│   ├── service-registry/     # Eureka service registry
│   ├── api-gateway/          # Spring Cloud Gateway
│   ├── auth/                 # Authentication service
│   ├── user/                 # User management service
│   ├── mapper/               # Data mapping service
│   ├── engine/               # Core business logic
│   ├── orchestrator/         # Service orchestration
│   └── etl/                  # ETL operations
├── frontend/
│   └── web/                  # Angular application
├── database/
│   ├── scripts/              # Database scripts
│   └── migrations/           # Flyway migrations
└── docs/                     # Documentation
```

## 💻 Development Workflow

### Branching Strategy
We follow a Git Flow branching strategy:

- `main`: Production-ready code
- `develop`: Integration branch for features
- `feature/*`: Feature development branches
- `bugfix/*`: Bug fix branches
- `hotfix/*`: Critical production fixes
- `release/*`: Release preparation branches

### Creating a Feature Branch
```bash
# Ensure you're on develop and it's up to date
git checkout develop
git pull origin develop

# Create and switch to feature branch
git checkout -b feature/your-feature-name

# Make your changes and commit
git add .
git commit -m "feat(scope): description of changes"

# Push to your fork
git push origin feature/your-feature-name
```

### Commit Message Format
We follow the [Conventional Commits](https://www.conventionalcommits.org/) specification:

```
type(scope): description

[optional body]

[optional footer]
```

**Types**:
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting, etc.)
- `refactor`: Code refactoring
- `test`: Adding or updating tests
- `chore`: Maintenance tasks

**Examples**:
```
feat(auth): implement JWT token validation
fix(user): resolve user profile update issue
docs(api): update API documentation
style(frontend): format component templates
refactor(engine): optimize business logic processing
test(auth): add unit tests for authentication service
chore(deps): update Spring Boot to 3.2.0
```

## 📝 Coding Standards

### Java (Backend)
- Follow [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- Use meaningful variable and method names
- Add Javadoc comments for public methods and classes
- Keep methods under 50 lines when possible
- Use appropriate Spring Boot annotations
- Implement proper exception handling

### TypeScript (Frontend)
- Follow [Angular Style Guide](https://angular.io/guide/styleguide)
- Use meaningful component and service names
- Add JSDoc comments for public methods
- Keep components focused and single-purpose
- Use Angular CLI for code generation
- Implement proper error handling

### General Guidelines
- Write self-documenting code
- Add comments for complex logic
- Use consistent formatting
- Follow DRY (Don't Repeat Yourself) principle
- Write unit tests for new functionality
- Update documentation when changing APIs

## 🧪 Testing

### Backend Testing
```bash
# Run all tests
mvn test

# Run specific service tests
cd backend/auth
mvn test

# Run with coverage
mvn test jacoco:report
```

### Frontend Testing
```bash
# Run unit tests
ng test

# Run with coverage
ng test --code-coverage

# Run end-to-end tests
ng e2e
```

### Testing Requirements
- **Unit Tests**: Minimum 80% code coverage for backend, 70% for frontend
- **Integration Tests**: Test service communication and API endpoints
- **End-to-End Tests**: Test critical user flows
- **Test Naming**: Use descriptive test names that explain the scenario

## 🔍 Code Review Process

### Before Submitting a Pull Request
1. **Self-review**: Review your own code before submitting
2. **Run tests**: Ensure all tests pass
3. **Check linting**: Fix any linting errors
4. **Update documentation**: Update relevant documentation
5. **Test manually**: Test your changes manually

### Pull Request Checklist
- [ ] Code follows style guidelines
- [ ] Tests are written and passing
- [ ] Documentation is updated
- [ ] No console errors or warnings
- [ ] No linting errors
- [ ] Self-review completed
- [ ] Changes are focused and atomic

### Pull Request Template
```markdown
## Description
Brief description of changes

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Testing
- [ ] Unit tests pass
- [ ] Integration tests pass
- [ ] Manual testing completed
- [ ] Cross-browser testing (frontend)

## Screenshots (if applicable)
Add screenshots for UI changes

## Checklist
- [ ] Code follows style guidelines
- [ ] Self-review completed
- [ ] Documentation updated
- [ ] No console errors
- [ ] No linting errors
- [ ] Tests added for new functionality
```

### Review Process
1. **Automated checks**: CI/CD pipeline runs tests and linting
2. **Peer review**: At least one team member reviews the code
3. **Tech lead review**: Tech lead reviews for architectural concerns
4. **Approval**: PR requires at least 2 approvals to merge
5. **Merge**: Merge to develop branch after approval

## 🐛 Bug Reports

### Before Submitting a Bug Report
1. **Search existing issues**: Check if the bug has already been reported
2. **Reproduce the issue**: Ensure you can consistently reproduce the problem
3. **Check documentation**: Verify the behavior isn't documented as expected

### Bug Report Template
```markdown
## Bug Description
Clear and concise description of the bug

## Steps to Reproduce
1. Go to '...'
2. Click on '...'
3. Scroll down to '...'
4. See error

## Expected Behavior
What you expected to happen

## Actual Behavior
What actually happened

## Environment
- OS: [e.g. macOS, Windows, Linux]
- Browser: [e.g. Chrome, Firefox, Safari]
- Version: [e.g. 22]

## Additional Context
Add any other context, screenshots, or logs
```

## 💡 Feature Requests

### Before Submitting a Feature Request
1. **Check existing features**: Ensure the feature doesn't already exist
2. **Review roadmap**: Check if it's already planned
3. **Consider impact**: Think about how it fits into the overall product

### Feature Request Template
```markdown
## Feature Description
Clear and concise description of the feature

## Problem Statement
What problem does this feature solve?

## Proposed Solution
How would you like to see this implemented?

## Alternative Solutions
Any alternative solutions you've considered?

## Additional Context
Add any other context, mockups, or examples
```

## 🔒 Security

### Reporting Security Issues
- **DO NOT** create a public GitHub issue for security vulnerabilities
- **DO** email security issues to: security@chrono-app.com
- **DO** include detailed information about the vulnerability
- **DO** allow time for the security team to respond

### Security Best Practices
- Never commit secrets or sensitive information
- Use environment variables for configuration
- Validate all user inputs
- Follow OWASP security guidelines
- Keep dependencies updated

## 📚 Documentation

### Documentation Standards
- Write clear, concise documentation
- Use Markdown format
- Include code examples where appropriate
- Keep documentation up to date
- Use consistent terminology

### Types of Documentation
- **API Documentation**: Auto-generated from code comments
- **Setup Guides**: Step-by-step instructions
- **Architecture Docs**: System design and components
- **User Guides**: End-user documentation
- **Developer Guides**: Technical implementation details

## 🎯 Getting Help

### Resources
- [Development Setup Guide](./development/setup.md)
- [Coding Standards](./development/coding-standards.md)
- [API Documentation](./development/api-documentation.md)
- [Architecture Documentation](./architecture/system-architecture.md)

### Communication Channels
- **GitHub Issues**: For bug reports and feature requests
- **GitHub Discussions**: For questions and general discussion
- **Slack/Teams**: For real-time communication (if available)
- **Email**: For security issues and private matters

### Asking Questions
When asking for help:
1. **Be specific**: Provide clear, detailed information
2. **Include context**: Share relevant code and error messages
3. **Show effort**: Demonstrate what you've already tried
4. **Be patient**: Allow time for responses

## 🏆 Recognition

### Contributors
We recognize and appreciate all contributors to the Chrono project. Contributors will be:
- Listed in the project README
- Acknowledged in release notes
- Invited to participate in project discussions

### Contribution Levels
- **Contributor**: Any contribution to the project
- **Maintainer**: Regular contributor with merge permissions
- **Core Team**: Full-time project team members

## 📄 License

By contributing to the Chrono application, you agree that your contributions will be licensed under the same license as the project.

---

**Thank you for contributing to Chrono!** 🎉

For any questions about contributing, please don't hesitate to reach out through the communication channels listed above.

**Document Version**: 1.0.0  
**Last Updated**: January 2024  
**Next Review**: Quarterly
