import { QueryClient } from "@tanstack/react-query";

import { isApiError } from "@/services/api/api-error";

const MAX_RETRIES = 2;

/**
 * Query defaults: client errors (4xx) are never retried because repeating them cannot succeed.
 * Network failures and 5xx responses are retried a limited number of times.
 */
export function createQueryClient(): QueryClient {
  return new QueryClient({
    defaultOptions: {
      queries: {
        staleTime: 30_000,
        retry: (failureCount, error) => {
          if (isApiError(error) && error.status !== null && error.status < 500) {
            return false;
          }
          return failureCount < MAX_RETRIES;
        },
      },
      mutations: {
        retry: false,
      },
    },
  });
}
