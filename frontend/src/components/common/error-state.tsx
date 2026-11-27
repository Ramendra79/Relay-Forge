import { AlertTriangle, RotateCcw } from "lucide-react";

import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";
import { toApiError } from "@/services/api/api-error";

interface ErrorStateProps {
  title?: string;
  error?: unknown;
  onRetry?: () => void;
  className?: string;
}

/** Displays a failure with an optional retry. Shows the correlation ID when the API supplied one. */
export function ErrorState({
  title = "Something went wrong",
  error,
  onRetry,
  className,
}: ErrorStateProps) {
  const apiError = error === undefined ? undefined : toApiError(error);

  return (
    <div
      role="alert"
      className={cn(
        "flex min-h-60 flex-col items-center justify-center gap-3 rounded-xl border border-destructive/30 bg-destructive/5 p-8 text-center",
        className,
      )}
    >
      <AlertTriangle className="size-8 text-destructive" aria-hidden="true" />
      <h2 className="text-base font-semibold">{title}</h2>
      {apiError ? (
        <p className="max-w-md text-sm text-muted-foreground">{apiError.message}</p>
      ) : null}
      {apiError?.correlationId ? (
        <p className="font-mono text-xs text-muted-foreground">
          Reference: {apiError.correlationId}
        </p>
      ) : null}
      {onRetry ? (
        <Button variant="outline" size="sm" onClick={onRetry}>
          <RotateCcw aria-hidden="true" />
          Try again
        </Button>
      ) : null}
    </div>
  );
}
