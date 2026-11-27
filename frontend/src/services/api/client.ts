import axios, { type AxiosInstance } from "axios";

import { env } from "@/config/env";
import { useAuthStore } from "@/stores/auth-store";

import { toApiError } from "./api-error";

const CORRELATION_HEADER = "X-Correlation-Id";

/**
 * The only HTTP client for the RelayForge API. Feature modules call it through their own
 * `api/` functions; components never import Axios directly.
 *
 * - Attaches the bearer token held in memory by the auth store.
 * - Sends a correlation ID so browser requests can be matched with backend logs.
 * - Rejects with a normalized {@link ApiError} built from RFC 9457 Problem Details.
 */
export const apiClient: AxiosInstance = axios.create({
  baseURL: env.NEXT_PUBLIC_API_BASE_URL,
  timeout: 15_000,
  headers: { Accept: "application/json" },
  withCredentials: false,
});

apiClient.interceptors.request.use((config) => {
  const token = useAuthStore.getState().accessToken;
  if (token) {
    config.headers.set("Authorization", `Bearer ${token}`);
  }
  // randomUUID is only available in secure contexts (https or localhost).
  if (typeof globalThis.crypto?.randomUUID === "function") {
    config.headers.set(CORRELATION_HEADER, globalThis.crypto.randomUUID());
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  (error: unknown) => {
    const apiError = toApiError(error);
    if (apiError.isUnauthorized) {
      useAuthStore.getState().clearSession();
    }
    return Promise.reject(apiError);
  },
);
