# Requirements Document

## Introduction

This document describes the requirements for a complete frontend redesign of the LearnHub Online Course Management System. The system currently consists of 10 Thymeleaf HTML templates backed by a Spring Boot REST API, with minimal plain CSS styling. The redesign transforms every page into a polished, modern SaaS-style interface using a consistent design system while preserving all existing JavaScript API calls and Thymeleaf server-side integrations without modification.

---

## Glossary

- **LearnHub**: The product brand name displayed in the application header and authentication pages.
- **Design_System**: The shared set of CSS variables, typography, color palette, spacing scale, and component styles defined in `style.css` and applied to all 10 pages.
- **Page**: Any one of the 10 Thymeleaf HTML templates: `login.html`, `register.html`, `student-dashboard.html`, `admin-dashboard.html`, `courses.html`, `manage-courses.html`, `my-enrollments.html`, `all-enrollments.html`, `all-users.html`, `profile.html`.
- **Navbar**: The top navigation bar present on all authenticated pages, containing the LearnHub logo/name, the current page title, and a logout action.
- **Stat_Card**: A visual card component on dashboard pages that displays a numeric metric, a descriptive label, and an icon.
- **Auth_Page**: Either `login.html` or `register.html` — pages accessible without authentication.
- **Data_Table**: A styled HTML table component used on `courses.html`, `manage-courses.html`, `my-enrollments.html`, `all-enrollments.html`, and `all-users.html`.
- **Form_Panel**: A styled card or section containing labelled input fields and a submit action.
- **Breakpoint_Mobile**: Viewport width ≤ 768px.
- **Breakpoint_Tablet**: Viewport width between 769px and 1024px.
- **Breakpoint_Desktop**: Viewport width ≥ 1025px.
- **CSS_Variable**: A CSS custom property defined on the `:root` selector in `style.css`, used to enforce consistent theming across all pages.
- **Focus_Indicator**: A visible outline or ring style applied to interactive elements when they receive keyboard focus.
- **Thymeleaf_Integration**: Any `th:` attribute, `sec:` attribute, `action`, `method`, or server-side form binding present in the existing templates that must remain structurally unchanged.
- **API_Call**: Any `fetch()` invocation in the existing inline JavaScript that communicates with the Spring Boot REST endpoints; these must remain functionally unchanged.
- **Inline_SVG**: An SVG element embedded directly in HTML markup, used as a lightweight icon without external image dependencies.
- **Toast_Notification**: A brief, non-blocking message that appears at the edge of the screen to confirm a user action (e.g., "Enrolled successfully").
- **Hover_Transition**: A CSS `transition` property applied to interactive elements so that visual state changes (color, shadow, transform) animate smoothly on mouse-over.

---

## Requirements

---

### Requirement 1: Design System Foundation

**User Story:** As a developer, I want a single source-of-truth design token file, so that all pages share a consistent visual language and theming can be changed from one place.

#### Acceptance Criteria

1. THE Design_System SHALL define all color values as CSS_Variables on the `:root` selector, including at minimum: `--color-primary` (dark navy, e.g. `#0f172a`), `--color-primary-light` (medium navy, e.g. `#1e293b`), `--color-accent` (bright blue, e.g. `#3b82f6`), `--color-accent-hover` (darker accent on hover, e.g. `#2563eb`), `--color-surface` (white card background, e.g. `#ffffff`), `--color-bg` (page background, e.g. `#f1f5f9`), `--color-text-primary` (primary text, e.g. `#0f172a`), `--color-text-secondary` (muted text, e.g. `#64748b`), `--color-border` (subtle border, e.g. `#e2e8f0`), `--color-success` (e.g. `#10b981`), `--color-danger` (e.g. `#ef4444`), and `--color-warning` (e.g. `#f59e0b`).
2. THE Design_System SHALL define typography CSS_Variables including: `--font-family` set to `'Inter', 'Poppins', sans-serif`, `--font-size-sm` (0.875rem), `--font-size-base` (1rem), `--font-size-lg` (1.125rem), `--font-size-xl` (1.25rem), `--font-size-2xl` (1.5rem), `--font-size-3xl` (1.875rem).
3. THE Design_System SHALL define spacing CSS_Variables including: `--radius-sm` (0.375rem), `--radius-md` (0.5rem), `--radius-lg` (0.75rem), `--radius-xl` (1rem), `--shadow-sm` (`0 1px 2px rgba(0,0,0,0.06)`), `--shadow-md` (`0 4px 6px rgba(0,0,0,0.08)`), and `--shadow-lg` (`0 10px 25px rgba(0,0,0,0.12)`), where each successive shadow has a greater vertical offset, blur radius, and opacity than the previous.
4. THE Design_System SHALL define transition CSS_Variables including: `--transition-fast` (150ms ease) and `--transition-base` (250ms ease).
5. THE Design_System SHALL import the Google Fonts stylesheet for "Inter" and "Poppins" font families using a `@import` rule placed before any other CSS rules or selectors in `style.css`.
6. THE Design_System SHALL apply `var(--font-family)` as the `font-family` on the `body` element via `style.css`.
7. THE Design_System SHALL set `box-sizing: border-box` on all elements via the universal CSS selector.
8. THE Design_System SHALL remove the `border="1"` HTML attribute from the Data_Tables in `courses.html`, `all-enrollments.html`, `all-users.html`, `manage-courses.html`, and `my-enrollments.html`, replacing it with CSS-only border styling using `var(--color-border)` so borders remain visible.

---

### Requirement 2: Authentication Pages — Login and Register

**User Story:** As a visitor, I want the login and registration pages to look like a premium SaaS product, so that I feel confident the application is professional and trustworthy.

#### Acceptance Criteria

1. WHEN a visitor loads `login.html` or `register.html`, THE Auth_Page SHALL display a full-viewport gradient background using `--color-primary` and `--color-primary-light` that covers the entire visible screen with no white edges (implemented via `min-height: 100vh` and `width: 100%` on the gradient container).
2. WHEN a visitor loads `login.html` or `register.html`, THE Auth_Page SHALL display a centered card with background `var(--color-surface)`, border-radius `var(--radius-xl)`, and shadow `var(--shadow-lg)` that is vertically and horizontally centered on the page.
3. WHEN a visitor loads `login.html`, THE Auth_Page SHALL display the LearnHub brand name as a styled heading above the form in a color that achieves a minimum contrast ratio of 4.5:1 against the card's white background.
4. WHEN a visitor loads `register.html`, THE Auth_Page SHALL display a "Create your account" heading above the form.
5. THE Auth_Page SHALL render each form field with an explicit `<label>` element associated via matching `for` and `id` attributes.
6. THE Auth_Page SHALL render each form input with full-width styling within the card, `var(--radius-md)` border-radius, a `1px solid var(--color-border)` border, and `padding: 0.75rem 1rem`.
7. WHEN a form input receives keyboard focus, THE Auth_Page SHALL display a Focus_Indicator consisting of a `2px solid var(--color-accent)` outline with `outline-offset: 2px`, applied via `transition: outline 150ms ease, border-color 150ms ease`.
8. THE Auth_Page SHALL render the primary submit button with `background: var(--color-accent)`, white text, full width within the card, `var(--radius-md)` border-radius, and `padding: 0.875rem`.
9. WHEN a visitor hovers over the submit button, THE Auth_Page SHALL change the button background to `var(--color-accent-hover)` using `var(--transition-fast)`.
10. THE Auth_Page SHALL preserve the existing `method`, `action`, and `name` attributes on all form elements and inputs without modification to maintain Thymeleaf_Integration.
11. THE Auth_Page SHALL display a navigation link beneath the form (e.g., "Already have an account? Sign in" or "New here? Register") using `var(--color-accent)` link color.
12. WHILE the viewport width is ≤ 768px (Breakpoint_Mobile), THE Auth_Page SHALL remain fully legible and usable with the card occupying at least 90% of the viewport width.
13. THE Auth_Page SHALL use CSS custom properties (`--color-primary`, `--color-primary-light`, `--color-accent`, `--color-surface`, `--color-border`, `--radius-xl`, `--radius-md`, `--shadow-lg`) from the Design_System (Requirement 1) rather than hardcoded values.

---

### Requirement 3: Global Navigation Bar

**User Story:** As an authenticated user, I want a consistent top navigation bar on every page after login, so that I can understand where I am and navigate the application easily.

#### Acceptance Criteria

1. THE Navbar SHALL appear at the top of every Page except `login.html` and `register.html`.
2. THE Navbar SHALL have a background of `var(--color-primary)`, a height of at least 60px and no more than 80px, and a bottom shadow `var(--shadow-sm)`.
3. THE Navbar SHALL display the LearnHub logo text on the left side using `var(--color-surface)` text, `var(--font-size-xl)` font size, and font-weight 700.
4. WHILE a user is authenticated, THE Navbar SHALL display a logout button on the right side that submits the existing `<form action="/logout" method="post">` form to preserve Spring Security Thymeleaf_Integration.
5. WHEN a user hovers over the logout button in the Navbar, THE Navbar SHALL apply a Hover_Transition changing the button background to `rgba(255,255,255,0.1)`.
6. THE Navbar SHALL indicate the currently active page by applying `font-weight: 700` and a `2px solid var(--color-surface)` bottom border to the active navigation link.
7. THE Navbar SHALL include the following navigation links based on user role: for students — Dashboard (`/student-dashboard`), Browse Courses (`/courses-page`), My Enrollments (`/my-enrollments`), Profile (`/profile`); for admins — Dashboard (`/admin-dashboard`), Manage Courses (`/manage-courses`), All Users (`/all-users`), All Enrollments (`/all-enrollments`).
8. WHILE a viewport is at Breakpoint_Mobile, THE Navbar SHALL display a hamburger button (three horizontal bars, minimum 44×44px touch target) that toggles a vertical dropdown of navigation links so no content overflows horizontally.

---

### Requirement 4: Student Dashboard

**User Story:** As a student, I want my dashboard to show my key metrics at a glance with quick-action buttons, so that I can immediately understand my learning status and navigate to what I need.

#### Acceptance Criteria

1. WHEN a student loads `student-dashboard.html`, THE Page SHALL display a welcome heading using `var(--font-size-2xl)` or larger and `var(--color-text-primary)`, where both tokens are declared in `:root` per Requirement 1.
2. THE Page SHALL display exactly two Stat_Cards: one for "Available Courses" bound to `id="courseCount"` and one for "My Enrollments" bound to `id="myEnrollments"`, preserving the existing JavaScript API_Call that populates these IDs.
3. EACH Stat_Card SHALL contain a direct-child `<svg>` element with `aria-hidden="true"` (a book/courses icon for Available Courses; a list/check icon for My Enrollments), the numeric count in `var(--font-size-3xl)` font-weight 700 text, and the label in `var(--font-size-sm)` `var(--color-text-secondary)` text.
4. WHILE the viewport width is ≤ 768px (Breakpoint_Mobile), THE Page SHALL display the Stat_Cards stacked in a single column rather than a row.
5. THE Page SHALL display three navigation action buttons: "Browse Courses" (linking to `/courses-page`), "My Enrollments" (linking to `/my-enrollments`), and "Profile" (linking to `/profile`), each styled with `var(--color-accent)` background, white text, `var(--radius-md)` border-radius, and `var(--transition-fast)` Hover_Transition.
6. WHEN a user hovers over a navigation action button, THE Page SHALL apply a lift effect using `transform: translateY(-2px)` and deepen the shadow to `var(--shadow-md)`.
7. THE Page SHALL preserve the existing `fetch("/courses/count")` and `fetch("/enrollments/my-count")` API_Calls and the `loadStats()` function without modification.
8. IF the `fetch("/courses/count")` or `fetch("/enrollments/my-count")` API_Call fails with a network or HTTP error, THEN THE Page SHALL display `0` in the corresponding Stat_Card count and SHALL NOT throw an uncaught JavaScript error.

---

### Requirement 5: Admin Dashboard

**User Story:** As an admin, I want a dashboard that surfaces platform-wide metrics and provides quick access to all admin functions, so that I can monitor the platform and navigate to management tools efficiently.

#### Acceptance Criteria

1. WHEN an admin loads `admin-dashboard.html`, THE Page SHALL display an admin welcome heading using `var(--font-size-2xl)` or larger and `var(--color-text-primary)`.
2. THE Page SHALL display exactly three Stat_Cards: "Total Users" bound to `id="usersCount"`, "Total Courses" bound to `id="coursesCount"`, and "Total Enrollments" bound to `id="enrollmentsCount"`, preserving all existing API_Calls.
3. EACH Stat_Card SHALL contain a direct-child `<svg>` element with `aria-hidden="true"` (a users/people icon for Total Users, a book/course icon for Total Courses, a list icon for Total Enrollments), the numeric count in `var(--font-size-3xl)` font-weight 700 text, and the label in `var(--font-size-sm)` `var(--color-text-secondary)` text.
4. THE Page SHALL display three navigation action buttons: "Manage Courses" (linking to `/manage-courses`), "View Users" (linking to `/all-users`), and "View Enrollments" (linking to `/all-enrollments`), each styled with `background: var(--color-accent)`, white text, `var(--radius-md)` border-radius, `padding: 0.75rem 1.5rem`, and `transition: all var(--transition-fast)`.
5. THE Page SHALL preserve the existing `fetch("/users/count")`, `fetch("/courses/count")`, and `fetch("/enrollments/count")` API_Calls and the `loadStats()` function without modification.
6. WHILE a viewport is at Breakpoint_Mobile, THE Page SHALL stack Stat_Cards and action buttons in a single column.
7. WHEN a user hovers over a navigation action button, THE Page SHALL apply `transform: translateY(-2px)` and `box-shadow: var(--shadow-md)`.

---

### Requirement 6: Data Table Styling

**User Story:** As a user viewing any table page, I want the data tables to be clean, readable, and interactive, so that I can scan data quickly and take actions without visual clutter.

#### Acceptance Criteria

1. THE Design_System SHALL apply to all Data_Tables: `width: 100%`, `border-collapse: collapse`, no `border` HTML attribute, background `var(--color-surface)`, border-radius `var(--radius-lg)`, and `overflow: hidden`.
2. THE Design_System SHALL style table header cells (`<th>`) with: background `var(--color-primary)`, text `var(--color-surface)`, `font-size: var(--font-size-sm)`, `text-transform: uppercase`, `letter-spacing: 0.05em`, and `padding: 0.875rem 1rem`.
3. THE Design_System SHALL style table data cells (`<td>`) with: `padding: 0.875rem 1rem`, `border-bottom: 1px solid var(--color-border)`, and `font-size: var(--font-size-base)`.
4. THE Design_System SHALL apply alternating row background using `:nth-child(even)` selector with `background: var(--color-bg)`.
5. WHEN a user hovers over any table row, THE Data_Table SHALL apply a 150ms ease Hover_Transition changing the row background to a light blue tint derived from `var(--color-accent)` (e.g., `rgba(59,130,246,0.08)`).
6. THE Design_System SHALL wrap each Data_Table in a container `<div>` with `border-radius: var(--radius-lg)`, `box-shadow: var(--shadow-md)`, and `overflow: hidden` so that rounded corners are visible.
7. WHILE the viewport width is ≤ 767px (Breakpoint_Mobile), THE Data_Table container SHALL enable `overflow-x: auto` scrolling so wide tables remain accessible without breaking the layout.
8. THE Design_System SHALL declare all CSS custom properties used by Data_Table styles (`--color-primary`, `--color-surface`, `--color-border`, `--color-bg`, `--color-accent`, `--font-size-sm`, `--font-size-base`, `--radius-lg`, `--shadow-md`) in the `:root` selector in `style.css`.

---

### Requirement 7: Courses Page

**User Story:** As a student, I want the available courses page to present courses in a visually appealing, scannable way with a clear enroll action, so that I can quickly find and join courses.

#### Acceptance Criteria

1. WHEN a student loads `courses.html`, THE Page SHALL display a page heading "Browse Courses" using `var(--font-size-2xl)` and the Navbar defined in Requirement 3.
2. THE Page SHALL render available courses in a styled Data_Table with columns: Title, Description, and Action — removing the raw "ID" column from the visible display while preserving its use in JavaScript logic.
3. EACH table row SHALL display an "Enroll" button with background `var(--color-success)`, white text, `var(--radius-sm)` border-radius, and `var(--transition-fast)` Hover_Transition.
4. WHEN a user hovers over the Enroll button, THE Page SHALL darken the button background using Hover_Transition.
5. THE Page SHALL preserve the existing `enroll(courseId)` and `loadCourses()` JavaScript functions and all `fetch()` API_Calls without modification.
6. WHEN the `enroll()` function is called, THE Page SHALL replace the `alert("Enrolled Successfully")` call with a Toast_Notification displayed in the top-right corner of the screen for 3 seconds before auto-dismissing, without breaking the existing `loadCourses()` refresh logic.
7. WHEN no unenrolled courses remain, THE Page SHALL display a styled empty-state message ("You're enrolled in all available courses!") inside the table area instead of an empty table body.

---

### Requirement 8: Manage Courses Page (Admin)

**User Story:** As an admin, I want the course management page to provide a clean form for adding courses and an inline-editable table for updating and deleting courses, so that I can manage course content efficiently.

#### Acceptance Criteria

1. WHEN an admin loads `manage-courses.html`, THE Page SHALL display the Navbar and a page heading "Manage Courses".
2. THE Page SHALL display a Form_Panel card with heading "Add New Course", containing labelled inputs for "Course Title" (`id="title"`) and "Description" (`id="description"`), and an "Add Course" button styled with `var(--color-accent)` background.
3. THE Form_Panel SHALL apply the same input styling defined in Requirement 2.6 and focus state defined in Requirement 2.7.
4. THE Page SHALL display a Data_Table below the Form_Panel containing all existing courses with columns: ID, Title (inline editable input), Description (inline editable input), and Actions.
5. EACH row's inline edit inputs SHALL be styled with a transparent background and no visible border by default, displaying a border `var(--color-accent)` on focus to indicate editability.
6. EACH row SHALL display an "Update" button styled with `var(--color-accent)` background and a "Delete" button styled with `var(--color-danger)` background, both with white text and `var(--radius-sm)` border-radius.
7. WHEN a user hovers over the Update or Delete button, THE Page SHALL apply Hover_Transition darkening the respective button color.
8. THE Page SHALL preserve all existing `addCourse()`, `updateCourse(id)`, `deleteCourse(id)`, and `loadCourses()` JavaScript functions and API_Calls without modification.
9. WHEN `updateCourse()` is called, THE Page SHALL replace the `alert("Course Updated")` call with a Toast_Notification consistent with Requirement 7.6.

---

### Requirement 9: My Enrollments Page (Student)

**User Story:** As a student, I want my enrollments page to clearly show my courses with enrollment dates and provide a prominent unenroll option, so that I can manage my learning commitments easily.

#### Acceptance Criteria

1. WHEN a student loads `my-enrollments.html`, THE Page SHALL display the Navbar and a page heading "My Enrollments".
2. THE Page SHALL render enrolled courses in a styled Data_Table with columns: Course, Enrollment Date, and Action — removing the raw "ID" column from visible display while preserving its use in JavaScript logic.
3. EACH row SHALL display an "Unenroll" button styled with `var(--color-danger)` background, white text, `var(--radius-sm)` border-radius, and Hover_Transition.
4. WHEN no enrollments exist, THE Page SHALL display a styled empty-state message ("You haven't enrolled in any courses yet.") with a link to `/courses-page` styled with `var(--color-accent)`.
5. THE Page SHALL preserve the existing `loadEnrollments()` and `deleteEnrollment(id)` JavaScript functions and all API_Calls without modification.

---

### Requirement 10: All Enrollments Page (Admin)

**User Story:** As an admin, I want to see all platform enrollments in a clean, sortable-looking table, so that I can monitor student engagement across all courses.

#### Acceptance Criteria

1. WHEN an admin loads `all-enrollments.html`, THE Page SHALL display the Navbar and a page heading "All Enrollments".
2. THE Page SHALL render all enrollments in a styled Data_Table with columns: ID, Student, Course, and Date, following the Data_Table styles defined in Requirement 6.
3. THE Page SHALL display a summary count badge or label above the table that is present when the page loads and displays a loading indicator, then is populated with the total number of enrollments after the `fetch("/enrollments")` API_Call completes.
4. THE Page SHALL preserve the existing `loadEnrollments()` JavaScript function and `fetch("/enrollments")` API_Call without modification.

---

### Requirement 11: All Users Page (Admin)

**User Story:** As an admin, I want to see all registered users in a well-formatted table with role badges, so that I can quickly assess the user base composition.

#### Acceptance Criteria

1. WHEN an admin loads `all-users.html`, THE Page SHALL display the Navbar and a page heading "All Users".
2. THE Page SHALL render all users in a styled Data_Table with columns: ID, Name, Email, and Role, following the Data_Table styles defined in Requirement 6.
3. EACH user's role value SHALL be displayed as a styled badge pill: `ROLE_STUDENT` displayed as "Student" with a blue badge background, and `ROLE_ADMIN` displayed as "Admin" with a purple badge background, using `var(--radius-xl)` border-radius and `var(--font-size-sm)` text.
4. THE Page SHALL preserve the existing `loadUsers()` JavaScript function and `fetch("/users")` API_Call without modification.

---

### Requirement 12: Profile Page

**User Story:** As a user, I want my profile page to present a clean, form-driven card that makes it easy to update my name, email, and password, so that managing my account feels intuitive.

#### Acceptance Criteria

1. WHEN a user loads `profile.html`, THE Page SHALL display the Navbar and a page heading "My Profile".
2. THE Page SHALL display a centered Form_Panel card containing labelled inputs for Name (`id="name"`), Email (`id="email"`), and Password (`id="password"`), following the input styles defined in Requirement 2.6 and focus styles in Requirement 2.7.
3. THE Form_Panel SHALL display an "Update Profile" button styled with `var(--color-accent)` background, white text, `var(--radius-md)` border-radius, and `var(--transition-fast)` Hover_Transition.
4. WHEN the `updateProfile()` function completes successfully, THE Page SHALL replace the `alert("Profile Updated Successfully")` with a Toast_Notification consistent with Requirement 7.6. IF the Toast_Notification system is unavailable, THEN THE Page SHALL fall back to a browser `alert()` dialog.
5. THE Page SHALL preserve the existing `loadProfile()` and `updateProfile()` JavaScript functions and all API_Calls without modification.
6. THE Page SHALL display the Form_Panel at a maximum width of 560px, centered horizontally, with responsive full-width behavior at Breakpoint_Mobile.

---

### Requirement 13: Toast Notification System

**User Story:** As a user, I want brief non-blocking confirmation messages after I take an action, so that I know whether my action succeeded without being interrupted by a modal dialog.

#### Acceptance Criteria

1. THE Design_System SHALL define a `.toast` CSS component that is positioned fixed in the viewport, visible above all page content (z-index ≥ 9000), displayed in the top-right corner with sufficient padding, border-radius, and box-shadow for clear legibility, with a minimum width of 220px and white text color.
2. THE Design_System SHALL define `.toast--success` with `background: var(--color-success)`, `.toast--error` with `background: var(--color-danger)`, and `.toast--info` with `background: var(--color-accent)`.
3. WHEN a Toast_Notification is triggered, THE Page SHALL animate the toast into view using a CSS `slide-in` keyframe animation with a duration between 200ms and 400ms.
4. WHEN 3 seconds have elapsed after a Toast_Notification appears (with each toast's timer starting independently at the moment that toast appears), THE Page SHALL automatically remove that toast element from the DOM.
5. THE Design_System SHALL expose a reusable `showToast(message, type)` JavaScript function available as a globally callable function on any page that includes the shared stylesheet, where valid type values are `"success"`, `"error"`, and `"info"`, replacing all existing `alert()` calls in pages that have them.
6. WHILE a Toast_Notification is visible and a second action is triggered, THE Page SHALL display the new toast without removing the previous one, stacking them vertically with a gap of at least 0.5rem between consecutive toasts, with a maximum of 5 simultaneous toasts shown at once.
7. IF `showToast()` is called with an unrecognized type value, THEN THE Page SHALL display the toast using the `"info"` style as a default fallback.

---

### Requirement 14: Responsive Layout System

**User Story:** As a user on any device, I want all pages to be fully usable and visually correct regardless of my screen size, so that I can manage my courses on mobile, tablet, or desktop.

#### Acceptance Criteria

1. THE Design_System SHALL define a `.page-wrapper` layout class that applies `max-width: 1280px`, `margin: 0 auto`, and `padding: 2rem 1.5rem` for centering content on wide viewports.
2. WHILE a viewport is at Breakpoint_Mobile, THE Design_System SHALL apply `.page-wrapper` padding of `1rem` and ensure no horizontal scrollbar appears on any Page except Data_Table containers.
3. THE Design_System SHALL define a `.grid-stats` class using `display: grid`, `grid-template-columns: repeat(auto-fit, minmax(200px, 1fr))`, and `gap: 1.5rem` for Stat_Card layouts on dashboard pages.
4. THE Design_System SHALL define button base styles with `cursor: pointer`, `border: none`, `font-family: var(--font-family)`, `font-weight: 600`, and `letter-spacing: 0.025em`.
5. WHILE a viewport is at Breakpoint_Mobile, THE Page SHALL render action button groups as full-width stacked columns rather than inline rows.

---

### Requirement 15: Accessibility Standards

**User Story:** As a user with accessibility needs, I want the application to meet baseline WCAG 2.1 Level AA requirements, so that I can navigate and use all features with a keyboard or assistive technology.

#### Acceptance Criteria

1. THE Design_System SHALL ensure all text-on-background color combinations used in the application achieve a minimum contrast ratio of 4.5:1 as specified by WCAG 2.1 Level AA.
2. THE Auth_Page SHALL associate every form input with a visible `<label>` element using matching `for` and `id` attributes, replacing placeholder-only patterns.
3. THE Page SHALL ensure all interactive elements (buttons, links, inputs) receive a visible Focus_Indicator when navigated to via keyboard, with `outline` style using `var(--color-accent)` and `outline-offset: 2px`.
4. THE Page SHALL ensure all Inline_SVG icons used decoratively include `aria-hidden="true"` so that screen readers do not announce them.
5. THE Page SHALL ensure all Inline_SVG icons used as standalone actionable elements include an `aria-label` attribute describing their action.
6. THE Data_Table SHALL include a `<caption>` element or `aria-label` attribute on the `<table>` element describing the table contents for screen reader users.
7. THE Navbar logout button SHALL have descriptive text ("Logout") rather than relying solely on iconography.
8. THE Toast_Notification SHALL include `role="alert"` on the toast container element so screen readers announce the message immediately when it appears.

---

### Requirement 16: Backend Integration Preservation

**User Story:** As a developer, I want the redesigned frontend to leave all existing backend wiring completely intact, so that no server-side functionality is broken by visual changes.

#### Acceptance Criteria

1. THE Page SHALL preserve all `th:` Thymeleaf attributes where such attributes exist in the original templates without modification.
2. THE Page SHALL preserve all `sec:` Spring Security Thymeleaf attributes where such attributes exist in the original templates without modification.
3. THE Page SHALL preserve all HTML `form` `action` and `method` attributes in their original values without modification.
4. THE Page SHALL preserve all HTML `input` `name` attributes used in server-side form binding (e.g., `name="username"`, `name="password"`) without modification.
5. THE Page SHALL preserve all JavaScript `fetch()` URL strings, HTTP methods, request headers, and request body structures in their original form without modification.
6. THE Page SHALL preserve all HTML element `id` attributes that are referenced by JavaScript (`id="courseCount"`, `id="myEnrollments"`, `id="usersCount"`, `id="coursesCount"`, `id="enrollmentsCount"`, `id="courseTable"`, `id="enrollmentTable"`, `id="userTable"`, `id="title"`, `id="description"`, `id="name"`, `id="email"`, `id="password"`, `id="role"`) without modification.
7. THE Page SHALL preserve all JavaScript event listeners, `onclick` attributes, and `addEventListener` calls in their original form, EXCEPT that `alert()` calls may be replaced with `showToast()` calls per Requirement 13.
8. WHEN a `fetch()` API_Call returns an HTTP error response (status ≥ 400), THE Page SHALL call `showToast()` with type `"error"` and a human-readable message describing the failure. WHEN a `fetch()` API_Call returns a success response for a user action (enroll, unenroll, add course, update course, delete course, update profile), THE Page SHALL call `showToast()` with type `"success"`.
