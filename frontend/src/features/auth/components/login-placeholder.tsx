import { LockKeyhole } from "lucide-react";

import { EmptyState } from "@/components/common/empty-state";

import { resolvePostLoginPath } from "../lib/redirect";

export function LoginPlaceholder({ next }: { next?: string | undefined }) {
  return (
    <main className="flex min-h-svh items-center justify-center p-6">
      <EmptyState
        icon={LockKeyhole}
        title="Sign-in is not available yet"
        description={`Authentication arrives with the auth module. After signing in you will continue to ${resolvePostLoginPath(next)}.`}
        className="w-full max-w-lg"
      />
    </main>
  );
}
