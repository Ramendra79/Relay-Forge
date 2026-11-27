export const LOGIN_PATH = "/login";
const DEFAULT_AFTER_LOGIN = "/dashboard";

/** Builds /login?next=<path>, preserving where the user was going. */
export function buildLoginRedirect(currentPath: string | null): string {
  if (!currentPath || currentPath === LOGIN_PATH) {
    return LOGIN_PATH;
  }
  return `${LOGIN_PATH}?next=${encodeURIComponent(currentPath)}`;
}

/**
 * Returns a safe post-login destination. Only same-origin absolute paths are accepted, which
 * prevents open redirects such as ?next=https://evil.example or ?next=//evil.example.
 */
export function resolvePostLoginPath(next: string | null | undefined): string {
  if (!next || !next.startsWith("/") || next.startsWith("//") || next.startsWith("/\\")) {
    return DEFAULT_AFTER_LOGIN;
  }
  return next;
}
