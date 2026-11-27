import { z } from "zod";

/**
 * Validated public configuration. Fails fast (at build time and on startup) with a readable
 * message instead of producing a half-working app.
 *
 * NEXT_PUBLIC_* variables are inlined at build time, so each one must be referenced literally
 * below; dynamic access such as process.env[name] is not replaced by Next.js.
 */
const envSchema = z.object({
  NEXT_PUBLIC_API_BASE_URL: z
    .url({ protocol: /^https?$/, error: "must be an absolute http(s) URL" })
    .transform((value) => value.replace(/\/+$/, "")),
  NEXT_PUBLIC_APP_NAME: z.string().trim().min(1).default("RelayForge"),
  NEXT_PUBLIC_AUTH_REQUIRED: z
    .enum(["true", "false"])
    .default("false")
    .transform((value) => value === "true"),
});

const parsed = envSchema.safeParse({
  NEXT_PUBLIC_API_BASE_URL: process.env.NEXT_PUBLIC_API_BASE_URL,
  NEXT_PUBLIC_APP_NAME: process.env.NEXT_PUBLIC_APP_NAME,
  NEXT_PUBLIC_AUTH_REQUIRED: process.env.NEXT_PUBLIC_AUTH_REQUIRED,
});

if (!parsed.success) {
  throw new Error(
    `Invalid frontend environment configuration (see frontend/.env.example):\n${z.prettifyError(parsed.error)}`,
  );
}

export const env = parsed.data;
export type AppEnv = typeof env;
