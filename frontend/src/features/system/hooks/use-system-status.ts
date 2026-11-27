import { useQuery } from "@tanstack/react-query";

import { getSystemStatus } from "../api/get-system-status";
import type { ConnectivityState } from "../types";

export const systemQueryKeys = {
  all: ["system"] as const,
  status: () => [...systemQueryKeys.all, "status"] as const,
};

const POLL_INTERVAL_MS = 30_000;

/** Polls the public status endpoint to show whether the backend is reachable. */
export function useSystemStatus() {
  const query = useQuery({
    queryKey: systemQueryKeys.status(),
    queryFn: ({ signal }) => getSystemStatus(signal),
    refetchInterval: POLL_INTERVAL_MS,
    retry: 1,
  });

  const connectivity: ConnectivityState = query.isPending
    ? "checking"
    : query.isError
      ? "offline"
      : "online";

  return { ...query, connectivity };
}
