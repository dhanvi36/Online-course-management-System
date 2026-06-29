# Design Document — LearnHub Frontend Redesign

## Overview

The LearnHub frontend redesign transforms ten plain Thymeleaf HTML templates and a minimal `style.css` into a cohesive, modern SaaS-style UI. The approach is purely cosmetic at the HTTP boundary: every Spring Security form binding, every Thymeleaf `th:`/`sec:` attribute, every `fetch()` URL and body, and every HTML `id` used by JavaScript is preserved exactly. Only structure, class names, markup decoration, and CSS change.

The design system is delivered through a single rewritten `style.css` file that houses CSS custom properties (tokens), global resets, component classes, and the `showToast` JavaScript utility. All ten pages are rewritten in-place using those shared classes, adding semantic HTML structure (labels, nav, svg icons) without altering backend-facing attributes.

**Research notes**

- Google Fonts Inter (400/500/600/700) and Poppins (600/700) are loaded via a single `@import` at the top of `style.css`. Subsetting is handled by Google's `display=swap` parameter to avoid FOIT.
- CSS Grid `auto-fit / minmax` is used for stat-card rows so the layout collapses naturally at any breakpoint without explicit media queries for the card count.
- The toast system is implemented as an immediately-invoked JS block inside `style.css` is not possible (CSS files cannot contain executable JS), so `showToast` is declared in a `<script>` block inside a shared HTML fragment comment pattern. The practical solution for Thymeleaf without fragments is to inline the `showToast` function at the bottom of each page that needs it — keeping it DRY by documenting it as the canonical snippet.
- Spring Security CSRF token is already handled by Thymeleaf's form POST processing; the logout `<form>` does not need modification.

---

## Architecture

The redesign follows a **single CSS file + per-page HTML** pattern. There is no new build tool, bundler, or JS framework introduced.

```
style.css
  ├── @import Google Fonts
  ├── :root  (design tokens)
  ├── Reset / base
  ├── Layout (.page-wrapper, .grid-stats)
  ├── Navbar (.navbar, .navbar__brand, .navbar__links, .navbar__logout)
  ├── Auth (.auth-bg, .auth-card, .auth-logo)
  ├── Stat cards (.stat-card)
  ├── Buttons (.btn, .btn--primary, .btn--success, .btn--danger, .btn--ghost)
  ├── Forms (.form-panel, .form-group, .form-label, .form-input)
  ├── Data tables (.table-wrapper, .data-table)
  ├── Badge pills (.badge, .badge--student, .badge--admin)
  ├── Toast system (.toast-container, .toast, .toast--success, .toast--error, .toast--info)
  ├── Empty state (.empty-state)
  └── Responsive overrides (@media ≤768px)
```

```
templates/
  login.html           → auth layout, form with labels, showToast not needed
  register.html        → auth layout, form with labels, showToast for registration
  student-dashboard.html → navbar (student links), stat cards, action buttons
  admin-dashboard.html   → navbar (admin links), stat cards, action buttons
  courses.html         → navbar (student), data table, enroll buttons, showToast
  manage-courses.html  → navbar (admin), form panel, data table, showToast
  my-enrollments.html  → navbar (student), data table, unenroll buttons, empty state
  all-enrollments.html → navbar (admin), summary badge, data table
  all-users.html       → navbar (admin), data table, role badge pills
  profile.html         → navbar (student), form panel, showToast
```

---

## Components and Interfaces

### 1. CSS Token Layer (`:root`)

All design decisions are expressed as custom properties. No color, spacing, or shadow value appears hardcoded anywhere outside `:root`.

```css
:root {
  /* Colors */
  --color-primary:        #0f172a;
  --color-primary-light:  #1e293b;
  --color-accent:         #3b82f6;
  --color-accent-hover:   #2563eb;
  --color-surface:        #ffffff;
  --color-bg:             #f1f5f9;
  --color-text-primary:   #0f172a;
  --color-text-secondary: #64748b;
  --color-border:         #e2e8f0;
  --color-success:        #10b981;
  --color-danger:         #ef4444;
  --color-warning:        #f59e0b;

  /* Typography */
  --font-family:    'Inter', 'Poppins', sans-serif;
  --font-size-sm:   0.875rem;
  --font-size-base: 1rem;
  --font-size-lg:   1.125rem;
  --font-size-xl:   1.25rem;
  --font-size-2xl:  1.5rem;
  --font-size-3xl:  1.875rem;

  /* Border radius */
  --radius-sm: 0.375rem;
  --radius-md: 0.5rem;
  --radius-lg: 0.75rem;
  --radius-xl: 1rem;

  /* Shadows */
  --shadow-sm: 0 1px 2px rgba(0,0,0,0.06);
  --shadow-md: 0 4px 6px rgba(0,0,0,0.08);
  --shadow-lg: 0 10px 25px rgba(0,0,0,0.12);

  /* Transitions */
  --transition-fast: 150ms ease;
  --transition-base: 250ms ease;
}
```

### 2. Navbar Component

Present on all eight authenticated pages. Each page hardcodes its own role-appropriate link set (no Thymeleaf fragment needed; the logout form is duplicated per page as it already is).

```
.navbar
  ├── .navbar__inner (.page-wrapper width constraint)
  │     ├── .navbar__brand  → "LearnHub" text (left)
  │     ├── .navbar__links  → <a> tags, .active on current page (center/right)
  │     └── .navbar__right
  │           └── <form action="/logout" method="post"> → .btn.btn--ghost logout button
  └── hamburger toggle (#nav-toggle) shown only on mobile
```

**Active state:** The link matching the current page gets class `navbar__link--active` (font-weight 700, 2px solid white underline). This is hardcoded in each template.

**Mobile:** At ≤768px the `.navbar__links` collapses to `display:none`. The hamburger button (`#nav-toggle`) toggles class `.navbar--open` on `.navbar`, which sets `.navbar__links { display:flex; flex-direction:column }`. Toggle logic: one `<script>` block per page (3 lines).

### 3. Auth Page Layout

```
<body class="auth-bg">           /* full-viewport gradient: --color-primary → --color-primary-light */
  <div class="auth-card">        /* centered white card, max-width 420px */
    <div class="auth-logo">LearnHub</div>
    <h1 class="auth-heading">…</h1>
    <form …>
      <div class="form-group">
        <label class="form-label" for="…">…</label>
        <input class="form-input" id="…" name="…" …>
      </div>
      …
      <button class="btn btn--primary btn--full">…</button>
    </form>
    <p class="auth-link">…</p>
  </div>
</body>
```

The `form` `action`, `method`, and all `name` attributes are unchanged.

### 4. Stat Card Component

```html
<div class="grid-stats">
  <div class="stat-card">
    <svg aria-hidden="true" class="stat-card__icon">…</svg>
    <span class="stat-card__value" id="courseCount">0</span>
    <span class="stat-card__label">Available Courses</span>
  </div>
  …
</div>
```

The `id` attributes (`courseCount`, `myEnrollments`, `usersCount`, `coursesCount`, `enrollmentsCount`) are preserved on the value `<span>` — the existing JS reads `.innerText` on those IDs, which works whether the element is `<h2>` or `<span>`.

Icons: inline SVG, `aria-hidden="true"`. Student dashboard: book icon + list icon. Admin dashboard: users icon + book icon + list icon.

### 5. Button System

```css
.btn               /* base: cursor pointer, font-family, font-weight 600, letter-spacing */
.btn--primary      /* accent bg, white text, accent-hover on :hover */
.btn--success      /* color-success bg */
.btn--danger       /* color-danger bg */
.btn--ghost        /* transparent bg, white text, rgba(255,255,255,0.1) on hover */
.btn--full         /* width: 100% */
.btn--sm           /* smaller padding for table action buttons */
```

Hover on `.btn--primary`, `.btn--success`, `.btn--danger` also applies `transform: translateY(-2px)` and `box-shadow: var(--shadow-md)`.

### 6. Form Panel Component

Used on `manage-courses.html` and `profile.html`.

```html
<div class="form-panel">
  <h2 class="form-panel__title">Add New Course</h2>
  <div class="form-group">
    <label class="form-label" for="title">Course Title</label>
    <input class="form-input" id="title" …>
  </div>
  …
  <button class="btn btn--primary" onclick="addCourse()">Add Course</button>
</div>
```

The inline-edit inputs inside the data table on `manage-courses.html` use `.form-input--inline`: transparent background, no visible border by default, `border: 1px solid var(--color-accent)` on `:focus`.

### 7. Data Table Component

```html
<div class="table-wrapper">
  <table class="data-table" aria-label="All Courses">
    <thead>
      <tr><th>Title</th><th>Description</th><th>Action</th></tr>
    </thead>
    <tbody id="courseTable"></tbody>
  </table>
</div>
```

The `border="1"` attribute is removed. Borders come from CSS only. The `.table-wrapper` provides `border-radius: var(--radius-lg)`, `box-shadow: var(--shadow-md)`, and `overflow: hidden` for clipped rounded corners. On mobile, `overflow-x: auto` enables horizontal scrolling.

### 8. Role Badge Component

```css
.badge            /* pill shape, font-size-sm, radius-xl, padding 0.25rem 0.75rem */
.badge--student   /* blue background (#3b82f6), white text */
.badge--admin     /* purple background (#7c3aed), white text */
```

The JS in `all-users.html` template-literal row builder is updated to emit:
```js
const badgeClass = user.role === 'ROLE_ADMIN' ? 'badge--admin' : 'badge--student';
const badgeText  = user.role === 'ROLE_ADMIN' ? 'Admin' : 'Student';
`<td><span class="badge ${badgeClass}">${badgeText}</span></td>`
```
The `fetch("/users")` call and `loadUsers()` function body are otherwise untouched.

### 9. Toast Notification System

`showToast` is a globally-scoped JS function. Because `style.css` cannot contain JS, the canonical implementation lives as a `<script>` block inside each page that uses it (`courses.html`, `manage-courses.html`, `profile.html`, `register.html`). The function and the `.toast-container` injection are identical across all pages — documented here as the single source of truth.

```js
// Injected once per page that needs toasts
(function () {
  let container = document.getElementById('toast-container');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toast-container';
    container.className = 'toast-container';
    document.body.appendChild(container);
  }

  window.showToast = function (message, type) {
    const validTypes = ['success', 'error', 'info'];
    const resolvedType = validTypes.includes(type) ? type : 'info';

    if (container.children.length >= 5) {
      container.removeChild(container.firstElementChild);
    }

    const toast = document.createElement('div');
    toast.className = `toast toast--${resolvedType}`;
    toast.setAttribute('role', 'alert');
    toast.textContent = message;
    container.appendChild(toast);

    setTimeout(() => {
      if (toast.parentNode) toast.parentNode.removeChild(toast);
    }, 3000);
  };
})();
```

CSS positions `.toast-container` fixed top-right, stacks toasts with `gap: 0.5rem`. `.toast` slides in via `@keyframes slideInRight`.

---

## Data Models

No new data models are introduced. The design consumes the same JSON shapes already returned by the Spring Boot API:

| Endpoint | Shape used in JS |
|---|---|
| `GET /courses` | `[{ id, title, description }]` |
| `GET /enrollments` | `[{ id, course: { id, title }, user: { name }, enrollmentDate }]` |
| `GET /users` | `[{ id, name, email, role }]` |
| `GET /users/me` | `{ id, name, email }` |
| `GET /courses/count` | number |
| `GET /enrollments/count` | number |
| `GET /enrollments/my-count` | number |
| `GET /users/count` | number |

The JS template-literal row builders in each page read the same fields. The only structural change is the role badge rendering described in Component 8.

---

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

PBT applies narrowly here: most of the redesign is CSS/HTML structure (suitable for smoke and example-based tests), but the `showToast` JavaScript function and the role-badge rendering logic are pure functions with clear input/output behavior where property-based testing provides meaningful coverage.

### Property 1: showToast creates a correctly-typed toast element

*For any* non-empty message string and any value in `["success", "error", "info"]`, calling `showToast(message, type)` must append exactly one `.toast` element to `#toast-container` with the class `toast--{type}` and `role="alert"`.

**Validates: Requirements 13.5, 7.6, 8.9, 12.4**

### Property 2: showToast falls back to "info" for unrecognized types

*For any* unrecognized type string (any string not in `["success", "error", "info"]`), calling `showToast(message, type)` must produce a toast element with class `toast--info` rather than `toast--{type}`.

**Validates: Requirements 13.7**

### Property 3: showToast stacks toasts independently

*For any* sequence of N calls to `showToast` (where 1 ≤ N ≤ 5), the `#toast-container` must contain exactly N child `.toast` elements immediately after all calls, each with its own message text, with no toast affecting another.

**Validates: Requirements 13.6**

### Property 4: API failure in loadStats shows zero, no uncaught error

*For any* combination of fetch failure modes for `/courses/count` or `/enrollments/my-count` (network rejection, non-OK HTTP status), the corresponding stat-card element (`#courseCount`, `#myEnrollments`, `#usersCount`, `#coursesCount`, `#enrollmentsCount`) must display `"0"` and no uncaught JavaScript error must propagate to `window.onerror`.

**Validates: Requirements 4.8**

### Property 5: Role badge rendering is correct for all role strings

*For any* user object with a `role` field equal to `"ROLE_STUDENT"`, the rendered table cell must contain a `<span>` with class `badge--student` and text `"Student"`. *For any* user object with role `"ROLE_ADMIN"`, the rendered cell must contain class `badge--admin` and text `"Admin"`. *For any* other role string, the rendered cell must fall back to `badge--student` styling.

**Validates: Requirements 11.3**

---

## Error Handling

| Scenario | Handling |
|---|---|
| `fetch()` rejects (network down) | Wrap existing `loadStats()` / `loadCourses()` / `loadEnrollments()` / `loadUsers()` calls in try-catch; stat cards default to `0`, tables show empty state message |
| `fetch()` returns non-OK status | Same try-catch; same defaults |
| `showToast` called with null message | Render empty string in toast — no crash |
| `showToast` called with unknown type | Silently fall back to `"info"` style (Property 2) |
| >5 toasts queued simultaneously | Oldest toast is evicted before appending the new one |
| Inline-edit input empty on Update | Existing `updateCourse(id)` already sends empty string to API — no change to that behavior; the design does not add new validation |

The error-handling additions (try-catch around fetch in stat loaders) are the only JS changes outside of the showToast injection and the badge rendering template literal.

---

## Testing Strategy

This feature is primarily a UI/CSS redesign. The dominant testing approach is example-based (rendering checks) and structural (smoke tests verifying design token presence). Property-based testing applies to the two pure-JS utility behaviors identified in the Correctness Properties section.

### Smoke Tests (structural checks)

Verify these facts about the shipped files using a CSS parser or simple string search:

- `style.css` contains a `:root` block defining all 12 color tokens, all 7 typography tokens, all shadow/radius/transition tokens.
- `style.css` begins with `@import` for Google Fonts (Inter + Poppins).
- No template contains `border="1"` on a `<table>` element.
- Each authenticated template contains exactly one `.navbar` element.
- Each template's `<form>` `action`, `method`, and `input` `name` attributes match the original values.
- Each template's JS-referenced `id` attributes (`courseCount`, `myEnrollments`, `usersCount`, `coursesCount`, `enrollmentsCount`, `courseTable`, `enrollmentTable`, `userTable`, `title`, `description`, `name`, `email`, `password`) are present.

### Example-Based Tests (page rendering)

Using a headless browser (e.g., Playwright or plain DOM via jsdom):

- Auth pages: card is horizontally and vertically centered; gradient background covers full viewport; labels are associated with inputs via `for`/`id`.
- Navbar: `.navbar` has background `#0f172a`; logout button exists; active link has `font-weight: 700`.
- Mobile (viewport 375px): navbar hamburger visible, links hidden; stat cards stack vertically; buttons are full-width.
- Empty state: `courses.html` with zero unenrolled courses shows `.empty-state` text.
- Summary badge: `all-enrollments.html` shows count badge populated after fetch resolves.
- Toast auto-dismiss: after 3100ms, a triggered toast element is removed from DOM.

### Property-Based Tests

Library: **fast-check** (JavaScript, runs in Node with jsdom for DOM manipulation).
Minimum 100 iterations per property.

**Property 1 test** — `Feature: frontend-redesign, Property 1: showToast creates correctly-typed toast`
```
fc.property(fc.string({ minLength: 1 }), fc.constantFrom('success', 'error', 'info'), (msg, type) => {
  showToast(msg, type);
  const toasts = container.querySelectorAll(`.toast--${type}`);
  return [...toasts].some(t => t.textContent === msg && t.getAttribute('role') === 'alert');
});
```

**Property 2 test** — `Feature: frontend-redesign, Property 2: showToast falls back to info for unrecognized types`
```
fc.property(
  fc.string().filter(s => !['success','error','info'].includes(s)),
  fc.string({ minLength: 1 }),
  (type, msg) => {
    showToast(msg, type);
    const last = container.lastElementChild;
    return last.classList.contains('toast--info');
  }
);
```

**Property 3 test** — `Feature: frontend-redesign, Property 3: showToast stacks toasts independently`
```
fc.property(fc.array(fc.tuple(fc.string({minLength:1}), fc.constantFrom('success','error','info')), {minLength:1, maxLength:5}), (calls) => {
  calls.forEach(([msg, type]) => showToast(msg, type));
  return container.children.length === calls.length;
});
```

**Property 4 test** — `Feature: frontend-redesign, Property 4: API failure shows zero, no uncaught error`
```
fc.property(fc.constantFrom('networkError', '404', '500', '503'), async (failureMode) => {
  mockFetchToFail(failureMode);
  let uncaught = false;
  window.onerror = () => { uncaught = true; };
  await loadStats();
  return document.getElementById('courseCount').innerText === '0' && !uncaught;
});
```

**Property 5 test** — `Feature: frontend-redesign, Property 5: Role badge rendering correct for all role strings`
```
fc.property(fc.constantFrom('ROLE_STUDENT', 'ROLE_ADMIN'), (role) => {
  const cell = renderRoleBadge(role);
  if (role === 'ROLE_ADMIN') {
    return cell.querySelector('.badge--admin') !== null && cell.textContent.trim() === 'Admin';
  } else {
    return cell.querySelector('.badge--student') !== null && cell.textContent.trim() === 'Student';
  }
});
// Plus a separate property for arbitrary non-standard role strings falling back to badge--student
```

---

## Per-Page Breakdown of Changes

### `login.html`
- Wrap body in `<div class="auth-bg">`, center card `<div class="auth-card">`.
- Add `<div class="auth-logo">LearnHub</div>` heading.
- Add `<label class="form-label" for="username">Email</label>` and `<label for="password">Password</label>`, wrap each input in `<div class="form-group">`.
- Add `class="form-input"` to each input, add `id="username"` and `id="password"`.
- Add `class="btn btn--primary btn--full"` to submit button.
- Add "New here? Register" link styled with `var(--color-accent)`.
- **Preserve:** `method="post"`, `action="/login"`, `name="username"`, `name="password"`.

### `register.html`
- Same auth layout as login.html.
- Change heading to "Create your account".
- Add labels for name, email, password, role fields.
- Add `id` attributes to inputs where missing (`id="name"`, `id="email"`, `id="password"`, `id="role"`).
- Replace `alert("Registration Successful")` with `showToast("Registration successful!", "success")`.
- **Preserve:** `id="registerForm"`, fetch POST to `/users`, all field `id` attributes (already present), `window.location="/login"` after success.

### `student-dashboard.html`
- Add navbar markup with student links (Dashboard active, Browse Courses, My Enrollments, Profile) and logout form.
- Replace `.stats` / `.card` with `.grid-stats` / `.stat-card` structure; add SVG icons; preserve `id="courseCount"` and `id="myEnrollments"` on the value elements.
- Wrap action buttons in `.btn-group`; add `class="btn btn--primary"` to each.
- Remove standalone `<form action="/logout">` (logout moves to navbar).
- Wrap page content in `.page-wrapper`.
- Add try-catch to `loadStats()` for error handling (Requirement 4.8).
- **Preserve:** `fetch("/courses/count")`, `fetch("/enrollments/my-count")`, `loadStats()` function name and logic.

### `admin-dashboard.html`
- Add navbar markup with admin links (Dashboard active, Manage Courses, All Users, All Enrollments) and logout form.
- Replace `.stats` / `.card` with `.grid-stats` / three `.stat-card` elements; add SVG icons; preserve `id="usersCount"`, `id="coursesCount"`, `id="enrollmentsCount"`.
- Wrap action buttons with `.btn btn--primary`.
- Remove standalone logout button.
- Add try-catch to `loadStats()`.
- **Preserve:** all three `fetch()` calls and `loadStats()`.

### `courses.html`
- Add navbar (student, Browse Courses active).
- Add page heading "Browse Courses".
- Remove `border="1"` from `<table>`; add `class="data-table"` and `aria-label="Available Courses"`; wrap in `<div class="table-wrapper">`.
- Remove the `<th>ID</th>` column header from visible table (keep `course.id` used only in JS `enroll(course.id)` — it never appears in a `<td>` rendered visibly; it's passed directly to the function call).
- Style Enroll button: `class="btn btn--success btn--sm"`.
- Replace `alert("Enrolled Successfully")` with `showToast("Enrolled successfully!", "success")`.
- Add empty-state rendering when `rows === ""`.
- Inject `showToast` script block.
- **Preserve:** `enroll(courseId)`, `loadCourses()`, both `fetch()` calls, `id="courseTable"`.

### `manage-courses.html`
- Add navbar (admin, Manage Courses active).
- Wrap add-course inputs in `.form-panel` with heading "Add New Course"; add labels; apply `.form-input` and `.form-group`.
- Remove `border="1"` from `<table>`; add classes; wrap in `.table-wrapper`.
- Style Update button `btn btn--primary btn--sm`, Delete button `btn btn--danger btn--sm`.
- Inline-edit inputs get `.form-input--inline`.
- Replace `alert("Course Updated")` with `showToast("Course updated!", "success")`.
- Inject `showToast` script block.
- **Preserve:** `id="title"`, `id="description"`, `id="courseTable"`, all four JS functions, all fetch calls.

### `my-enrollments.html`
- Add navbar (student, My Enrollments active).
- Remove `border="1"`; add `.data-table` + `.table-wrapper`.
- Remove `<th>ID</th>` column from visible headers (ID is used only in `deleteEnrollment(e.id)` — keep in `<td>` as hidden via `class="visually-hidden"` or remove from display but keep the JS reference; since the JS reads `e.id` directly from the JSON, the `<td>` for ID can be omitted entirely from the rendered rows — the existing JS uses `e.id` from the JS object, not from the DOM).
- Style Unenroll button `btn btn--danger btn--sm`.
- Add empty-state when `rows === ""`.
- **Preserve:** `id="enrollmentTable"`, `loadEnrollments()`, `deleteEnrollment(id)`, `fetch("/enrollments")`, `fetch("/enrollments/"+id, {method:"DELETE"})`.

### `all-enrollments.html`
- Add navbar (admin, All Enrollments active).
- Add summary count badge above table: `<div class="summary-badge">Total: <span id="enrollmentCount">…</span></div>` populated after fetch resolves.
- Remove `border="1"`; add `.data-table` + `.table-wrapper`.
- **Preserve:** `id="enrollmentTable"`, `loadEnrollments()`, `fetch("/enrollments")`.

### `all-users.html`
- Add navbar (admin, All Users active).
- Remove `border="1"`; add `.data-table` + `.table-wrapper`.
- Update the JS template-literal in `loadUsers()` to emit role badge HTML (the `fetch()` call and outer function structure are unchanged).
- **Preserve:** `id="userTable"`, `loadUsers()`, `fetch("/users")`.

### `profile.html`
- Add navbar (student, Profile active).
- Replace `.container` with `.form-panel` (max-width 560px, centered); add labels wrapped in `.form-group`; apply `.form-input`.
- Add `class="btn btn--primary btn--full"` to Update Profile button.
- Replace `alert("Profile Updated Successfully")` with `showToast("Profile updated successfully!", "success")` with `alert()` fallback.
- Inject `showToast` script block.
- **Preserve:** `id="name"`, `id="email"`, `id="password"`, `loadProfile()`, `updateProfile()`, both `fetch()` calls, `currentUser` variable.
