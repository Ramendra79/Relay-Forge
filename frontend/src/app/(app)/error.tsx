"use client";

import { useEffect } from "react";

import { ErrorState } from "@/components/common/error-state";

/** Error boundary for pages inside the shell; navigation stays usable when a page fails. */
export default function AppError({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  useEffect(() => {
    console.error(error);
  }, [error]);

  return <ErrorState title="This page failed to load" error={error} onRetry={reset} />;
}
