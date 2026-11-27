# RelayForge developer commands. Run `make help` for the list.
# Every target wraps a plain command, so you can also copy it into a shell directly.

SHELL := /bin/bash
COMPOSE := docker compose
COMPOSE_PROD := docker compose -f docker-compose.yml -f infrastructure/docker/docker-compose.prod.yml

.DEFAULT_GOAL := help
.PHONY: help env secret deps-up deps-down \
        backend-run backend-test backend-it backend-verify \
        frontend-install frontend-dev frontend-lint frontend-typecheck frontend-test frontend-build frontend-format \
        up up-monitoring down logs ps prod-up compose-config clean

help: ## Show available targets
	@grep -E '^[a-zA-Z_-]+:.*## ' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*## "}; {printf "  \033[36m%-20s\033[0m %s\n", $$1, $$2}'

# --- Setup --------------------------------------------------------------------

env: ## Create .env from .env.example (never overwrites)
	@./scripts/setup-env.sh

secret: ## Print a random secret suitable for JWT_SECRET
	@./scripts/generate-secret.sh

# --- Local dependencies (PostgreSQL + Redis) ----------------------------------

deps-up: ## Start PostgreSQL and Redis for local development
	$(COMPOSE) up -d --wait postgres redis

deps-down: ## Stop PostgreSQL and Redis (data volumes are kept)
	$(COMPOSE) stop postgres redis

# --- Backend --------------------------------------------------------------------

backend-run: ## Run the backend locally with the dev profile
	cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

backend-test: ## Backend unit tests
	cd backend && ./mvnw -B test

backend-it: ## Backend integration tests (Testcontainers, needs Docker)
	cd backend && ./mvnw -B verify -DskipUTs=true

backend-verify: ## Backend full build: compile, unit + integration tests, package
	cd backend && ./mvnw -B verify

# --- Frontend -------------------------------------------------------------------

frontend-install: ## Install frontend dependencies
	cd frontend && pnpm install

frontend-dev: ## Run the Next.js dev server on :3000
	cd frontend && pnpm dev

frontend-lint: ## ESLint
	cd frontend && pnpm lint

frontend-typecheck: ## TypeScript type-check
	cd frontend && pnpm typecheck

frontend-test: ## Vitest unit tests
	cd frontend && pnpm test

frontend-build: ## Production build
	cd frontend && pnpm build

frontend-format: ## Format with Prettier
	cd frontend && pnpm format

# --- Full stack in Docker -------------------------------------------------------

up: ## Build and start the full stack (db, redis, backend, frontend)
	$(COMPOSE) --profile app up -d --build --wait

up-monitoring: ## Full stack plus Prometheus and Grafana
	$(COMPOSE) --profile app --profile monitoring up -d --build --wait

down: ## Stop all containers (volumes are kept)
	$(COMPOSE) --profile app --profile monitoring down

logs: ## Follow logs of all running services
	$(COMPOSE) --profile app --profile monitoring logs -f

ps: ## Show service status
	$(COMPOSE) --profile app --profile monitoring ps

prod-up: ## Production-style stack (no db/redis ports, prod profile)
	$(COMPOSE_PROD) --profile app up -d --build --wait

compose-config: ## Validate Compose files
	$(COMPOSE) --profile app --profile monitoring config --quiet
	$(COMPOSE_PROD) --profile app --profile monitoring config --quiet

clean: ## Remove build output (not Docker volumes)
	rm -rf backend/target frontend/.next frontend/coverage
