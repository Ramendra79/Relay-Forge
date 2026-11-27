import { isAxiosError } from "axios";

import type { FieldViolation, ProblemDetails } from "./types";

export type ApiErrorKind = "http" | "network" | "timeout" | "cancelled" | "unknown";

/**
 * The single error type surfaced by the API layer. Components and hooks never inspect Axios
 * errors directly; they work with this normalized shape built from RFC 9457 Problem Details.
 */
export class ApiError extends Error {
  readonly kind: ApiErrorKind;
  /** HTTP status, or null when no response was received. */
  readonly status: number | null;
  readonly type: string;
  readonly title: string;
  readonly correlationId: string | undefined;
  readonly fieldErrors: readonly FieldViolation[];

  constructor(params: {
    kind: ApiErrorKind;
    message: string;
    status?: number | null;
    type?: string;
    title?: string;
    correlationId?: string | undefined;
    fieldErrors?: readonly FieldViolation[];
    cause?: unknown;
  }) {
    super(params.message, { cause: params.cause });
    this.name = "ApiError";
    this.kind = params.kind;
    this.status = params.status ?? null;
    this.type = params.type ?? "about:blank";
    this.title = params.title ?? "Request failed";
    this.correlationId = params.correlationId;
    this.fieldErrors = params.fieldErrors ?? [];
  }

  get isUnauthorized(): boolean {
    return this.status === 401;
  }

  get isForbidden(): boolean {
    return this.status === 403;
  }

  get isNotFound(): boolean {
    return this.status === 404;
  }
}

export function isApiError(error: unknown): error is ApiError {
  return error instanceof ApiError;
}

function isProblemDetails(value: unknown): value is ProblemDetails {
  return typeof value === "object" && value !== null && ("title" in value || "detail" in value);
}

/** Converts anything thrown by Axios (or elsewhere) into an {@link ApiError}. */
export function toApiError(error: unknown): ApiError {
  if (isApiError(error)) {
    return error;
  }

  if (isAxiosError(error)) {
    if (error.code === "ERR_CANCELED") {
      return new ApiError({ kind: "cancelled", message: "The request was cancelled.", cause: error });
    }
    if (error.code === "ECONNABORTED" || error.code === "ETIMEDOUT") {
      return new ApiError({ kind: "timeout", message: "The server took too long to respond.", cause: error });
    }
    if (!error.response) {
      return new ApiError({ kind: "network", message: "Unable to reach the RelayForge API.", cause: error });
    }

    const { status, data } = error.response;
    if (isProblemDetails(data)) {
      return new ApiError({
        kind: "http",
        status,
        message: data.detail ?? data.title ?? `Request failed with status ${status}.`,
        type: data.type,
        title: data.title,
        correlationId: data.correlationId,
        fieldErrors: data.errors,
        cause: error,
      });
    }
    return new ApiError({
      kind: "http",
      status,
      message: `Request failed with status ${status}.`,
      correlationId: error.response.headers["x-correlation-id"] as string | undefined,
      cause: error,
    });
  }

  return new ApiError({
    kind: "unknown",
    message: error instanceof Error ? error.message : "An unexpected error occurred.",
    cause: error,
  });
}

/** User-facing message for any error value. */
export function getErrorMessage(error: unknown): string {
  return toApiError(error).message;
}
