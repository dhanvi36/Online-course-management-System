# Implementation Plan: LearnHub Frontend Redesign

## Overview

Rewrite `style.css` with the full design system (tokens, components, toast CSS), then rewrite all 10 Thymeleaf templates in-place. Every HTML task depends on `style.css` being complete first; the 10 HTML rewrites are then independent of each other and can run in parallel. No new build tools, bundlers, or frameworks are introduced.

---

## Tasks

- [ ] 1. Rewrite `style.css` — full design system
  - [ ] 1.1 Add Google Fonts `@import` and `:root` design tokens
    - Place `@import` for Inter (400/500/600/700) and Poppins (600/700) with `display=swap` as the very first rule in `style.css`
    - Define all 12 color tokens, 7 typography tokens, 4 border-radius tokens, 3 shadow tokens, and 2 transition tokens on `:root` exactly as specified in the design
    - Apply `box-sizing: border-box` on `*`, set `font-family: var(--font-family)` on `body`, set `background: var(--color-bg)`, `color: var(--color-text-primary)`, `margin: 0`
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7_

  - [ ] 1.2 Add layout, navbar, and auth component CSS
    - Implement `.page-wrapper` (`max-width: 1280px`, centered, `padding: 2rem 1.5rem`; mobile `1rem`)
    - Implement `.navbar`, `.navbar__inner`, `.navbar__brand`, `.navbar__links`, `.navbar__link`, `.navbar__link--active`, `.navbar__right`, hamburger toggle (`#nav-toggle`) visible only at ≤768px
    - Implement `.auth-bg` (full-viewport gradient using `--color-primary` → `--color-primary-light`), `.auth-card` (centered, `max-width: 420px`, `--shadow-lg`, `--radius-xl`), `.auth-logo`, `.auth-heading`, `.auth-link`
    - _Requirements: 2.1, 2.2, 2.3, 3.2, 3.3, 3.5, 3.6, 3.8, 14.1, 14.2_

  - [ ] 1.3 Add form, button, stat-card, grid, and badge CSS
    - Implement `.form-group`, `.form-label`, `.form-input` (full-width, `--radius-md` border, focus `2px solid var(--color-accent)` outline with `outline-offset: 2px`), `.form-input--inline` (transparent bg, accent border on focus), `.form-panel`, `.form-panel__title`
    - Implement `.btn`, `.btn--primary`, `.btn--success`, `.btn--danger`, `.btn--ghost`, `.btn--full`, `.btn--sm` with hover `transform: translateY(-2px)` and `--shadow-md` lift on colored variants
    - Implement `.grid-stats` (`display: grid`, `auto-fit / minmax(200px, 1fr)`, `gap: 1.5rem`), `.stat-card`, `.stat-card__icon`, `.stat-card__value`, `.stat-card__label`
    - Implement `.badge`, `.badge--student` (blue `#3b82f6`), `.badge--admin` (purple `#7c3aed`) with `--radius-xl` and `--font-size-sm`
    - _Requirements: 2.6, 2.7, 2.8, 2.9, 4.3, 4.5, 4.6, 5.3, 5.4, 5.7, 11.3, 14.3, 14.4, 15.3_

  - [ ] 1.4 Add data-table, empty-state, and toast CSS
    - Implement `.table-wrapper` (`border-radius: var(--radius-lg)`, `--shadow-md`, `overflow: hidden`; `overflow-x: auto` at ≤767px), `.data-table` (`width: 100%`, `border-collapse: collapse`, no `border` attribute), `thead th` (dark bg, uppercase, `--font-size-sm`), `tbody td` (padding, `--color-border` bottom border), `tr:nth-child(even)` alternating bg, `tr:hover` blue tint transition
    - Implement `.empty-state` (centered text, muted color, padding)
    - Implement `.toast-container` (fixed top-right, `z-index ≥ 9000`, flex column, `gap: 0.5rem`), `.toast` (`role="alert"` support, `min-width: 220px`, `--radius-md`, `--shadow-md`, white text, `@keyframes slideInRight` animation 200–400ms), `.toast--success`, `.toast--error`, `.toast--info`
    - _Requirements: 1.8, 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 6.7, 6.8, 13.1, 13.2, 13.3_

  - [ ]* 1.5 Write property tests for `showToast` (Properties 1–3)
    - Set up **fast-check** + **jsdom** test environment (e.g., `npm init` in a `test/` directory, install `fast-check`, `jsdom`)
    - **Property 1: showToast creates a correctly-typed toast element** — for any non-empty message and valid type in `["success","error","info"]`, exactly one `.toast.toast--{type}[role="alert"]` with matching text is appended
    - **Validates: Requirements 13.5, 7.6, 8.9, 12.4**
    - **Property 2: showToast falls back to "info" for unrecognized types** — for any string not in the valid set, the appended toast carries `toast--info`
    - **Validates: Requirements 13.7**
    - **Property 3: showToast stacks toasts independently** — for any sequence of 1–5 calls, `#toast-container` has exactly N children with independent message text
    - **Validates: Requirements 13.6**

  - [ ]* 1.6 Write property test for role badge rendering (Property 5)
    - Extract the `renderRoleBadge(role)` logic into a testable pure function
    - **Property 5: Role badge rendering is correct for all role strings** — `ROLE_STUDENT` → `.badge--student` + "Student"; `ROLE_ADMIN` → `.badge--admin` + "Admin"; any other string → `.badge--student` fallback
    - **Validates: Requirements 11.3**

- [ ] 2. Checkpoint — `style.css` complete
  - Verify `style.css` begins with `@import`, `:root` block contains all required tokens, no hardcoded hex values appear outside `:root`, all component classes are present.
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 3. Rewrite authentication pages
  - [ ] 3.1 Rewrite `login.html`
    - Replace body content with `.auth-bg` → `.auth-card` layout
    - Add `.auth-logo` "LearnHub" brand heading, `.auth-heading` "Welcome back"
    - Wrap each field in `.form-group`; add `<label class="form-label" for="username">Email</label>` and `<label class="form-label" for="password">Password</label>`; add `class="form-input"` and `id` attributes to inputs
    - Add `class="btn btn--primary btn--full"` to submit button
    - Add "New here? Register" `<a>` link styled with `var(--color-accent)` beneath the form
    - **Preserve:** `method="post"`, `action="/login"`, `name="username"`, `name="password"`, all Thymeleaf `th:` attributes
    - _Requirements: 2.1, 2.2, 2.3, 2.5, 2.6, 2.7, 2.8, 2.10, 2.11, 2.12, 2.13, 15.2, 16.1–16.4_

  - [ ] 3.2 Rewrite `register.html`
    - Apply same `.auth-bg` / `.auth-card` structure as `login.html`
    - Change heading to "Create your account"
    - Add labels for name, email, password, role fields; apply `.form-group` / `.form-input` / `.form-label` to each
    - Replace `alert("Registration Successful")` with `showToast("Registration successful!", "success")`
    - Inject the canonical `showToast` `<script>` block (from design Section 9) before `</body>`
    - **Preserve:** `id="registerForm"`, all field `id` and `name` attributes, `fetch` POST to `/users`, `window.location="/login"` after success
    - _Requirements: 2.1–2.13, 13.5, 15.2, 16.1–16.5_

- [ ] 4. Rewrite dashboard pages
  - [ ] 4.1 Rewrite `student-dashboard.html`
    - Add navbar markup with student links (Dashboard active, Browse Courses `/courses-page`, My Enrollments `/my-enrollments`, Profile `/profile`) and logout `<form action="/logout" method="post">`
    - Replace `.stats` / `.card` markup with `.grid-stats` / three `.stat-card` structure; add inline SVG icons (`aria-hidden="true"`); move numeric count to `<span class="stat-card__value" id="courseCount">` and `<span class="stat-card__value" id="myEnrollments">`
    - Wrap three action buttons (Browse Courses, My Enrollments, Profile) in `.btn-group`; apply `class="btn btn--primary"`
    - Wrap page body content in `.page-wrapper`; add hamburger toggle `<script>` block (3 lines)
    - Add try-catch around `loadStats()` `fetch` calls so failures set stat card to `"0"` and do not throw
    - Remove standalone logout form (moved to navbar)
    - **Preserve:** `fetch("/courses/count")`, `fetch("/enrollments/my-count")`, `loadStats()` name and core logic, `id="courseCount"`, `id="myEnrollments"`
    - _Requirements: 3.1–3.8, 4.1–4.8, 14.1–14.5, 15.3–15.5, 16.1–16.6_

  - [ ] 4.2 Rewrite `admin-dashboard.html`
    - Add navbar markup with admin links (Dashboard active, Manage Courses `/manage-courses`, All Users `/all-users`, All Enrollments `/all-enrollments`) and logout form
    - Replace stat markup with `.grid-stats` / three `.stat-card` elements; add SVG icons; preserve `id="usersCount"`, `id="coursesCount"`, `id="enrollmentsCount"` on value `<span>` elements
    - Wrap three action buttons (Manage Courses, View Users, View Enrollments) with `class="btn btn--primary"`
    - Add try-catch around all three `fetch` calls in `loadStats()`
    - **Preserve:** `fetch("/users/count")`, `fetch("/courses/count")`, `fetch("/enrollments/count")`, `loadStats()`, all three `id` attributes
    - _Requirements: 3.1–3.8, 5.1–5.7, 14.1–14.5, 15.3–15.4, 16.1–16.6_

  - [ ]* 4.3 Write property test for API failure behavior (Property 4)
    - Mock `fetch` to fail with the four failure modes: `networkError`, `"404"`, `"500"`, `"503"`
    - **Property 4: API failure shows zero, no uncaught error** — for any failure mode, each stat card element displays `"0"` and `window.onerror` is not triggered
    - **Validates: Requirements 4.8**

- [ ] 5. Checkpoint — dashboards complete
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 6. Rewrite table pages (student)
  - [ ] 6.1 Rewrite `courses.html`
    - Add navbar (student, Browse Courses active)
    - Add `<h1>Browse Courses</h1>` using `var(--font-size-2xl)`
    - Remove `border="1"` from `<table>`; add `class="data-table"` and `aria-label="Available Courses"`; wrap in `<div class="table-wrapper">`
    - Remove visible `<th>ID</th>` column header; keep `course.id` used only in the JS `enroll(course.id)` call
    - Style Enroll button: `class="btn btn--success btn--sm"`
    - Replace `alert("Enrolled Successfully")` with `showToast("Enrolled successfully!", "success")`
    - Add empty-state rendering when `rows === ""`: render a `.empty-state` message "You're enrolled in all available courses!"
    - Inject `showToast` `<script>` block before `</body>`
    - **Preserve:** `enroll(courseId)`, `loadCourses()`, both `fetch()` calls, `id="courseTable"`
    - _Requirements: 7.1–7.7, 13.5, 15.6, 16.1–16.6_

  - [ ] 6.2 Rewrite `my-enrollments.html`
    - Add navbar (student, My Enrollments active)
    - Add `<h1>My Enrollments</h1>`
    - Remove `border="1"`; add `.data-table` + `.table-wrapper`; add `aria-label="My Enrollments"`
    - Remove visible `<th>ID</th>` column from rendered rows (JS reads `e.id` from JSON object, not from DOM)
    - Style Unenroll button: `class="btn btn--danger btn--sm"`
    - Add empty-state when `rows === ""`: "You haven't enrolled in any courses yet." with a link to `/courses-page` styled with `var(--color-accent)`
    - **Preserve:** `id="enrollmentTable"`, `loadEnrollments()`, `deleteEnrollment(id)`, `fetch("/enrollments")`, `fetch("/enrollments/"+id, {method:"DELETE"})`
    - _Requirements: 9.1–9.5, 15.6, 16.1–16.6_

- [ ] 7. Rewrite table pages (admin)
  - [ ] 7.1 Rewrite `all-enrollments.html`
    - Add navbar (admin, All Enrollments active)
    - Add `<h1>All Enrollments</h1>`
    - Add summary count badge above table: `<div class="summary-badge">Total: <span id="enrollmentCount">Loading…</span></div>` populated after fetch resolves
    - Remove `border="1"`; add `.data-table` + `.table-wrapper`; add `aria-label="All Enrollments"`
    - **Preserve:** `id="enrollmentTable"`, `loadEnrollments()`, `fetch("/enrollments")`
    - _Requirements: 10.1–10.4, 15.6, 16.1–16.6_

  - [ ] 7.2 Rewrite `all-users.html`
    - Add navbar (admin, All Users active)
    - Add `<h1>All Users</h1>`
    - Remove `border="1"`; add `.data-table` + `.table-wrapper`; add `aria-label="All Users"`
    - Update the JS template-literal in `loadUsers()` to emit role badge HTML: `<span class="badge ${badgeClass}">${badgeText}</span>` using `badgeClass = user.role === 'ROLE_ADMIN' ? 'badge--admin' : 'badge--student'`
    - **Preserve:** `id="userTable"`, `loadUsers()`, `fetch("/users")`
    - _Requirements: 11.1–11.4, 15.6, 16.1–16.6_

  - [ ] 7.3 Rewrite `manage-courses.html`
    - Add navbar (admin, Manage Courses active)
    - Add `<h1>Manage Courses</h1>`
    - Wrap add-course inputs in `.form-panel`; add `<h2 class="form-panel__title">Add New Course</h2>`; wrap each input in `.form-group` with `<label class="form-label">`; apply `.form-input`
    - Remove `border="1"` from table; add `.data-table` + `.table-wrapper`; add `aria-label="Course List"`
    - Inline-edit inputs in table rows get `class="form-input--inline"`
    - Style Update button: `class="btn btn--primary btn--sm"`; Delete button: `class="btn btn--danger btn--sm"`
    - Replace `alert("Course Updated")` with `showToast("Course updated!", "success")`
    - Inject `showToast` `<script>` block before `</body>`
    - **Preserve:** `id="title"`, `id="description"`, `id="courseTable"`, all four JS functions (`addCourse`, `updateCourse`, `deleteCourse`, `loadCourses`), all fetch calls
    - _Requirements: 8.1–8.9, 13.5, 15.3, 15.6, 16.1–16.6_

- [ ] 8. Rewrite `profile.html`
  - [ ] 8.1 Rewrite `profile.html`
    - Add navbar (student, Profile active)
    - Add `<h1>My Profile</h1>`
    - Replace `.container` with `.form-panel` (centered, `max-width: 560px`); add `<h2 class="form-panel__title">My Profile</h2>`; wrap each input in `.form-group` with `<label class="form-label">`; apply `.form-input`
    - Add `class="btn btn--primary btn--full"` to Update Profile button
    - Replace `alert("Profile Updated Successfully")` with `showToast("Profile updated successfully!", "success")`; keep `alert()` as fallback if `showToast` is unavailable
    - Inject `showToast` `<script>` block before `</body>`
    - **Preserve:** `id="name"`, `id="email"`, `id="password"`, `loadProfile()`, `updateProfile()`, both `fetch()` calls, `currentUser` variable
    - _Requirements: 12.1–12.6, 13.5, 15.2, 15.3, 16.1–16.6_

- [ ] 9. Final checkpoint — all pages complete
  - Ensure all tests pass, ask the user if questions arise.
  - Verify smoke-test checklist: no `border="1"` remains on any `<table>`, every authenticated page has exactly one `.navbar`, all JS-referenced `id` attributes are present, `style.css` opens with `@import`.

---

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- All HTML rewrites are purely cosmetic — no `th:`, `sec:`, `action`, `method`, `name`, or `fetch()` call may be altered
- The canonical `showToast` script block (design Section 9) must be identical across all four pages that use it (`courses.html`, `manage-courses.html`, `profile.html`, `register.html`)
- Property tests (Tasks 1.5, 1.6, 4.3) use **fast-check** + **jsdom**; minimum 100 iterations per property
- Tasks 3.1 and 3.2 (auth pages), tasks 6.1 and 6.2 (student table pages), and tasks 7.1–7.3 (admin table pages) are mutually independent once Task 1 is complete
- Checkpoints in Tasks 2, 5, and 9 are gates to validate the prior group before continuing

## Task Dependency Graph

```json
{
  "waves": [
    { "id": 0, "tasks": ["1.1"] },
    { "id": 1, "tasks": ["1.2"] },
    { "id": 2, "tasks": ["1.3"] },
    { "id": 3, "tasks": ["1.4"] },
    { "id": 4, "tasks": ["1.5", "1.6", "3.1", "3.2", "4.1", "4.2", "6.1", "6.2", "7.1", "7.2", "7.3", "8.1"] },
    { "id": 5, "tasks": ["4.3"] }
  ]
}
```
