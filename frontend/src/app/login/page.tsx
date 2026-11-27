import type { Metadata } from "next";

import { LoginPlaceholder } from "@/features/auth/components/login-placeholder";

export const metadata: Metadata = { title: "Sign in" };

export default async function LoginPage({
  searchParams,
}: {
  searchParams: Promise<{ next?: string | string[] }>;
}) {
  const { next } = await searchParams;
  return <LoginPlaceholder next={typeof next === "string" ? next : undefined} />;
}
