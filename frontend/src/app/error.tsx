"use client";

import { useEffect } from "react";

import { ErrorState } from "@/components/common/error-state";

/** Route-level error boundary for anything outside the (app) shell. */
export default function RootError({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  useEffect(() => {
    console.error(error);
  }, [error]);

  return (
    <main className="flex min-h-svh items-center justify-center p-6">
      <ErrorState error={error} onRetry={reset} className="w-full max-w-lg" />
    </main>
  );
}
