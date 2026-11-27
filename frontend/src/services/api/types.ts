/** Mirrors com.relayforge.shared.response.ApiResponse. */
export interface ApiResponse<T> {
  data: T;
}

export interface PageMetadata {
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

/** Mirrors com.relayforge.shared.response.PageResponse. */
export interface PageResponse<T> {
  data: T[];
  page: PageMetadata;
}

export interface PageParams {
  page?: number;
  size?: number;
  /** e.g. "createdAt,desc" */
  sort?: string;
}

export interface FieldViolation {
  field: string;
  message: string;
}

/** RFC 9457 Problem Details plus RelayForge extension members. */
export interface ProblemDetails {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
  correlationId?: string;
  timestamp?: string;
  errors?: FieldViolation[];
}
