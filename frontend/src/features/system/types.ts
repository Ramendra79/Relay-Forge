/** Mirrors com.relayforge.modules.system.api.dto.SystemStatusResponse. */
export interface SystemStatus {
  service: string;
  version: string;
  status: string;
  /** ISO-8601 UTC timestamp */
  serverTime: string;
}

export type ConnectivityState = "checking" | "online" | "offline";
