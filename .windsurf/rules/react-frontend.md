# React Frontend Rules

## Stack

- React
- TypeScript
- Vite
- Tailwind
- shadcn/ui
- TanStack Query
- React Hook Form
- Zod
- Playwright
- Storybook

## Architecture

- features/
- shared/
- app/
- entities/
- widgets/
- pages/

## Rules

- Validate all forms with Zod.
- Use generated API clients from OpenAPI.
- Keep UI components dumb where possible.
- Keep domain logic out of components.
- Apply RBAC on routes and actions.
- Mask sensitive data.
- Avoid rendering PAN except last 4 digits.
