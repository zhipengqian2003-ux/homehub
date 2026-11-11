# Project Instructions

## Stack and Structure
- This is a Vue 3 single-page app built with Vite. Use Vue single-file components and `<script setup>` for view and component logic.
- `src/views/` contains route-level screens, `src/composables/` contains reusable stateful logic, `src/api/` contains backend calls, and `src/router/` defines navigation and authentication checks.
- Use Vant for mobile-oriented UI components and `@lucky-canvas/vue` for the lottery wheel where appropriate.
- Route API calls through the existing modules in `src/api/` and the shared Axios client in `src/api/request.js`; do not create separate Axios clients without a clear need.

## App Behavior and Deployment
- The app is deployed under `/meal`: Vite's `base` and Vue Router's history base are both configured for this path. Preserve that alignment when changing routing or deployment configuration.
- In development, Vite proxies `/api` to `http://localhost:3000`. The API base can be overridden with `VITE_API_BASE_URL`.
- Authentication uses the `token` and `user` entries in local storage. Keep route guards and the shared request client's 401 handling consistent when changing auth behavior.
- User-facing copy is primarily Chinese; preserve the existing language and terminology in touched screens.

## Changes and Verification
- Follow the style of the file being edited; existing files vary in semicolon and quote usage.
- Keep changes scoped to the relevant view, composable, API module, or configuration. Avoid unrelated formatting changes.
- Available checks are `npm run build` (production) and `npm run build:dev` (development). There are currently no test or lint scripts in `package.json`.