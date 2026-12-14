# Lead Management — Editorial Gallery UI Redesign

## Goal
Rebuild every frontend page as a distinctive editorial workspace without changing backend behavior, routes, permissions, or data contracts. The interface should feel like a private deal desk or design gallery rather than a generic admin template.

## Art direction
- Bone and warm ivory backgrounds with near-black ink, terracotta accent, and muted olive secondary.
- Instrument Serif for display headlines, Manrope for interface text, DM Mono for labels, numbers, and metadata.
- Hairline rules, asymmetric compositions, oversized type, layered photography, and restrained rounded corners.
- Local, optimized photography of architecture, workspaces, and meeting environments. Images are decorative and use warm grading plus gradient fallbacks.

## Global system
- Replace blue admin tokens with cream, ink, terracotta, olive, and warm neutral status colors.
- Pill buttons, tactile inputs, editorial eyebrows, large serif page titles, and calm status pills.
- Shared reveal directive using IntersectionObserver with optional stagger delay.
- Respect `prefers-reduced-motion`; reveal content immediately when reduced motion is requested.
- Sticky top navigation with numbered links, mobile drawer, page scroll progress, and scroll-to-top on route change.
- No new UI dependency. Angular templates and SCSS only.

## Page designs
### Login
- Split 58/42 layout.
- Full-bleed architectural photograph with ink gradient, large serif statement, issue number, and small proof chips.
- Ivory form panel with quiet labels, strong validation, and a large ink button.
- Mobile stacks the image above the form.

### Dashboard
- Editorial split hero with greeting, date, serif headline, layered workspace photographs, and a real pipeline-value card.
- Four KPI cards with serif numerals and micro-labels.
- Pipeline composition panel with a segmented bar and status rows.
- Next-actions panel populated from `/follow-ups/my`, with due-time hierarchy and direct lead links.
- Reveal animations stagger the hero, KPIs, and analysis panels.

### Leads
- Photographic editorial header with pipeline count and call to action.
- Filter bar as a clean instrument panel.
- Spacious table with monogram, lean contact information, status, source, value, owner, and date.
- Hover treatment reveals the row; mobile keeps horizontal table scrolling.
- Pagination styled as editorial folios.

### Lead detail
- Photographic cover with monogram, large serif lead name, company, status, value, owner, and primary actions.
- Underline tab navigation.
- Overview, activity, follow-ups, and history preserve all current actions.
- Sticky side panels for assignment and status changes.
- Activity and follow-up feeds styled as editorial records rather than generic cards.

### Lead form
- Two-column page with numbered form sections and a sticky photographic context panel.
- Contact and opportunity fields preserve all validation and assignment behavior.
- Clear destructive/cancel hierarchy and prominent save action.

### Follow-ups
- Editorial header with status tabs.
- Pending follow-ups grouped into Overdue, Today, and Upcoming sections with date rails.
- Completed or cancelled items remain available through the status tabs.
- Completion and cancellation controls remain tactile and immediate.

### Users
- "The team" editorial directory with monogram portraits, role selects, active state, and join dates.
- Add-teammate panel is elevated with a photographic header and retains all create-user fields.
- Admin-only guard and self-protection behavior remain unchanged.

### Not found
- Full editorial 404 composition with oversized serif numerals, a photograph, and a route back to the dashboard.

## Motion
- Fade and translate reveals with 40–120ms stagger.
- Slow image scale on hero hover, not continuous motion.
- Sticky navigation enters a compact state after scrolling.
- Scroll progress line across the top edge.
- Hover lifts on cards and rows are subtle and disabled under reduced motion.

## Functional constraints
- Preserve all routes, guards, services, API endpoints, form validation, role behavior, logout, and timezone handling.
- Dashboard gains read-only use of the existing current-user follow-ups endpoint for next actions.
- No backend changes.
- Photos are committed under `frontend/public/images`.

## Verification
- `npm run build` succeeds.
- Backend remains untouched; existing tests remain valid.
- Playwright flow covers login, dashboard, lead creation, activity, follow-up, status, edit, assignment, user creation, role change, deactivation, logout/login, mobile navigation, and cleanup.
- Screenshots reviewed at desktop and mobile widths.
