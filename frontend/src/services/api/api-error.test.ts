import { AxiosError, AxiosHeaders, type AxiosResponse } from "axios";
import { describe, expect, it } from "vitest";

import { ApiError, toApiError } from "./api-error";

function axiosErrorWith(status: number, data: unknown): AxiosError {
  const config = { headers: new AxiosHeaders() };
  const response = {
    status,
    statusText: "",
    data,
    headers: {},
    config,
  } as AxiosResponse;
  return new AxiosError("Request failed", "ERR_BAD_RESPONSE", config, null, response);
}

describe("toApiError", () => {
  it("maps RFC 9457 problem details", () => {
    const error = toApiError(
      axiosErrorWith(400, {
        type: "urn:relayforge:problem:validation-failed",
        title: "Validation failed",
        status: 400,
        detail: "The request contains invalid values.",
        correlationId: "abc-123-def",
        errors: [{ field: "name", message: "must not be blank" }],
      }),
    );

    expect(error).toBeInstanceOf(ApiError);
    expect(error.kind).toBe("http");
    expect(error.status).toBe(400);
    expect(error.type).toBe("urn:relayforge:problem:validation-failed");
    expect(error.message).toBe("The request contains invalid values.");
    expect(error.correlationId).toBe("abc-123-def");
    expect(error.fieldErrors).toEqual([{ field: "name", message: "must not be blank" }]);
  });

  it("reports network failures when no response was received", () => {
    const error = toApiError(new AxiosError("Network Error", "ERR_NETWORK"));

    expect(error.kind).toBe("network");
    expect(error.status).toBeNull();
  });

  it("flags unauthorized responses", () => {
    expect(toApiError(axiosErrorWith(401, { title: "Authentication required" })).isUnauthorized).toBe(
      true,
    );
  });

  it("wraps unknown values", () => {
    expect(toApiError("boom").kind).toBe("unknown");
  });
});
