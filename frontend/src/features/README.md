# Features

Each folder owns one product area. A feature contains only the sub-folders it needs:

```
features/<name>/
├── api/         # functions calling the backend through services/api/client
├── components/  # UI for this feature
├── hooks/       # TanStack Query hooks and feature logic
├── schemas/     # Zod schemas (forms, response parsing)
├── lib/         # pure helpers
└── types.ts     # feature types mirroring backend DTOs
```

Rules:

- Routes in `src/app` stay thin: they import a feature component and set metadata.
- Features may import from `components/`, `lib/`, `services/`, `stores/`, `config/` and `types/`.
  They do not import from each other's internals. Shared pieces move to `components/` or `lib/`.
- Query keys are defined next to the hook that uses them (see `system/hooks/use-system-status.ts`).

| Feature         | Status                                          |
| --------------- | ----------------------------------------------- |
| `system`        | Phase 1: backend connectivity                  |
| `auth`          | Phase 1: route guard convention; login in Phase 2 |
| `dashboard`     | Phase 1 placeholder                             |
| `workflows`     | Phase 1 placeholder                             |
| `executions`    | Phase 1 placeholder                             |
| `workers`       | Phase 1 placeholder                             |
| `settings`      | Phase 1: appearance form (RHF + Zod reference)  |
| `organizations` | Planned (Phase 2)                               |
| `projects`      | Planned (Phase 2)                               |
