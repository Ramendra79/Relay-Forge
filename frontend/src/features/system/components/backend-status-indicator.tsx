"use client";

import { cn } from "@/lib/utils";

import { useSystemStatus } from "../hooks/use-system-status";
import type { ConnectivityState } from "../types";

const presentation: Record<ConnectivityState, { label: string; dot: string }> = {
  checking: { label: "Checking API…", dot: "bg-muted-foreground animate-pulse" },
  online: { label: "API online", dot: "bg-success" },
  offline: { label: "API unreachable", dot: "bg-destructive" },
};

/** Compact connectivity badge for the top navigation. */
export function BackendStatusIndicator({ className }: { className?: string }) {
  const { connectivity, data } = useSystemStatus();
  const { label, dot } = presentation[connectivity];

  return (
    <div
      role="status"
      aria-live="polite"
      title={data ? `${data.service} ${data.version}` : undefined}
      className={cn(
        "inline-flex items-center gap-2 rounded-full border px-3 py-1 text-xs font-medium text-muted-foreground",
        className,
      )}
    >
      <span className={cn("size-2 rounded-full", dot)} aria-hidden="true" />
      {label}
    </div>
  );
}
