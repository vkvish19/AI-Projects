# 📝 CHANGELOG

All notable changes to the Todo List Application are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [1.0.1] - 2026-01-16

### Fixed
- **Archive Counter**: Now updates immediately when completing tasks, even when archive section is hidden
- **Delete Selected Counter**: Properly resets to 0 after deleting selected archived items
- **Delete All Archive**: Counter now resets correctly after clearing entire archive

### Added
- Enhanced responsive design with additional breakpoints
- Comprehensive accessibility improvements (ARIA labels, skip links)
- Dark mode support (prefers-color-scheme: dark)
- Print styles for clean task list printing
- High contrast mode support
- Reduced motion support for accessibility
- Touch device optimizations
- Complete API documentation
- Comprehensive user guide

### Changed
- Updated HTML with semantic structure and ARIA roles
- Enhanced CSS with responsive.css for better mobile experience
- Improved keyboard navigation throughout the application

---

## [1.0.0] - 2026-01-16

### Added - Phase 1: Core MVP

**Backend**:
- Spring Boot 3.2.1 application with REST API
- 9 RESTful endpoints (CRUD + batch operations)
- SQLite database with JPA/Hibernate
- Service layer with business logic
- TodoItem entity with validation
- TodoItemRepository with Spring Data JPA
- UrgencyLevel enum (GREEN, YELLOW, AMBER, RED)
- DTOs (TodoItemDTO, CreateTodoRequest, UpdateTodoRequest)
- Exception handling with GlobalExceptionHandler
- Proper HTTP status codes (200, 201, 204, 400, 404, 500)
- Urgency level calculation based on due date
- Automatic timestamp management (@PrePersist, @PreUpdate)

**Frontend**:
- Responsive HTML5 web interface
- Modern CSS3 styling with CSS variables
- Vanilla JavaScript ES6 modules
- API client (api.js) with Fetch API
- Date utilities (dateUtils.js) for calculations
- UI rendering module (ui.js)
- Main application logic (app.js)
- Toast notifications for user feedback
- Loading overlay for async operations
- Empty state messages
- Confirmation dialogs for destructive actions

**Features**:
- Create new tasks with title, description, due date
- View active tasks sorted by due date
- Edit existing tasks
- Delete tasks with confirmation
- Mark tasks as complete/incomplete (checkbox toggle)
- Archive management (view, delete selected, clear all)
- Color-coded urgency levels (visual feedback)
- Responsive design (mobile, tablet, desktop)
- XSS prevention (HTML escaping)
- SQL injection prevention (JPA parameterized queries)
- Input validation (Bean Validation API)

### Added - Phase 2: Testing (Critical)

**Tests**:
- TodoItemRepositoryTest with 9 test methods
- TodoItemServiceTest with 24 test methods using Mockito
- H2 in-memory database for testing
- TestNG configuration
- JaCoCo for code coverage

**Coverage**:
- Repository layer: Tested
- Service layer: Comprehensive testing
- Business logic: Covered
- Urgency calculation: All scenarios tested

### Added - Phase 3: Polish & Enhancements

**Responsive Design**:
- Extra small devices support (<480px)
- Mobile-first approach
- Touch device optimizations (larger tap targets)
- Tablet breakpoints (768-1024px)
- Desktop optimization (1025px+)
- Landscape orientation support
- Print styles

**Accessibility**:
- ARIA labels and roles throughout
- Skip navigation link
- Screen reader support (sr-only class)
- Semantic HTML5 structure
- Keyboard navigation
- Focus management
- High contrast mode support
- Reduced motion support
- Dark mode support (prefers-color-scheme)

### Added - Phase 4: Documentation

**Documents Created**:
- README.md - Project overview and quick start
- API_DOCUMENTATION.md - Complete REST API reference
- USER_GUIDE.md - End-user manual with examples
- PROJECT_COMPLETION_SUMMARY.md - Final status report
- PHASE_1_COMPLETE.md - Implementation details
- BUG_FIXES.md - Bug tracking and resolution
- CHANGELOG.md - This file
- Design documents (architecture, requirements, test strategy)

**Total Documentation**: ~130 pages

---

## Version History

| Version | Date | Status | Highlights |
|---------|------|--------|------------|
| 1.0.1 | 2026-01-16 | ✅ Current | Bug fixes + Enhancements |
| 1.0.0 | 2026-01-16 | ✅ Released | Initial release |

---

## Upgrade Path

### From 1.0.0 to 1.0.1

**Breaking Changes**: None  
**Database Changes**: None  
**Configuration Changes**: None

**Steps**:
1. Stop the application
2. Replace the JAR file with new version
3. Restart the application
4. Clear browser cache (Ctrl+Shift+R)

No data migration needed. Database schema is compatible.

---

## Deprecations

No deprecations in current version.

---

## Security Updates

### Version 1.0.1
- No security updates (no vulnerabilities found)

### Version 1.0.0
- Initial security measures implemented:
  - XSS prevention via HTML escaping
  - SQL injection prevention via JPA
  - Input validation
  - CORS configuration

---

## Known Issues

### Version 1.0.1
No known critical issues.

### Minor Issues (Low Priority)
- None currently reported

---

## Planned Features (Future Releases)

### Version 1.1.0 (Planned)
- Export tasks to CSV/JSON
- Import tasks from file
- Task search and filtering
- Task categories/tags
- Dark mode toggle (manual)

### Version 1.2.0 (Planned)
- Recurring tasks
- Task priorities
- Statistics dashboard
- Task notes with rich text

### Version 2.0.0 (Future)
- Multi-user support
- Authentication and authorization
- Task sharing
- Collaboration features
- Mobile apps (iOS/Android)

---

## Contributing

This is a learning project. Contributions are welcome!

To suggest features or report bugs:
1. Review existing documentation
2. Check known issues
3. Create a detailed description
4. Include reproduction steps if applicable

---

## Support

For questions or issues:
- Check the USER_GUIDE.md
- Review API_DOCUMENTATION.md
- Examine the design documents
- Check this CHANGELOG for known issues

---

**Maintained by**: vkvish19  
**Project**: Todo List Application  
**License**: MIT  
**Last Updated**: January 16, 2026

