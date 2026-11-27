"use client";

import { usePathname, useRouter } from "next/navigation";
import { useEffect, type ReactNode } from "react";

import { LoadingState } from "@/components/common/loading-state";
import { env } from "@/config/env";
import { selectIsAuthenticated, useAuthStore } from "@/stores/auth-store";

import { buildLoginRedirect } from "../lib/redirect";

/**
 * Route guard convention: every authenticated route group renders inside <AuthGuard>.
 *
 * Enforcement is controlled by NEXT_PUBLIC_AUTH_REQUIRED and stays off until the backend auth
 * module issues tokens. The guard is a UX measure only: the backend rejects unauthenticated API
 * calls regardless of what the browser renders.
 */
export function AuthGuard({ children }: { children: ReactNode }) {
  const isAuthenticated = useAuthStore(selectIsAuthenticated);
  const router = useRouter();
  const pathname = usePathname();
  const mustRedirect = env.NEXT_PUBLIC_AUTH_REQUIRED && !isAuthenticated;

  useEffect(() => {
    if (mustRedirect) {
      router.replace(buildLoginRedirect(pathname));
    }
  }, [mustRedirect, pathname, router]);

  if (mustRedirect) {
    return <LoadingState label="Redirecting to sign in…" className="min-h-svh" />;
  }
  return <>{children}</>;
}
