import { apiClient } from "@/services/api/client";
import type { ApiResponse } from "@/services/api/types";

import type { SystemStatus } from "../types";

export async function getSystemStatus(signal?: AbortSignal): Promise<SystemStatus> {
  const response = await apiClient.get<ApiResponse<SystemStatus>>("/system/status", { signal });
  return response.data.data;
}
